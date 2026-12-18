package com.wtz.createwinter.entity;

import com.wtz.createwinter.item.PortableColdAirTankItem;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class ColdAirHovercraft extends Entity {
    public static final int CAPACITY = 4000;
    private static final EntityDataAccessor<Integer> COLD_AIR = SynchedEntityData.defineId(ColdAirHovercraft.class, EntityDataSerializers.INT);
    protected int counter;

    public ColdAirHovercraft(EntityType<?> a, Level b) {
        super(a, b);
        setMaxUpStep(1.0f);
    }

    public ColdAirHovercraft(Level a, double b, double c, double d) {
        this(ModEntities.HOVERCRAFT.get(), a);
        setPos(b, c, d);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(COLD_AIR, 0);
    }

    public int getColdAir() {
        return entityData.get(COLD_AIR);
    }

    public void setColdAir(int a) {
        entityData.set(COLD_AIR, Mth.clamp(a, 0, CAPACITY));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag a) {
        setColdAir(a.getInt("ColdAir"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag a) {
        a.putInt("ColdAir", getColdAir());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.35;
    }

    @Override
    protected void positionRider(Entity a, Entity.MoveFunction b) {
        if (hasPassenger(a)) {
            Vec3 c = getDeltaMovement();
            b.accept(a, getX() + c.x, getY() + getPassengersRidingOffset(), getZ() + c.z);
        }
    }

    @Override
    protected boolean canAddPassenger(Entity a) {
        return getPassengers().isEmpty() && a instanceof Player;
    }

    @Override
    public LivingEntity getControllingPassenger() {
        Entity a = getFirstPassenger();
        return a instanceof LivingEntity b ? b : null;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    protected double topSpeed(boolean a) {
        return a ? 0.62 : 0.16;
    }

    protected double accelStep(boolean a) {
        return a ? 0.10 : 0.03;
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity a = getControllingPassenger();
        if (a instanceof Player b) {
            setYRot(b.getYRot());
            setXRot(0);
            float c = b.zza;
            float d = b.xxa;
            boolean e = Math.abs(c) > 0.02f || Math.abs(d) > 0.02f;
            boolean f = getColdAir() > 0;
            double g = topSpeed(f);
            Vec3 h = getDeltaMovement();
            double i = h.x * 0.82;
            double j = h.z * 0.82;
            if (e) {
                float k = getYRot() * ((float) Math.PI / 180f);
                double l = -Math.sin(k) * c + Math.cos(k) * d;
                double m = Math.cos(k) * c + Math.sin(k) * d;
                double n = Math.sqrt(l * l + m * m);
                if (n > 1e-3) {
                    l /= n;
                    m /= n;
                }
                i += l * accelStep(f);
                j += m * accelStep(f);
                double o = Math.sqrt(i * i + j * j);
                if (o > g) {
                    i = i / o * g;
                    j = j / o * g;
                }
                if (f && !level().isClientSide) {
                    counter++;
                    if (counter >= 10) {
                        counter = 0;
                        setColdAir(getColdAir() - 1);
                    }
                }
            }
            double p = h.y;
            if (!isNoGravity()) p -= 0.08;
            setDeltaMovement(i, p, j);
            boolean q = onGround();
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().multiply(0.98, 1.0, 0.98));
            if (q && onGround() && f && e && horizontalCollision) {
                setDeltaMovement(getDeltaMovement().x, 0.46, getDeltaMovement().z);
            }
            if (onGround() && getDeltaMovement().y < 0) setDeltaMovement(getDeltaMovement().x, 0, getDeltaMovement().z);
            fallDistance = 0;
        } else {
            Vec3 h = getDeltaMovement();
            double p = isNoGravity() ? h.y : h.y - 0.08;
            setDeltaMovement(h.x * 0.8, p, h.z * 0.8);
            move(MoverType.SELF, getDeltaMovement());
            if (onGround()) setDeltaMovement(getDeltaMovement().x, 0, getDeltaMovement().z);
        }
        yRotO = getYRot();
        xRotO = getXRot();
    }

    @Override
    public InteractionResult interact(Player a, InteractionHand b) {
        ItemStack c = a.getItemInHand(b);
        if (c.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            if (getColdAir() + 1000 > CAPACITY) return InteractionResult.PASS;
            if (!level().isClientSide) {
                setColdAir(getColdAir() + 1000);
                ItemStack d = new ItemStack(Items.BUCKET);
                if (!a.getAbilities().instabuild) {
                    if (c.getCount() == 1) a.setItemInHand(b, d);
                    else {
                        c.shrink(1);
                        if (!a.getInventory().add(d)) a.drop(d, false);
                    }
                }
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.BUCKET_EMPTY, SoundSource.NEUTRAL, 1f, 1f);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (c.getItem() instanceof PortableColdAirTankItem) {
            int d = Math.min(Math.min(PortableColdAirTankItem.getColdAir(c), CAPACITY - getColdAir()), 1000);
            if (d <= 0) return InteractionResult.PASS;
            if (!level().isClientSide) {
                PortableColdAirTankItem.setColdAir(c, PortableColdAirTankItem.getColdAir(c) - d);
                setColdAir(getColdAir() + d);
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.BUCKET_EMPTY, SoundSource.NEUTRAL, 0.8f, 1.3f);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (getPassengers().isEmpty() && !a.isShiftKeyDown()) {
            if (!level().isClientSide) a.startRiding(this);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean hurt(DamageSource a, float b) {
        if (level().isClientSide || isInvulnerableTo(a)) return false;
        if (b <= 0 || !getPassengers().isEmpty()) return false;
        if (!(a.getEntity() instanceof Player)) return false;
        discard();
        Block.popResource(level(), blockPosition(), new ItemStack(ModBlocks.HOVERCRAFT_ITEM.get()));
        return true;
    }
}