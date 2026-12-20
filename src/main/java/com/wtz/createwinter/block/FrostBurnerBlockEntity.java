package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class FrostBurnerBlockEntity extends BlazeBurnerBlockEntity implements IHaveGoggleInformation, ColdEmitter {
    public static final int MAX_FUEL = 4800;
    private int workTick;

    @Override
    public int getColdRange() {
        return 5 + getStage() * 2;
    }

    @Override
    public float getColdStrength() {
        int a = getStage();
        return a > 0 ? 0.3f + 0.15f * a : 0f;
    }

    public FrostBurnerBlockEntity(BlockPos p, BlockState s) {
        super(ModBlocks.FROST_BURNER_ENTITY.get(), p, s);
    }

    public int getFuel() {
        return activeFuel == FuelType.NONE ? 0 : remainingBurnTime;
    }

    public float getHeadAngle(float a) {
        return headAngle.getValue(a);
    }

    public int getStage() {
        return stageOf(getHeatLevel());
    }

    private static int stageOf(HeatLevel a) {
        return switch (a) {
            case NONE -> 0;
            case SMOULDERING, FADING -> 1;
            case KINDLED -> 2;
            case SEETHING -> 3;
        };
    }

    @Override
    public void tick() {
        int a = remainingBurnTime;
        super.tick();
        if (level == null || level.isClientSide) return;
        if (!(level instanceof ServerLevel b)) return;
        if (a > 0 && remainingBurnTime <= 0) {
            b.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 1.4f);
        }
        workTick++;
        int c = getStage();
        if (c <= 0) return;
        if (workTick % 20 == 0) {
            applyCold(b, worldPosition, c);
            sendData();
        }
        if (workTick % 100 == 0) {
            b.playSound(null, worldPosition, SoundEvents.POWDER_SNOW_FALL, SoundSource.BLOCKS, 0.6f, 0.8f + b.random.nextFloat() * 0.3f);
        }
    }

    @Override
    public boolean tryUpdateFuel(ItemStack a, boolean b, boolean c) {
        if (isCreative) return false;
        int d = FrostBurnerBlock.fuelValue(a);
        if (d <= 0) return false;
        if (getFuel() >= MAX_FUEL) return false;
        if (c) return true;
        boolean e = getFuel() <= 0;
        activeFuel = FuelType.NORMAL;
        remainingBurnTime = Math.min(MAX_FUEL, remainingBurnTime + d);
        if (level == null) return true;
        if (level.isClientSide) {
            spawnParticleBurst(false);
            return true;
        }
        HeatLevel f = getHeatLevelFromBlock();
        playSound();
        updateBlockState();
        if (e || f != getHeatLevelFromBlock()) {
            level.playSound(null, worldPosition, SoundEvents.SNOW_PLACE, SoundSource.BLOCKS, 0.7f, 0.9f + level.random.nextFloat() * 0.2f);
        }
        setChanged();
        return true;
    }

    @Override
    public boolean isCreativeFuel(ItemStack a) {
        return false;
    }

    @Override
    protected HeatLevel getHeatLevel() {
        if (activeFuel == FuelType.NONE || remainingBurnTime <= 0) return HeatLevel.NONE;
        if (remainingBurnTime <= 1200) return HeatLevel.FADING;
        if (remainingBurnTime <= 3000) return HeatLevel.KINDLED;
        return HeatLevel.SEETHING;
    }

    @Override
    public boolean isValidBlockAbove() {
        return getHeatLevelFromBlock().isAtLeast(HeatLevel.FADING);
    }

    @Override
    protected void playSound() {
        if (level == null) return;
        level.playSound(null, worldPosition, SoundEvents.SNOW_PLACE, SoundSource.BLOCKS, 0.125f + level.random.nextFloat() * 0.125f, 0.85f + level.random.nextFloat() * 0.2f);
    }

    @Override
    protected void spawnParticles(HeatLevel a, double b) {
        if (level == null || a == HeatLevel.NONE) return;
        RandomSource c = level.random;
        if (c.nextInt(2) != 0) return;
        int d = stageOf(a);
        double e = worldPosition.getX() + 0.5;
        double f = worldPosition.getY() + 0.82;
        double g = worldPosition.getZ() + 0.5;
        double h = (c.nextDouble() - 0.5) * 0.45;
        double i = (c.nextDouble() - 0.5) * 0.45;
        for (int j = 0; j < d; j++) {
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, e + h, f, g + i, (c.nextDouble() - 0.5) * 0.04, 0.04 + c.nextDouble() * 0.08, (c.nextDouble() - 0.5) * 0.04);
        }
        level.addParticle(ParticleTypes.SNOWFLAKE, e + (c.nextDouble() - 0.5) * 1.8, f + 0.7, g + (c.nextDouble() - 0.5) * 1.8, 0.03, 0.02, 0.03);
        if (c.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.END_ROD, e + h, f + 0.2, g + i, 0.0, 0.03, 0.0);
        }
    }

    @Override
    public void spawnParticleBurst(boolean a) {
        if (level == null) return;
        RandomSource b = level.random;
        double c = worldPosition.getX() + 0.5;
        double d = worldPosition.getY() + 0.5;
        double e = worldPosition.getZ() + 0.5;
        for (int f = 0; f < 16; f++) {
            double g = (b.nextDouble() - 0.5) * 0.8;
            double h = (b.nextDouble() - 0.5) * 0.5;
            double i = (b.nextDouble() - 0.5) * 0.8;
            level.addParticle(f % 3 == 0 ? ParticleTypes.SNOWFLAKE : ParticleTypes.SOUL_FIRE_FLAME, c + g, d + h, e + i, 0.02, 0.05, 0.02);
        }
    }

    private void applyCold(ServerLevel a, BlockPos p, int stage) {
        int r = stage + 2;
        if (workTick % 40 == 0) {
            int tries = 10 * stage;
            for (int i = 0; i < tries; i++) {
                BlockPos q = p.offset(a.random.nextInt(r * 2 + 1) - r, a.random.nextInt(3) - 1, a.random.nextInt(r * 2 + 1) - r);
                BlockState s = a.getBlockState(q);
                if (s.is(Blocks.WATER)) {
                    a.setBlockAndUpdate(q, Blocks.ICE.defaultBlockState());
                } else if (s.is(BlockTags.FIRE)) {
                    a.removeBlock(q, false);
                } else if (stage >= 3 && s.is(Blocks.LAVA)) {
                    a.setBlockAndUpdate(q, Blocks.OBSIDIAN.defaultBlockState());
                }
            }
        }
        AABB box = new AABB(p).inflate(r);
        for (LivingEntity e : a.getEntitiesOfClass(LivingEntity.class, box)) {
            double d = e.distanceToSqr(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5);
            if (d > (double) r * r) continue;
            e.clearFire();
            if (!e.isSpectator()) {
                e.setTicksFrozen(Math.min(300, e.getTicksFrozen() + 30 * stage));
            }
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        int c = getStage();
        int d = getFuel();
        a.add(Component.translatable("create_winter.goggles.fuel", (d + 19) / 20, c).withStyle(c > 0 ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        a.add(Component.translatable(c > 0 ? "create_winter.goggles.working" : "create_winter.goggles.idle").withStyle(c > 0 ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void read(CompoundTag a, boolean b) {
        super.read(a, b);
        if (a.contains("Fuel") && !a.contains("burnTimeRemaining")) {
            remainingBurnTime = Math.min(MAX_FUEL, Math.max(0, a.getInt("Fuel")));
            activeFuel = remainingBurnTime > 0 ? FuelType.NORMAL : FuelType.NONE;
        }
    }
}