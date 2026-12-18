package com.wtz.createwinter.fluid;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.fluids.ForgeFlowingFluid;

public abstract class ColdAirFluid extends ForgeFlowingFluid {
    public static ForgeFlowingFluid.Properties props() {
        return new ForgeFlowingFluid.Properties(ModFluids.COLD_AIR_TYPE, ModFluids.COLD_AIR, ModFluids.COLD_AIR_FLOWING)
                .block(ModBlocks.COLD_AIR_BLOCK)
                .bucket(ModBlocks.COLD_AIR_BUCKET)
                .slopeFindDistance(3)
                .levelDecreasePerBlock(2)
                .tickRate(4)
                .explosionResistance(100f);
    }

    protected ColdAirFluid(Properties a) {
        super(a);
    }

    public static class Source extends ColdAirFluid {
        public Source() {
            super(props());
        }

        @Override
        public boolean isSource(FluidState a) {
            return true;
        }

        @Override
        public int getAmount(FluidState a) {
            return 8;
        }
    }

    public static class Flowing extends ColdAirFluid {
        public Flowing() {
            super(props());
        }

        @Override
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> a) {
            super.createFluidStateDefinition(a);
            a.add(LEVEL);
        }

        @Override
        public boolean isSource(FluidState a) {
            return false;
        }

        @Override
        public int getAmount(FluidState a) {
            return a.getValue(LEVEL);
        }
    }
}