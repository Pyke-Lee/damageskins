package kr.pyke.damageskins.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import kr.pyke.damageskins.data.DamageSkinData;
import kr.pyke.damageskins.data.DataLoader;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

public class WorldDamageRenderer {
    public static void render(WorldRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || DamageRenderManager.DAMAGE_MAP.isEmpty()) {
            return;
        }

        PoseStack poseStack = context.matrixStack();
        Vec3 camPos = context.camera().getPosition();
        float partialTicks = context.tickDelta();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        GL11.glDepthFunc(GL11.GL_ALWAYS);

        DamageRenderManager.DAMAGE_MAP.forEach((id, instances) -> {
                for (DamageRenderManager.DamageInstance instance : instances) {
                    renderDamage(poseStack, camPos, instance, partialTicks);
                }
            }
        );

        GL11.glDepthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void renderDamage(PoseStack poseStack, Vec3 camPos, DamageRenderManager.DamageInstance instance, float partialTicks) {
        DamageSkinData skinData = DataLoader.getDamageSkin(instance.skinID);
        if (skinData == null || skinData.width() <= 0) {
            return;
        }

        poseStack.pushPose();

        double x = instance.basePos.x + instance.getLerpX(partialTicks) - camPos.x;
        double y = instance.basePos.y + instance.getLerpY(partialTicks) - camPos.y;
        double z = instance.basePos.z - camPos.z;
        poseStack.translate(x, y, z);

        Quaternionf rotation = new Quaternionf(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        poseStack.mulPose(rotation);

        float life = (instance.age + partialTicks);
        float popScale = life < 3.0f ? Mth.lerp(life / 3.0f, 0.7f, 1.3f) : Mth.lerp(Math.min(1.0f, (life - 3.0f) / 5.0f), 1.3f, 1.0f);

        float baseScale = -0.03f * popScale;
        poseStack.scale(baseScale, baseScale, Math.abs(baseScale));

        Matrix4f matrix = poseStack.last().pose();
        String damageStr = String.valueOf((int) instance.amount);
        float baseHeight = 10.0f;
        float charAspect = ((float) skinData.width() / 10.0f) / (float) skinData.height();
        float finalCharWidth = baseHeight * charAspect;
        float spacing = finalCharWidth * 0.78f;
        float startX = -(damageStr.length() * spacing) / 2.0f;

        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, skinData.texture());

        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder builder = tessellator.getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

        int alpha = (int) (instance.getAlpha(partialTicks) * 255);

        for (int i = 0; i < damageStr.length(); i++) {
            int digit = Character.getNumericValue(damageStr.charAt(i));
            int index = (digit == 0) ? 9 : digit - 1;
            float u0 = index * 0.1f;
            float u1 = u0 + 0.1f;
            float v0 = 0.0f;
            float v1 = 1.0f;
            float xOff = startX + (i * spacing);

            builder.vertex(matrix, xOff, baseHeight, 0).uv(u0, v1).color(255, 255, 255, alpha).endVertex();
            builder.vertex(matrix, xOff + finalCharWidth, baseHeight, 0).uv(u1, v1).color(255, 255, 255, alpha).endVertex();
            builder.vertex(matrix, xOff + finalCharWidth, -baseHeight, 0).uv(u1, v0).color(255, 255, 255, alpha).endVertex();
            builder.vertex(matrix, xOff, -baseHeight, 0).uv(u0, v0).color(255, 255, 255, alpha).endVertex();
        }

        tessellator.end();
        poseStack.popPose();
    }
}