package com.wtz.createwinter.block;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class SnowMakerBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public SnowMakerBlock(Properties a) {
        super(a);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> a) {
        a.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext a) {
        return defaultBlockState().setValue(FACING, a.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState a, Rotation b) {
        return a.setValue(FACING, b.rotate(a.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState a, Mirror b) {
        return a.rotate(b.getRotation(a.getValue(FACING)));
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new SnowMakerBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return a.isClientSide ? null : createTickerHelper(c, ModBlocks.SNOW_MAKER_ENTITY.get(), SnowMakerBlockEntity::tick);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        BlockEntity g = b.getBlockEntity(c);
        if (!(g instanceof SnowMakerBlockEntity h)) return InteractionResult.PASS;
        ItemStack i = d.getItemInHand(e);
        if (i.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            FluidStack j = new FluidStack(ModFluids.COLD_AIR.get(), 1000);
            if (h.getTanks().fill(j, IFluidHandler.FluidAction.SIMULATE) < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.getTanks().fill(j, IFluidHandler.FluidAction.EXECUTE);
                ItemStack k = new ItemStack(Items.BUCKET);
                if (!d.getAbilities().instabuild) {
                    if (i.getCount() == 1) d.setItemInHand(e, k);
                    else {
                        i.shrink(1);
                        if (!d.getInventory().add(k)) d.drop(k, false);
                    }
                }
                b.playSound(null, c, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.is(Items.WATER_BUCKET)) {
            FluidStack j = new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1000);
            if (h.getTanks().fill(j, IFluidHandler.FluidAction.SIMULATE) < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.getTanks().fill(j, IFluidHandler.FluidAction.EXECUTE);
                ItemStack k = new ItemStack(Items.BUCKET);
                if (!d.getAbilities().instabuild) {
                    if (i.getCount() == 1) d.setItemInHand(e, k);
                    else {
                        i.shrink(1);
                        if (!d.getInventory().add(k)) d.drop(k, false);
                    }
                }
                b.playSound(null, c, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.isEmpty()) {
            if (!b.isClientSide) {
                if (d.isShiftKeyDown()) h.cycleWidth();
                else h.togglePowder();
                d.displayClientMessage(Component.translatable("message.create_winter.snow_maker", h.getWidth(), Component.translatable(h.isPowder() ? "message.create_winter.snow_maker.powder" : "message.create_winter.snow_maker.layer")), true);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }
}