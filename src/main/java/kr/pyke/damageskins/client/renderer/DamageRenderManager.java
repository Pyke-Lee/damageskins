package kr.pyke.damageskins.client.renderer;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class DamageRenderManager {
    public static final Map<Integer, List<DamageInstance>> DAMAGE_MAP = new HashMap<>();
    private static final Random RANDOM = new Random();
    private static final float STACK_SPACING = 0.5f;

    public static void addDamage(int entityID, Vec3 pos, float amount, String skinID) {
        List<DamageInstance> instances = DAMAGE_MAP.computeIfAbsent(entityID, k -> new ArrayList<>());

        for (DamageInstance instance : instances) {
            instance.targetYOffset += STACK_SPACING;
        }

        instances.add(new DamageInstance(pos, amount, skinID));
    }

    public static void tick() {
        DAMAGE_MAP.values().forEach(list -> {
                list.forEach(DamageInstance::tick);
                list.removeIf(instance -> instance.age >= instance.maxAge);
            }
        );
        DAMAGE_MAP.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }

    public static class DamageInstance {
        public final Vec3 basePos;
        public final float amount;
        public final String skinID;
        public double prevYOffset, currentYOffset, targetYOffset;
        public double prevXOffset, currentXOffset;
        public double velY, velX;
        public int age = 0;
        public final int maxAge = 35;

        public DamageInstance(Vec3 basePos, float amount, String skinID) {
            this.basePos = basePos;
            this.amount = amount;
            this.skinID = skinID;
            this.velY = 0.15 + (RANDOM.nextDouble() * 0.1);
            this.velX = (RANDOM.nextDouble() - 0.5) * 0.05;
        }

        public void tick() {
            this.age++;
            this.prevYOffset = this.currentYOffset;
            this.prevXOffset = this.currentXOffset;
            this.currentYOffset += velY;
            this.currentXOffset += velX;
            this.velY -= 0.015;
            this.velX *= 0.9;

            if (this.currentYOffset < this.targetYOffset) {
                this.currentYOffset = Mth.lerp(0.2, this.currentYOffset, this.targetYOffset);
            }
        }

        public float getAlpha(float partialTicks) {
            float progress = (age + partialTicks) / (float) maxAge;
            return Mth.clamp(1.0f - (float) Math.pow(progress, 3.0), 0.0f, 1.0f);
        }

        public double getLerpX(float partialTicks) {
            return Mth.lerp(partialTicks, this.prevXOffset, this.currentXOffset);
        }

        public double getLerpY(float partialTicks) {
            return Mth.lerp(partialTicks, this.prevYOffset, this.currentYOffset);
        }
    }
}