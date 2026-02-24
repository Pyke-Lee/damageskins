package kr.pyke.damageskins.mixin.server;

import kr.pyke.damageskins.network.DamageSkinsPacket;
import kr.pyke.damageskins.network.packet.s2c.S2C_SpawnDamageParticlePacket;
import kr.pyke.damageskins.registry.component.ModComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "hurt", at = @At("RETURN"))
    private void hurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && source.getEntity() instanceof ServerPlayer attacker) {
            LivingEntity target = (LivingEntity) (Object) this;

            String skinID = ModComponents.DAMAGE_SKIN_POUCH.get(attacker).getSelectedDamageSkin();
            if (skinID != null) { DamageSkinsPacket.sendSpawnDamageParticlePacket(target, amount, skinID); }
        }
    }
}
