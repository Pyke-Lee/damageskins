package kr.pyke.damageskins.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import kr.pyke.damageskins.data.DamageSkinData;
import kr.pyke.damageskins.data.DataLoader;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;
import org.lwjgl.opengl.GL11;

public class DamageSkinParticle extends Particle {
    private final int damageAmount;
    private final String skinID;
    private final float particleSize;

    public DamageSkinParticle(ClientLevel level, double x, double y, double z, int damageAmount, String skinID) {
        super(level, x, y, z);
        this.damageAmount = damageAmount;
        this.skinID = skinID;
        this.lifetime = 20;
        this.gravity = 0.5f;
        this.xd = (Math.random() - 0.5) * 0.1;
        this.yd = 0.2;
        this.zd = (Math.random() - 0.5) * 0.1;
        this.particleSize = 0.25f;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        DamageSkinData skinData = DataLoader.getDamageSkin(skinID);
        if (skinData == null) {
            return;
        }

        RenderSystem.setShader(GameRenderer::getParticleShader);
        RenderSystem.setShaderTexture(0, skinData.texture());

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        RenderSystem.enableDepthTest();
        GL11.glDepthFunc(GL11.GL_ALWAYS);
        GL11.glDepthMask(true);

        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(-10000.0F, -10000.0F);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder builder = tesselator.getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);

        Vector3f camPos = camera.getPosition().toVector3f();
        float lerpX = (float) (Mth.lerp(partialTicks, xo, x) - camPos.x());
        float lerpY = (float) (Mth.lerp(partialTicks, yo, y) - camPos.y());
        float lerpZ = (float) (Mth.lerp(partialTicks, zo, z) - camPos.z());

        Quaternionf yRotation = new Quaternionf().rotationY((float) Math.toRadians(-camera.getYRot() + 180.0F));

        String damageStr = String.valueOf(damageAmount);
        int length = damageStr.length();
        float charSpacing = this.particleSize * 1.5f;
        float totalWidth = (length - 1) * charSpacing;
        float startX = -totalWidth / 2.0f;

        for (int i = 0; i < length; i++) {
            int digit = Character.getNumericValue(damageStr.charAt(i));
            int index = (digit == 0) ? 9 : digit - 1;

            float u0 = index * 0.1f;
            float u1 = u0 + 0.1f;
            float v0 = 0.0f;
            float v1 = 1.0f;

            float offsetX = startX + (i * charSpacing);

            Vector3f[] quad = new Vector3f[]{
                new Vector3f(this.particleSize + offsetX, -this.particleSize, 0.0f),
                new Vector3f(this.particleSize + offsetX, this.particleSize, 0.0f),
                new Vector3f(-this.particleSize + offsetX, this.particleSize, 0.0f),
                new Vector3f(-this.particleSize + offsetX, -this.particleSize, 0.0f)
            };

            for (int j = 0; j < 4; j++) {
                quad[j].rotate(yRotation);
                float u = (j == 0 || j == 1) ? u1 : u0;
                float v = (j == 1 || j == 2) ? v0 : v1;

                builder.vertex(lerpX + quad[j].x(), lerpY + quad[j].y(), lerpZ + quad[j].z())
                    .uv(u, v)
                    .color(255, 255, 255, 255)
                    .uv2(LightTexture.FULL_BRIGHT)
                    .endVertex();
            }
        }

        tesselator.end();
        RenderSystem.disablePolygonOffset();
        GL11.glDepthMask(true);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
    }

    @Override
    public @NonNull ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }
}