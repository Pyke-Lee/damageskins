package kr.pyke.damageskins;

import kr.pyke.damageskins.command.DamageSkinCommand;
import kr.pyke.damageskins.data.DataLoader;
import kr.pyke.damageskins.network.DamageSkinsPacket;
import kr.pyke.damageskins.network.packet.s2c.S2C_SyncSkinsPacket;
import kr.pyke.damageskins.registry.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.server.packs.PackType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DamageSkins implements ModInitializer {
	public static final String MOD_ID = "damageskins";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(DataLoader.INSTANCE);

		DamageSkinsPacket.registerServer();

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> S2C_SyncSkinsPacket.send(handler.getPlayer(), DataLoader.getDamageSkins()));

		ModItems.register();

		CommandRegistrationCallback.EVENT.register(DamageSkinCommand::register);
	}
}