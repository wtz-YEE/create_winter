package com.wtz.createwinter.registry;

import com.wtz.createwinter.CreateWinter;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> A = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, CreateWinter.MODID);

    public static final RegistryObject<MobEffect> WARMTH = A.register("warmth", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xE8A05A) {
        @Override
        public void applyEffectTick(LivingEntity a, int b) {
            if (a.getTicksFrozen() > 0) a.setTicksFrozen(Math.max(0, a.getTicksFrozen() - 2));
        }

        @Override
        public boolean isDurationEffectTick(int a, int b) {
            return true;
        }
    });

    public static final RegistryObject<MobEffect> COLD_RESIST = A.register("cold_resist", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0x7CC8F0) {
        @Override
        public void applyEffectTick(LivingEntity a, int b) {
            if (a.getTicksFrozen() > 0) a.setTicksFrozen(Math.max(0, a.getTicksFrozen() - 4));
        }

        @Override
        public boolean isDurationEffectTick(int a, int b) {
            return true;
        }
    });

    public static final RegistryObject<MobEffect> DRUNK = A.register("drunk", () -> new MobEffect(MobEffectCategory.HARMFUL, 0xC86FC8) {
        @Override
        public void applyEffectTick(LivingEntity a, int b) {
            if (!(a instanceof net.minecraft.world.entity.player.Player c)) return;
            if (c.isSpectator() || c.isCreative()) return;
            if (c.tickCount % 12 != 0) return;
            double d = (c.getRandom().nextDouble() - 0.5) * 0.055 * (b + 1);
            double e = (c.getRandom().nextDouble() - 0.5) * 0.03 * (b + 1);
            Vec3 f = c.getDeltaMovement();
            c.setDeltaMovement(f.x + d, f.y, f.z + e);
            c.hurtMarked = true;
        }

        @Override
        public boolean isDurationEffectTick(int a, int b) {
            return true;
        }
    });

    public static final RegistryObject<MobEffect> FRAGRANCE = A.register("fragrance", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xE8A6CF) {
        @Override
        public void applyEffectTick(LivingEntity a, int b) {
            if (a.getHealth() < a.getMaxHealth()) a.heal(1.0f);
        }

        @Override
        public boolean isDurationEffectTick(int a, int b) {
            return a % 40 == 0;
        }
    });

    public static final RegistryObject<MobEffect> HANGOVER = A.register("hangover", () -> new MobEffect(MobEffectCategory.HARMFUL, 0x8A7B5A) {
        @Override
        public void applyEffectTick(LivingEntity a, int b) {
            if (a.getRandom().nextInt(80) == 0) a.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 40, b, true, false));
            if (a instanceof net.minecraft.world.entity.player.Player c) {
                if (c.tickCount % 15 == 0) {
                    Vec3 f = c.getDeltaMovement();
                    c.setDeltaMovement(f.x + (c.getRandom().nextDouble() - 0.5) * 0.02, f.y, f.z + (c.getRandom().nextDouble() - 0.5) * 0.02);
                    c.hurtMarked = true;
                }
            }
        }

        @Override
        public boolean isDurationEffectTick(int a, int b) {
            return true;
        }
    });

    public static final RegistryObject<MobEffect> SOBER = A.register("sober", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xBFE6FF) {
        @Override
        public void applyEffectTick(LivingEntity a, int b) {
            if (a.hasEffect(HANGOVER.get())) a.removeEffect(HANGOVER.get());
        }

        @Override
        public boolean isDurationEffectTick(int a, int b) {
            return a % 20 == 0;
        }
    });

    public static void register(IEventBus a) {
        A.register(a);
    }
}