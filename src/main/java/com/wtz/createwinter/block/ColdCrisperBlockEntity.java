package com.wtz.createwinter.block;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import com.wtz.createwinter.util.BrittleOre;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;

import javax.annotation.Nullable;

public class ColdCrisperBlockEntity extends KineticBlockEntity implements ColdEmitter {
    public static final float REQUIRED = 5120f;
    public static final int COLD_COST = 25;
    private float progress;
    private boolean running;
    private int syncTick;
    private final Tank tank = new Tank();
    private LazyOptional<IFluidHandler> fluidCap = LazyOptional.of(() -> tank);

    public ColdCrisperBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.COLD_CRISPER_ENTITY.get(), a, b);
    }

    @Override
    public int getColdRange() {
        return 6;
    }

    @Override
    public float getColdStrength() {
        if (running) return 0.5f;
        return tank.getFluidAmount() > 0 ? 0.2f : 0f;
    }

    public class Tank extends FluidTank {
        public Tank() {
            super(1000);
        }

        @Override
        public boolean isFluidValid(FluidStack a) {
            return a.getFluid() == ModFluids.COLD_AIR.get();
        }

        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide) sendData();
        }
    }

    public FluidTank getTank() {
        return tank;
    }

    public float getProgress() {
        return progress;
    }

    public boolean isRunning() {
        return running;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;
        float a = Math.abs(getSpeed());
        boolean b = a > 0 && !isOverStressed() && tank.getFluidAmount() >= COLD_COST && tank.getFluid().getFluid() == ModFluids.COLD_AIR.get();
        BlockEntity e = b ? level.getBlockEntity(worldPosition.below(2)) : null;
        DepotBlockEntity d = e instanceof DepotBlockEntity f ? f : null;
        ItemStack in = d == null ? ItemStack.EMPTY : d.getHeldItem();
        boolean run = b && d != null && BrittleOre.canCrisp(in);
        if (run) {
            progress += a;
            if (progress >= REQUIRED) {
                progress = 0;
                BrittleOre.makeBrittle(in);
                d.setHeldItem(in);
                d.setChanged();
                tank.drain(COLD_COST, IFluidHandler.FluidAction.EXECUTE);
                if (level instanceof ServerLevel h) {
                    h.sendParticles(ParticleTypes.SNOWFLAKE, worldPosition.getX() + 0.5, worldPosition.getY() - 1.2, worldPosition.getZ() + 0.5, 16, 0.35, 0.25, 0.35, 0.03);
                    h.sendParticles(ParticleTypes.ITEM_SNOWBALL, worldPosition.getX() + 0.5, worldPosition.getY() - 1.5, worldPosition.getZ() + 0.5, 4, 0.25, 0.1, 0.25, 0.01);
                    h.playSound(null, worldPosition.below(2), SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 0.65f, 1.35f);
                }
                sendData();
            }
        }
        if (!run) progress = Math.max(0f, progress - Math.max(1f, a * 0.5f));
        if (run != running) {
            running = run;
            sendData();
        }
        if (++syncTick >= 5) {
            syncTick = 0;
            if (running || progress > 0) sendData();
        }
    }

    @Override
    public float calculateStressApplied() {
        lastStressApplied = 4.0f;
        return lastStressApplied;
    }

    @Override
    public boolean addToGoggleTooltip(java.util.List<Component> a, boolean b) {
        super.addToGoggleTooltip(a, b);
        a.add(Component.translatable("create_winter.goggles.cold_air", tank.getFluidAmount(), 1000).withStyle(ChatFormatting.AQUA));
        a.add(Component.translatable("create_winter.goggles.progress", (int) (progress / REQUIRED * 100)).withStyle(ChatFormatting.YELLOW));
        a.add(Component.translatable(running ? "create_winter.goggles.working" : "create_winter.goggles.idle").withStyle(running ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        a.add(Component.translatable("create_winter.goggles.cold_crisper_hint").withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag a, boolean b) {
        super.write(a, b);
        CompoundTag c = new CompoundTag();
        tank.writeToNBT(c);
        a.put("Tank", c);
        a.putFloat("Progress", progress);
        a.putBoolean("Running", running);
    }

    @Override
    protected void read(CompoundTag a, boolean b) {
        super.read(a, b);
        if (a.contains("Tank")) tank.readFromNBT(a.getCompound("Tank"));
        progress = a.getFloat("Progress");
        running = a.getBoolean("Running");
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> a, @Nullable Direction b) {
        if (a == ForgeCapabilities.FLUID_HANDLER) return fluidCap.cast();
        return super.getCapability(a, b);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        fluidCap = LazyOptional.of(() -> tank);
    }
}
