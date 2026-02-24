package kr.pyke.damageskins.network.packet.s2c;

import kr.pyke.damageskins.DamageSkins;
import kr.pyke.damageskins.data.DamageSkinData;
import kr.pyke.damageskins.data.DataLoader;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class S2C_SyncSkinsPacket {
    public static final ResourceLocation ID = new ResourceLocation(DamageSkins.MOD_ID, "s2c_sync_skins");

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(ID, (client, handler, buf, responseSender) -> {
            int size = buf.readInt();
            Map<String, DamageSkinData> skins = new HashMap<>();

            for (int i = 0; i < size; ++i) {
                String skinID = buf.readUtf();
                String displayName = buf.readUtf();
                ResourceLocation texture = buf.readResourceLocation();
                String creator = buf.readUtf();

                DamageSkinData skinData = new DamageSkinData(skinID, displayName, texture, creator);
                skins.put(skinID, skinData);
            }

            client.execute(() -> {
                DataLoader.clearSkins();
                skins.forEach(DataLoader::addSkin);
            });
        });
    }

    public static void sendToAll(Collection<ServerPlayer> players, Map<String, DamageSkinData> skins) {
        FriendlyByteBuf buf = createSkinBuf(skins);
        for (ServerPlayer player : players) {
            ServerPlayNetworking.send(player, ID, buf);
        }
    }

    public static void send(ServerPlayer player, Map<String, DamageSkinData> skins) {
        FriendlyByteBuf buf = createSkinBuf(skins);
        ServerPlayNetworking.send(player, ID, buf);
    }

    private static FriendlyByteBuf createSkinBuf(Map<String, DamageSkinData> skins) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeInt(skins.size());

        for (DamageSkinData data : skins.values()) {
            buf.writeUtf(data.skinID());
            buf.writeUtf(data.displayName());
            buf.writeResourceLocation(data.texture());
            buf.writeUtf(data.creator());
        }

        return buf;
    }
}
