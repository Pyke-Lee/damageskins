package kr.pyke.damageskins.registry.component;

import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentInitializer;
import dev.onyxstudios.cca.api.v3.entity.RespawnCopyStrategy;
import kr.pyke.damageskins.DamageSkins;
import kr.pyke.damageskins.registry.component.skin.DamageSkinComponent;
import kr.pyke.damageskins.registry.component.skin.IDamageSkinComponent;
import net.minecraft.resources.ResourceLocation;

public class ModComponents implements EntityComponentInitializer {
    public static final ComponentKey<IDamageSkinComponent> DAMAGE_SKIN_POUCH = ComponentRegistry.getOrCreate(new ResourceLocation(DamageSkins.MOD_ID, "skin_pouch"), IDamageSkinComponent.class);

    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerForPlayers(DAMAGE_SKIN_POUCH, DamageSkinComponent::new, RespawnCopyStrategy.ALWAYS_COPY);
    }
}
