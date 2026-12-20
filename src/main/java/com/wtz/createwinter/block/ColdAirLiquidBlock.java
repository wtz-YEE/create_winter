package com.wtz.createwinter.block;

import com.wtz.createwinter.WinterConfig;
import com.wtz.createwinter.event.ColdManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

public class ColdAirLiquidBlock extends LiquidBlock {
    public ColdAirLiquidBlock(FlowingFluid a, Properties b) {
        super(a, b);
    }

    @Override
    public void onPlace(BlockState a, Level b, BlockPos c, BlockState d, boolean e) {
        super.onPlace(a, b, c, d, e);
        if (!b.isClientSide() && a.getValue(LEVEL) == 0) {
            b.scheduleTick(c, this, WinterConfig.COLD_FLUID_EVAPORATE_TICKS.get());
        }
    }

    @Override
    public void tick(BlockState a, ServerLevel b, BlockPos c, RandomSource d) {
        if (a.getValue(LEVEL) != 0) return;
        b.removeBlock(c, false);
        int e = WinterConfig.COLD_FLUID_EVAPORATE_RADIUS.get();
        float f = WinterConfig.COLD_FLUID_EVAPORATE_COLD.get().floatValue();
        ColdManager.burstCold(b, c, e, f);
        b.sendParticles(ParticleTypes.SNOWFLAKE, c.getX() + 0.5, c.getY() + 0.5, c.getZ() + 0.5, 24, 1.2, 0.4, 1.2, 0.02);
        b.sendParticles(ParticleTypes.CLOUD, c.getX() + 0.5, c.getY() + 0.6, c.getZ() + 0.5, 12, 1.0, 0.3, 1.0, 0.01);
        b.playSound(null, c, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7f, 1.4f);
    }
}