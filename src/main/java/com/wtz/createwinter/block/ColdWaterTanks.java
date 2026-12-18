package com.wtz.createwinter.block;

import com.wtz.createwinter.registry.ModFluids;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;

public class ColdWaterTanks implements IFluidHandler {
    public final FluidTank cold;
    public final FluidTank water;

    public ColdWaterTanks(int a, Runnable b) {
        cold = new FluidTank(a) {
            @Override
            public boolean isFluidValid(FluidStack c) {
                return c.getFluid() == ModFluids.COLD_AIR.get();
            }

            @Override
            protected void onContentsChanged() {
                b.run();
            }
        };
        water = new FluidTank(a) {
            @Override
            public boolean isFluidValid(FluidStack c) {
                return c.getFluid() == Fluids.WATER;
            }

            @Override
            protected void onContentsChanged() {
                b.run();
            }
        };
    }

    public int getCold() {
        return cold.getFluid().getFluid() == ModFluids.COLD_AIR.get() ? cold.getFluidAmount() : 0;
    }

    public int getWater() {
        return water.getFluid().getFluid() == Fluids.WATER ? water.getFluidAmount() : 0;
    }

    public int addCold(int a) {
        if (a <= 0) return 0;
        FluidStack b = new FluidStack(ModFluids.COLD_AIR.get(), a);
        return cold.fill(b, FluidAction.EXECUTE);
    }

    public int addWater(int a) {
        if (a <= 0) return 0;
        FluidStack b = new FluidStack(Fluids.WATER, a);
        return water.fill(b, FluidAction.EXECUTE);
    }

    public int drainCold(int a) {
        if (a <= 0 || getCold() <= 0) return 0;
        return cold.drain(Math.min(a, getCold()), FluidAction.EXECUTE).getAmount();
    }

    public int drainWater(int a) {
        if (a <= 0 || getWater() <= 0) return 0;
        return water.drain(Math.min(a, getWater()), FluidAction.EXECUTE).getAmount();
    }

    @Override
    public int getTanks() {
        return 2;
    }

    @Override
    public FluidStack getFluidInTank(int a) {
        return a == 0 ? cold.getFluid() : (a == 1 ? water.getFluid() : FluidStack.EMPTY);
    }

    @Override
    public int getTankCapacity(int a) {
        return a == 0 ? cold.getCapacity() : (a == 1 ? water.getCapacity() : 0);
    }

    @Override
    public boolean isFluidValid(int a, FluidStack b) {
        if (a == 0) return cold.isFluidValid(b);
        if (a == 1) return water.isFluidValid(b);
        return false;
    }

    @Override
    public int fill(FluidStack a, FluidAction b) {
        if (a.isEmpty()) return 0;
        if (a.getFluid() == ModFluids.COLD_AIR.get()) return cold.fill(a, b);
        if (a.getFluid() == Fluids.WATER) return water.fill(a, b);
        return 0;
    }

    @Override
    public FluidStack drain(FluidStack a, FluidAction b) {
        if (a.isEmpty()) return FluidStack.EMPTY;
        if (a.getFluid() == ModFluids.COLD_AIR.get()) return cold.drain(a, b);
        if (a.getFluid() == Fluids.WATER) return water.drain(a, b);
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int a, FluidAction b) {
        if (a <= 0) return FluidStack.EMPTY;
        FluidStack c = cold.drain(a, b);
        if (!c.isEmpty()) return c;
        return water.drain(a, b);
    }
}