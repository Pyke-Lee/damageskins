package kr.pyke.damageskins.network.packet.c2s;

import kr.pyke.damageskins.DamageSkins;
import kr.pyke.damageskins.registry.component.ModComponents;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

public class C2S_SelectDamageSkinPacket {
    public static final ResourceLocation ID = new ResourceLocation(DamageSkins.MOD_ID, "select_damage_skin");

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(ID, C2S_SelectDamageSkinPacket::send);
    }

    private static void send(MinecraftServer server, ServerPlayer player, ServerGamePacketListenerImpl handler, FriendlyByteBuf buf, PacketSender responseSender) {
        String skinID = buf.readUtf();
        server.execute(() -> ModComponents.DAMAGE_SKIN_POUCH.get(player).selectDamageSkin(skinID));
    }
}