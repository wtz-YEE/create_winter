package com.wtz.createwinter.block;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.wtz.createwinter.WinterConfig;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;

import javax.annotation.Nullable;
import java.util.List;

public class ColdAirMakerBlockEntity extends KineticBlockEntity implements ColdEmitter {
    public static final int CAPACITY = 1000;
    private int timer;
    private float prod;
    private boolean active;

    @Override
    public int getColdRange() {
        return 5;
    }

    @Override
    public float getColdStrength() {
        if (active) return 0.45f;
        return getColdAir() > 0 ? 0.25f : 0f;
    }
    private final Tank tank = new Tank();
    private LazyOptional<IFluidHandler> cap = LazyOptional.of(() -> tank);

    public ColdAirMakerBlockEntity(BlockPos p, BlockState s) {
        super(ModBlocks.COLD_AIR_MAKER_ENTITY.get(), p, s);
    }

    public class Tank extends FluidTank {
        public Tank() {
            super(CAPACITY);
        }

        @Override
        public boolean isFluidValid(FluidStack a) {
            return false;
        }

        @Override
        public int fill(FluidStack a, FluidAction b) {
            return 0;
        }

        @Override
        protected void onContentsChanged() {
            setChanged();
            sync();
        }

        public void changed() {
            onContentsChanged();
        }

        public void add(int a) {
            if (a <= 0) return;
            if (!getFluid().isEmpty() && getFluid().getFluid() != ModFluids.COLD_AIR.get()) return;
            int b = Math.min(CAPACITY, getFluidAmount() + a);
            if (b == getFluidAmount()) return;
            setFluid(new FluidStack(ModFluids.COLD_AIR.get(), b));
            changed();
        }
    }

    private void sync() {
        if (level != null && !level.isClientSide) {
            sendData();
        }
    }

    public boolean hasColdAir() {
        return tank.getFluidAmount() >= CAPACITY && tank.getFluid().getFluid() == ModFluids.COLD_AIR.get();
    }

    public int getColdAir() {
        return tank.getFluid().getFluid() == ModFluids.COLD_AIR.get() ? tank.getFluidAmount() : 0;
    }

    public int drainColdAir(int a) {
        if (a <= 0 || getColdAir() <= 0) return 0;
        FluidStack b = tank.drain(Math.min(a, getColdAir()), IFluidHandler.FluidAction.EXECUTE);
        tank.changed();
        return b.getAmount();
    }

    public void drainTank() {
        tank.setFluid(FluidStack.EMPTY);
        tank.changed();
    }

    public IFluidHandler getTankHandler() {
        return tank;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;
        BlockPos p = worldPosition.below();
        BlockState s = level.getBlockState(p);
        int stage = 0;
        if (s.getBlock() instanceof FrostBurnerBlock) {
            BlockEntity e = level.getBlockEntity(p);
            if (e instanceof FrostBurnerBlockEntity f && f.getFuel() > 0) {
                stage = f.getStage();
            }
        }
        boolean spinning = Math.abs(getSpeed()) > 0 && !isOverStressed();
        boolean now = stage > 0 && spinning;
        if (now != active) {
            active = now;
            sync();
        }
        if (!now) {
            timer = 0;
            prod = 0f;
            return;
        }
        if (tank.getFluidAmount() >= tank.getCapacity()) {
            timer = 0;
            prod = 0f;
            return;
        }
        timer++;
        float f = Math.abs(getSpeed()) / 32f;
        prod += stage * 50f * WinterConfig.MAKER_OUTPUT_MULTIPLIER.get().floatValue() * f / 20f;
        if (timer >= 5 && prod >= 1f) {
            timer = 0;
            int g = (int) prod;
            prod -= g;
            tank.add(g);
            if (level instanceof ServerLevel a) {
                a.sendParticles(ParticleTypes.SNOWFLAKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05, worldPosition.getZ() + 0.5, 2, 0.3, 0.1, 0.3, 0.01);
            }
        }
    }

    @Override
    public float calculateStressApplied() {
        lastStressApplied = WinterConfig.MAKER_STRESS_IMPACT.get().floatValue();
        return lastStressApplied;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        super.addToGoggleTooltip(a, b);
        a.add(Component.translatable("create_winter.goggles.cold_air", tank.getFluidAmount(), CAPACITY).withStyle(ChatFormatting.AQUA));
        a.add(Component.translatable(active ? "create_winter.goggles.working" : "create_winter.goggles.idle").withStyle(active ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        if (!active) {
            a.add(Component.translatable("create_winter.goggles.maker_hint").withStyle(ChatFormatting.DARK_GRAY));
        }
        return true;
    }

    @Override
    protected void write(CompoundTag a, boolean b) {
        super.write(a, b);
        CompoundTag c = new CompoundTag();
        tank.writeToNBT(c);
        a.put("Tank", c);
        a.putBoolean("Active", active);
        a.putFloat("Prod", prod);
    }

    @Override
    protected void read(CompoundTag a, boolean b) {
        super.read(a, b);
        if (a.contains("Tank")) tank.readFromNBT(a.getCompound("Tank"));
        active = a.getBoolean("Active");
        prod = a.getFloat("Prod");
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> a, @Nullable Direction b) {
        if (a == ForgeCapabilities.FLUID_HANDLER) return cap.cast();
        return super.getCapability(a, b);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        cap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        cap = LazyOptional.of(() -> tank);
    }
}