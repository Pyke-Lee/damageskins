package kr.pyke.damageskins.network;

import kr.pyke.damageskins.network.packet.c2s.C2S_SelectDamageSkinPacket;
import kr.pyke.damageskins.network.packet.s2c.S2C_SpawnDamageParticlePacket;
import kr.pyke.damageskins.network.packet.s2c.S2C_SyncSkinsPacket;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class DamageSkinsPacket {
    public static void registerClient() {
        // Server → Client
        S2C_SyncSkinsPacket.register();
        S2C_SpawnDamageParticlePacket.register();
    }

    public static void registerServer() {
        // Client → Server
        C2S_SelectDamageSkinPacket.register();
    }

    public static void sendSpawnDamageParticlePacket(Entity target, float amount, String skinID) {
        if (target.level().isClientSide()) { return; }

        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeDouble(target.getX());
        buf.writeDouble(target.getY() + (target.getBbHeight() * 0.6));
        buf.writeDouble(target.getZ());
        buf.writeFloat(amount);
        buf.writeUtf(skinID);
        buf.writeInt(target.getId());

        if (target.level() instanceof ServerLevel) {
            for (ServerPlayer player : PlayerLookup.tracking(target)) {
                ServerPlayNetworking.send(player, S2C_SpawnDamageParticlePacket.ID, buf);
            }
        }

        if (target instanceof ServerPlayer player) {
            ServerPlayNetworking.send(player, S2C_SpawnDamageParticlePacket.ID, buf);
        }
    }
}
