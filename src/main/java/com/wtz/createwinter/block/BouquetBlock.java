package com.wtz.createwinter.block;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public class BouquetBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = box(4, 0, 4, 12, 12, 12);

    public BouquetBlock(Properties a) {
        super(a);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> a) {
        a.add(FACING);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new BouquetBlockEntity(a, b);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext a) {
        return defaultBlockState().setValue(FACING, a.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState a, BlockGetter b, BlockPos c, CollisionContext d) {
        return SHAPE;
    }

    @Override
    public List<ItemStack> getDrops(BlockState a, LootParams.Builder b) {
        List<ItemStack> c = super.getDrops(a, b);
        BlockEntity d = b.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (d instanceof BouquetBlockEntity e) {
            for (ItemStack f : c) {
                if (f.is(ModBlocks.BOUQUET_ITEM.get())) f.getOrCreateTag().putIntArray("Colors", e.getColors().clone());
            }
        }
        return c;
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter a, BlockPos b, BlockState c) {
        ItemStack d = super.getCloneItemStack(a, b, c);
        if (a.getBlockEntity(b) instanceof BouquetBlockEntity e) d.getOrCreateTag().putIntArray("Colors", e.getColors().clone());
        return d;
    }

    @Override
    public boolean canSurvive(BlockState a, LevelReader b, BlockPos c) {
        return b.getBlockState(c.below()).isSolidRender(b, c.below());
    }

    @Override
    public BlockState updateShape(BlockState a, Direction b, BlockState c, LevelAccessor d, BlockPos e, BlockPos f) {
        return !a.canSurvive(d, e) ? Blocks.AIR.defaultBlockState() : super.updateShape(a, b, c, d, e, f);
    }
}