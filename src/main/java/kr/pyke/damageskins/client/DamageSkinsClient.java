package kr.pyke.damageskins.client;

import com.cinemamod.mcef.MCEF;
import kr.pyke.damageskins.DamageSkins;
import kr.pyke.damageskins.client.key.DamageSkinKeyMapping;
import kr.pyke.damageskins.client.mcef.AssetSchemeHandler;
import kr.pyke.damageskins.client.renderer.DamageRenderManager;
import kr.pyke.damageskins.client.renderer.DamageSkinItemRenderer;
import kr.pyke.damageskins.client.renderer.WorldDamageRenderer;
import kr.pyke.damageskins.client.tooltip.ClientDamageSkinTooltipComponent;
import kr.pyke.damageskins.client.tooltip.DamageSkinTooltipData;
import kr.pyke.damageskins.network.DamageSkinsPacket;
import kr.pyke.damageskins.registry.item.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import org.cef.browser.CefMessageRouter;

public class DamageSkinsClient implements ClientModInitializer {
    private static CefMessageRouter messageRouter;

    @Override
    public void onInitializeClient() {
        DamageSkinsPacket.registerClient();

        TooltipComponentCallback.EVENT.register(tooltipComponent -> {
            if (tooltipComponent instanceof DamageSkinTooltipData tooltipData) {
                return new ClientDamageSkinTooltipComponent(tooltipData);
            }

            return null;
        });

        BuiltinItemRendererRegistry.INSTANCE.register(ModItems.DAMAGE_SKIN_ITEM, new DamageSkinItemRenderer());

        DamageSkinKeyMapping.register();

        MCEF.scheduleForInit((success) -> {
            if (success) {
                try {
                    MCEF.getApp().getHandle().registerSchemeHandlerFactory("dskin", "", (browser, frame, schemeName, request) -> {
                        if (schemeName.equals("dskin")) {
                            return new AssetSchemeHandler();
                        }
                        return null;
                    });

                    CefMessageRouter.CefMessageRouterConfig config = new CefMessageRouter.CefMessageRouterConfig("mcefQuery", "mcefQueryCancel");
                    messageRouter = CefMessageRouter.create(config);
                    MCEF.getClient().getHandle().addMessageRouter(messageRouter);

                    DamageSkins.LOGGER.info("MCEF Custom Setup Complete.");
                }
                catch (Exception e) {
                    DamageSkins.LOGGER.error("Failed to setup MCEF", e);
                }
            }
        });

        WorldRenderEvents.LAST.register((WorldDamageRenderer::render));
        ClientTickEvents.END_CLIENT_TICK.register((client) -> DamageRenderManager.tick());
    }

    public static CefMessageRouter getMessageRouter() {
        return messageRouter;
    }
}
