package kr.pyke.damageskins.registry.item.skin;

import kr.pyke.PykeLib;
import kr.pyke.damageskins.client.tooltip.DamageSkinTooltipData;
import kr.pyke.damageskins.data.DamageSkinData;
import kr.pyke.damageskins.data.DataLoader;
import kr.pyke.damageskins.registry.component.ModComponents;
import kr.pyke.util.constants.COLOR;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Optional;

public class DamageSkinItem extends Item {
    public DamageSkinItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull Optional<TooltipComponent> getTooltipImage(ItemStack itemStack) {
        String skinID = getSkinID(itemStack);
        DamageSkinData skinData = DataLoader.getDamageSkin(skinID);
        if (skinData != null) { return Optional.of(new DamageSkinTooltipData(skinData)); }

        return Optional.empty();
    }

    @Override
    public void appendHoverText(ItemStack itemStack, @Nullable Level level, List<Component> list, TooltipFlag tooltipFlag) {
        String skinID = getSkinID(itemStack);
        DamageSkinData data = DataLoader.getDamageSkin(skinID);

        if (data != null) {
            list.add(Component.literal("§7제작자: " + data.creator()));
        }
    }

    @Override
    public @NonNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        String skinID = getSkinID(itemStack);

        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            var component = ModComponents.DAMAGE_SKIN_POUCH.get(player);
            DamageSkinData skinData = DataLoader.getDamageSkin(skinID);
            String displayName = (skinData != null) ? skinData.displayName() : skinID;

            if (component.hasSkin(skinID)) {
                PykeLib.sendSystemMessage(serverPlayer, COLOR.RED.getColor(), "이미 소유하고 있는 스킨입니다: " + displayName);
                return InteractionResultHolder.fail(itemStack);
            }

            component.addSkin(skinID);
            PykeLib.sendSystemMessage(serverPlayer, COLOR.LIME.getColor(), "새로운 스킨이 추가되었습니다: " + displayName);

            if (!player.getAbilities().instabuild) {
                itemStack.shrink(1);
            }

            return InteractionResultHolder.success(itemStack);
        }

        return InteractionResultHolder.pass(itemStack);
    }

    public static String getSkinID(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.getTag();

        return (compoundTag != null && compoundTag.contains("SkinID")) ? compoundTag.getString("SkinID") : "default";
    }
}
