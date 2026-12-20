package com.wtz.createwinter.entity;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModEntities;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

public class AuroraGlider extends ColdAirHovercraft {
    private static final EntityDataAccessor<Boolean> LIFTING = SynchedEntityData.defineId(AuroraGlider.class, EntityDataSerializers.BOOLEAN);
    private int liftTimer;

    public AuroraGlider(EntityType<?> a, Level b) {
        super(a, b);
        setNoGravity(true);
    }

    public AuroraGlider(Level a, double b, double c, double d) {
        this(ModEntities.AURORA_GLIDER.get(), a);
        setPos(b, c, d);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(LIFTING, false);
    }

    public boolean isLifting() {
        return entityData.get(LIFTING);
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.25;
    }

    @Override
    protected double topSpeed(boolean a) {
        return a ? 0.62 : 0.28;
    }

    @Override
    protected double accelStep(boolean a) {
        return a ? 0.09 : 0.045;
    }

    @Override
    public void tick() {
        baseTick();
        if (level().isClientSide) return;
        LivingEntity p = getControllingPassenger();
        if (!(p instanceof Player a)) {
            entityData.set(LIFTING, false);
            Vec3 d = getDeltaMovement();
            setDeltaMovement(d.x * 0.92, Math.max(-0.15, d.y - 0.025), d.z * 0.92);
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
            yRotO = getYRot();
            xRotO = getXRot();
            return;
        }
        setYRot(a.getYRot());
        setXRot(0);
        float f = a.zza, g = a.xxa;
        boolean h = Math.abs(f) > 0.02f || Math.abs(g) > 0.02f;
        boolean air = getColdAir() > 0;
        double speed = topSpeed(air);
        Vec3 v = getDeltaMovement();
        double mx = v.x * 0.86, mz = v.z * 0.86;
        if (h) {
            float yaw = getYRot() * ((float) Math.PI / 180f);
            double x = -Math.sin(yaw) * f + Math.cos(yaw) * g;
            double z = Math.cos(yaw) * f + Math.sin(yaw) * g;
            double len = Math.sqrt(x * x + z * z);
            if (len > 1e-3) {
                x /= len;
                z /= len;
            }
            mx += x * accelStep(air);
            mz += z * accelStep(air);
            double cur = Math.sqrt(mx * mx + mz * mz);
            if (cur > speed) {
                mx = mx / cur * speed;
                mz = mz / cur * speed;
            }
        }
        boolean lift = a.isSprinting() && air;
        entityData.set(LIFTING, lift);
        double my = v.y;
        if (lift) {
            my += 0.055;
            liftTimer++;
            if (liftTimer >= 6) {
                liftTimer = 0;
                setColdAir(getColdAir() - 1);
            }
            if (tickCount % 4 == 0) level().playSound(null, getX(), getY(), getZ(), SoundEvents.PHANTOM_FLAP, SoundSource.NEUTRAL, 0.35f, 1.7f);
        } else {
            liftTimer = 0;
            if (air) my = my * 0.93 - 0.025;
            else my = my * 0.8 - 0.06;
            if (my < -0.16) my = -0.16;
        }
        if (my > 0.42) my = 0.42;
        setDeltaMovement(mx, my, mz);
        move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        if (onGround() && my < 0) setDeltaMovement(mx, 0.02, mz);
        fallDistance = 0;
        yRotO = getYRot();
        xRotO = getXRot();
    }

    @Override
    public boolean hurt(DamageSource a, float b) {
        if (level().isClientSide || isInvulnerableTo(a)) return false;
        if (b <= 0 || !getPassengers().isEmpty()) return false;
        if (!(a.getEntity() instanceof Player)) return false;
        discard();
        Block.popResource(level(), blockPosition(), new ItemStack(ModBlocks.AURORA_GLIDER.get()));
        return true;
    }
}
