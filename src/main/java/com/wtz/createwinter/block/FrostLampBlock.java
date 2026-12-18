package com.wtz.createwinter.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class FrostLampBlock extends Block {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public FrostLampBlock(Properties a) {
        super(a);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> a) {
        a.add(LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext a) {
        return defaultBlockState().setValue(LIT, a.getLevel().hasNeighborSignal(a.getClickedPos()));
    }

    @Override
    public void neighborChanged(BlockState a, Level b, BlockPos c, Block d, BlockPos e, boolean f) {
        boolean g = b.hasNeighborSignal(c);
        if (a.getValue(LIT) != g) b.setBlock(c, a.setValue(LIT, g), 3);
    }

    @Override
    public int getLightEmission(BlockState a, BlockGetter b, BlockPos c) {
        return a.getValue(LIT) ? 14 : 3;
    }
}