package kr.pyke.damageskins.registry.item;

import kr.pyke.damageskins.DamageSkins;
import kr.pyke.damageskins.registry.item.skin.DamageSkinItem;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class ModItems {
    private ModItems() { }

    public static Item DAMAGE_SKIN_ITEM = new DamageSkinItem(new FabricItemSettings().stacksTo(99));

    public static void register() {
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(DamageSkins.MOD_ID, "damage_skin"), DAMAGE_SKIN_ITEM);
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(content -> content.accept(DAMAGE_SKIN_ITEM));
    }
}
