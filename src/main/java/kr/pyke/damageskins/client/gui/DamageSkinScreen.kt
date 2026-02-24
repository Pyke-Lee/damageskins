package kr.pyke.damageskins.client.gui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aperso.composite.component.Components
import dev.aperso.composite.core.ComposeScreen
import kr.pyke.damageskins.data.DataLoader
import kr.pyke.damageskins.network.packet.c2s.C2S_SelectDamageSkinPacket
import kr.pyke.damageskins.registry.component.ModComponents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs
import net.minecraft.client.Minecraft
import kotlin.math.floor

object DamageSkinScreen {
    private val ColorBgDim = Color.Black.copy(alpha = 0.7f)
    private val ColorPanel = Color(0xFF1E232E)
    private val ColorItem = Color(0xFF252A36)
    private val ColorTextMain = Color(0xFFE0E0E0)
    private val ColorTextSub = Color(0xFF8B9BB4)
    private val ColorAccent = Color(0xFF4A6588)
    private val ColorBorder = Color(0xFF3E4C66)
    private val ColorSuccess = Color(0xFF66BB6A)

    @JvmStatic
    fun create(): ComposeScreen {
        return ComposeScreen {
            val player = Minecraft.getInstance().player ?: return@ComposeScreen
            val component = ModComponents.DAMAGE_SKIN_POUCH.get(player)
            val window = Minecraft.getInstance().window

            val windowKey = remember(window.guiScaledHeight, window.guiScaledWidth) { System.currentTimeMillis() }

            val ownedSkins = remember(component, windowKey) {
                val allSkins = DataLoader.getDamageSkins()
                component.skins.mapNotNull { id -> allSkins[id] }
            }

            var selectedSkinId by remember(component.selectedDamageSkin, windowKey) {
                mutableStateOf(component.selectedDamageSkin)
            }
            var currentPage by remember(windowKey) { mutableStateOf(1) }

            val itemHeightVal = 70
            val itemSpacingVal = 6
            val innerPaddingVal = 10

            val uiChromeHeight = 110

            val screenHeight = window.guiScaledHeight
            val availableHeight = (screenHeight - uiChromeHeight).coerceAtLeast(itemHeightVal + itemSpacingVal)

            val itemsPerPage = floor((availableHeight.toFloat() - (innerPaddingVal * 2)) / (itemHeightVal + itemSpacingVal))
                .toInt()
                .coerceAtLeast(2)

            val exactListHeight = (itemsPerPage * itemHeightVal) +
                    ((itemsPerPage - 1).coerceAtLeast(0) * itemSpacingVal) +
                    (innerPaddingVal * 2)

            val exactListHeightDp = exactListHeight.dp

            val maxPage = (ownedSkins.size + itemsPerPage - 1).coerceAtLeast(1) / itemsPerPage

            if (currentPage > maxPage) currentPage = maxPage

            Box(
                modifier = Modifier.fillMaxSize().background(ColorBgDim).clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.width(350.dp).wrapContentHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "스킨 보관함",
                        color = ColorTextMain,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = ColorPanel,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ColorBorder),
                        shadowElevation = 0.dp
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .requiredHeight(exactListHeightDp),
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Black.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, ColorBorder),
                                shadowElevation = 0.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPaddingVal.dp),
                                    verticalArrangement = Arrangement.spacedBy(itemSpacingVal.dp)
                                ) {
                                    if (ownedSkins.isEmpty()) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "수집된 스킨이 없습니다.",
                                                color = ColorTextSub.copy(alpha = 0.4f),
                                                fontSize = 14.sp
                                            )
                                        }
                                    } else {
                                        val startIndex = (currentPage - 1) * itemsPerPage
                                        val pagedList = ownedSkins.drop(startIndex).take(itemsPerPage)

                                        pagedList.forEach { skin ->
                                            SkinSlot(
                                                name = skin.displayName(),
                                                texture = skin.texture(),
                                                fixedHeight = itemHeightVal.dp,
                                                isSelected = skin.skinID() == selectedSkinId,
                                                onClick = {
                                                    val buf = PacketByteBufs.create()
                                                    buf.writeUtf(skin.skinID())
                                                    ClientPlayNetworking.send(C2S_SelectDamageSkinPacket.ID, buf)
                                                    selectedSkinId = skin.skinID()
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NavigationButton("이전", currentPage > 1) {
                                    currentPage--
                                }

                                Text(
                                    text = "$currentPage / $maxPage",
                                    color = ColorTextSub,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )

                                NavigationButton("다음", currentPage < maxPage) {
                                    currentPage++
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun SkinSlot(
        name: String,
        texture: net.minecraft.resources.ResourceLocation,
        fixedHeight: Dp,
        isSelected: Boolean,
        onClick: () -> Unit
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .requiredHeight(fixedHeight)
                .clickable { onClick() },
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(
                if (isSelected) 1.5.dp else 1.dp,
                if (isSelected) ColorSuccess else ColorBorder
            ),
            color = Color.Transparent,
            tonalElevation = 2.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(ColorItem, ColorItem.copy(alpha = 0.85f))
                        )
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = name,
                        color = if (isSelected) ColorSuccess else ColorTextMain,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )

                    if (isSelected) {
                        Text(
                            text = "사용 중",
                            color = ColorSuccess,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Components.Texture(
                        texture = texture,
                        modifier = Modifier.fillMaxHeight().wrapContentWidth()
                    )
                }
            }
        }
    }

    @Composable
    private fun NavigationButton(text: String, enabled: Boolean, onClick: () -> Unit) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            color = if (enabled) ColorAccent else ColorItem.copy(alpha = 0.5f),
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.dp, if (enabled) ColorBorder else Color.Transparent),
            modifier = Modifier.width(76.dp).height(30.dp),
            tonalElevation = 1.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = text,
                    color = if (enabled) Color.White else ColorTextSub.copy(alpha = 0.4f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}