package kr.pyke.damageskins.client;

import kr.pyke.damageskins.client.key.DamageSkinKeyMapping;
import kr.pyke.damageskins.client.renderer.DamageSkinItemRenderer;
import kr.pyke.damageskins.client.tooltip.ClientDamageSkinTooltipComponent;
import kr.pyke.damageskins.client.tooltip.DamageSkinTooltipData;
import kr.pyke.damageskins.network.DamageSkinsPacket;
import kr.pyke.damageskins.registry.item.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;

public class DamageSkinsClient implements ClientModInitializer {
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
    }
}
