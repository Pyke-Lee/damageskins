package kr.pyke.damageskins.network.packet.s2c;

import kr.pyke.damageskins.DamageSkins;
import kr.pyke.damageskins.client.renderer.DamageRenderManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class S2C_SpawnDamageParticlePacket {
    public static final ResourceLocation ID = new ResourceLocation(DamageSkins.MOD_ID, "spawn_damage_particle");

    @Environment(EnvType.CLIENT)
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(ID, (client, handler, buf, responseSender) -> {
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            float amount = buf.readFloat();
            String skinID = buf.readUtf();
            int entityID = buf.readInt();

            client.execute(() -> {
                DamageRenderManager.addDamage(entityID, new Vec3(x, y, z), amount, skinID);
            });
        });
    }
}