package com.wtz.createwinter.entity;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class MolotovEntity extends ThrowableItemProjectile {
    private boolean done;

    public MolotovEntity(EntityType<? extends ThrowableItemProjectile> a, Level b) {
        super(a, b);
    }

    public MolotovEntity(Level a, LivingEntity b) {
        super(ModEntities.MOLOTOV.get(), b, a);
    }

    public MolotovEntity(Level a, double b, double c, double d) {
        super(ModEntities.MOLOTOV.get(), b, c, d, a);
    }

    @Override
    protected Item getDefaultItem() {
        return ModBlocks.MOLOTOV.get();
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
            int e = 3;
            for (BlockPos f : BlockPos.betweenClosed(d.offset(-e, -2, -e), d.offset(e, 2, e))) {
                double g = f.getX() + 0.5 - c.x;
                double h = f.getY() + 0.5 - c.y;
                double i = f.getZ() + 0.5 - c.z;
                if (g * g + h * h + i * i > 9.0) continue;
                if (!b.hasChunkAt(f)) continue;
                BlockState j = b.getBlockState(f);
                if (j.isAir() && b.getBlockState(f.below()).isSolidRender(b, f.below())) {
                    b.setBlockAndUpdate(f, Blocks.FIRE.defaultBlockState());
                }
            }
            AABB k = new AABB(c.x - 3, c.y - 2, c.z - 3, c.x + 3, c.y + 2, c.z + 3);
            List<Entity> l = b.getEntities(getOwner(), k, x -> x instanceof LivingEntity);
            for (Entity m : l) {
                m.setSecondsOnFire(4);
            }
            b.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 60, 1.8, 1.2, 1.8, 0.06);
            b.sendParticles(ParticleTypes.LAVA, c.x, c.y, c.z, 20, 1.2, 0.8, 1.2, 0.0);
            b.playSound(null, c.x, c.y, c.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.1f, 0.8f);
            b.playSound(null, c.x, c.y, c.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.1f, 0.7f);
        }
        discard();
    }
}