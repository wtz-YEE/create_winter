package com.wtz.createwinter.entity;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class FrostGrenadeEntity extends ThrowableItemProjectile {
    private boolean done;

    public FrostGrenadeEntity(EntityType<? extends ThrowableItemProjectile> a, Level b) {
        super(a, b);
    }

    public FrostGrenadeEntity(Level a, LivingEntity b) {
        super(ModEntities.FROST_GRENADE.get(), b, a);
    }

    public FrostGrenadeEntity(Level a, double b, double c, double d) {
        super(ModEntities.FROST_GRENADE.get(), b, c, d, a);
    }

    @Override
    protected Item getDefaultItem() {
        return ModBlocks.FROST_GRENADE.get();
    }

    @Override
    protected void onHit(HitResult a) {
        super.onHit(a);
        burst();
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount > 100) burst();
    }

    private void burst() {
        if (done) return;
        done = true;
        Level a = level();
        if (a instanceof ServerLevel b) {
            Vec3 c = position();
            BlockPos d = blockPosition();
            int e = 4;
            for (BlockPos f : BlockPos.betweenClosed(d.offset(-e, -2, -e), d.offset(e, 2, e))) {
                double g = f.getX() + 0.5 - c.x;
                double h = f.getY() + 0.5 - c.y;
                double i = f.getZ() + 0.5 - c.z;
                if (g * g + h * h + i * i > 16.0) continue;
                if (!b.hasChunkAt(f)) continue;
                BlockState j = b.getBlockState(f);
                if (j.getFluidState().is(Fluids.WATER)) {
                    b.setBlockAndUpdate(f, Blocks.ICE.defaultBlockState());
                } else if (j.getFluidState().is(Fluids.LAVA)) {
                    b.setBlockAndUpdate(f, j.getFluidState().isSource() ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.MAGMA_BLOCK.defaultBlockState());
                } else if (j.is(Blocks.FIRE) || j.is(Blocks.SOUL_FIRE)) {
                    b.setBlockAndUpdate(f, Blocks.AIR.defaultBlockState());
                } else if (j.isSolidRender(b, f) && b.getBlockState(f.above()).isAir() && b.random.nextFloat() < 0.25f) {
                    b.setBlockAndUpdate(f.above(), Blocks.SNOW.defaultBlockState());
                }
            }
            AABB k = new AABB(c.x - 4, c.y - 3, c.z - 4, c.x + 4, c.y + 3, c.z + 4);
            List<Entity> l = b.getEntities(getOwner(), k, x -> x instanceof LivingEntity);
            for (Entity m : l) {
                LivingEntity n = (LivingEntity) m;
                if (n == getOwner()) continue;
                n.setTicksFrozen(Math.min(600, n.getTicksFrozen() + 320));
                n.setRemainingFireTicks(0);
                n.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 1));
            }
            b.sendParticles(ParticleTypes.SNOWFLAKE, c.x, c.y, c.z, 80, 2.6, 1.8, 2.6, 0.05);
            b.sendParticles(ParticleTypes.CLOUD, c.x, c.y, c.z, 40, 2.2, 1.4, 2.2, 0.04);
            b.playSound(null, c.x, c.y, c.z, SoundEvents.POWDER_SNOW_PLACE, SoundSource.PLAYERS, 1.4f, 0.7f);
            b.playSound(null, c.x, c.y, c.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.8f, 1.3f);
        }
        discard();
    }
}