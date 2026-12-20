package com.wtz.createwinter.entity;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.tags.FluidTags;

public class IceSkiff extends ColdAirHovercraft {
    public IceSkiff(EntityType<?> a, Level b) {
        super(a, b);
        setMaxUpStep(0.8f);
    }

    public IceSkiff(Level a, double b, double c, double d) {
        this(ModEntities.ICE_SKIFF.get(), a);
        setPos(b, c, d);
    }

    private boolean onIce() {
        BlockPos a = blockPosition().below();
        BlockState b = level().getBlockState(a);
        return b.is(Blocks.ICE) || b.is(Blocks.PACKED_ICE) || b.is(Blocks.BLUE_ICE) || b.is(Blocks.FROSTED_ICE) || b.is(Blocks.SNOW) || b.is(Blocks.SNOW_BLOCK) || b.is(ModBlocks.ICE_BRICKS.get()) || b.is(ModBlocks.FROST_BRICKS.get());
    }

    private boolean onWater() {
        return level().getFluidState(blockPosition()).is(FluidTags.WATER) || level().getFluidState(blockPosition().below()).is(FluidTags.WATER);
    }

    @Override
    protected double topSpeed(boolean a) {
        if (onWater()) return a ? 1.05 : 0.30;
        if (onIce()) return a ? 0.78 : 0.22;
        return a ? 0.34 : 0.13;
    }

    @Override
    protected double accelStep(boolean a) {
        if (onWater()) return a ? 0.14 : 0.055;
        if (onIce()) return a ? 0.13 : 0.05;
        return a ? 0.07 : 0.03;
    }

    @Override
    public void tick() {
        super.tick();
        if (onWater()) {
            Vec3 a = getDeltaMovement();
            setDeltaMovement(a.x * 0.985, Math.max(a.y, 0.015), a.z * 0.985);
            fallDistance = 0;
        }
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.34;
    }

    @Override
    public boolean hurt(DamageSource a, float b) {
        if (level().isClientSide || isInvulnerableTo(a)) return false;
        if (b <= 0 || !getPassengers().isEmpty()) return false;
        if (!(a.getEntity() instanceof Player)) return false;
        discard();
        Block.popResource(level(), blockPosition(), new ItemStack(ModBlocks.ICE_SKIFF.get()));
        return true;
    }
}
