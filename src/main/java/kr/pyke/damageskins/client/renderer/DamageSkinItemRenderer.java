package kr.pyke.damageskins.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import kr.pyke.damageskins.data.DamageSkinData;
import kr.pyke.damageskins.data.DataLoader;
import kr.pyke.damageskins.registry.item.skin.DamageSkinItem;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public class DamageSkinItemRenderer implements BuiltinItemRendererRegistry.DynamicItemRenderer {
    @Override
    public void render(ItemStack itemStack, ItemDisplayContext itemDisplayContext, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int i1) {
        String skinID = DamageSkinItem.getSkinID(itemStack);
        DamageSkinData skinData = DataLoader.getDamageSkin(skinID);

        if (skinData == null) { return; }

        RenderSystem.setShaderTexture(0, skinData.texture());
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();

        float width = 0.5f;
        float height = 0.5f / 3.0f;

        poseStack.pushPose();
        poseStack.translate(0.5f, 0.5f, 0.5f);

        if (itemDisplayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || itemDisplayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ||
            itemDisplayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || itemDisplayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            poseStack.translate(0.0f, height, 0.0f);
        }

        Matrix4f matrix = poseStack.last().pose();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

        float minU = 0.0f, minV = 0.0f;
        float maxU = 0.3f, maxV = 1.0f;

        bufferBuilder.vertex(matrix, -width, -height, 0.0F).uv(minU, maxV).endVertex();
        bufferBuilder.vertex(matrix, width, -height, 0.0F).uv(maxU, maxV).endVertex();
        bufferBuilder.vertex(matrix, width, height, 0.0F).uv(maxU, minV).endVertex();
        bufferBuilder.vertex(matrix, -width, height, 0.0F).uv(minU, minV).endVertex();

        tesselator.end();
        poseStack.popPose();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}