package com.wtz.createwinter.block;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class FlowerStandBlock extends BaseEntityBlock {
    public FlowerStandBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new FlowerStandBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return a.isClientSide ? null : createTickerHelper(c, ModBlocks.FLOWER_STAND_ENTITY.get(), FlowerStandBlockEntity::tick);
    }

    @Override
    public void onRemove(BlockState a, Level b, BlockPos c, BlockState d, boolean e) {
        if (!a.is(d.getBlock()) && b.getBlockEntity(c) instanceof FlowerStandBlockEntity g) {
            for (int i = 0; i < g.getInventory().getSlots(); i++) {
                ItemStack h = g.getInventory().getStackInSlot(i);
                if (!h.isEmpty()) Block.popResource(b, c, h);
            }
        }
        super.onRemove(a, b, c, d, e);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof FlowerStandBlockEntity g)) return InteractionResult.PASS;
        ItemStack h = d.getItemInHand(e);
        if (h.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            int i = g.getCold().fill(new FluidStack(ModFluids.COLD_AIR.get(), 1000), IFluidHandler.FluidAction.SIMULATE);
            if (i < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                g.getCold().fill(new FluidStack(ModFluids.COLD_AIR.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
                ItemStack j = new ItemStack(Items.BUCKET);
                if (!d.getAbilities().instabuild) {
                    if (h.getCount() == 1) d.setItemInHand(e, j);
                    else {
                        h.shrink(1);
                        if (!d.getInventory().add(j)) d.drop(j, false);
                    }
                }
                b.playSound(null, c, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1.3f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (!h.isEmpty()) {
            for (int i = 0; i < 4; i++) {
                if (!g.getInventory().isItemValid(i, h)) continue;
                ItemStack j = g.getInventory().getStackInSlot(i);
                if (!j.isEmpty() && !ItemStack.isSameItemSameTags(j, h)) continue;
                if (!b.isClientSide) {
                    ItemStack k = g.getInventory().insertItem(i, h.copyWithCount(1), false);
                    if (k.isEmpty() && !d.getAbilities().instabuild) h.shrink(1);
                    b.playSound(null, c, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.6f, 1.3f);
                }
                return InteractionResult.sidedSuccess(b.isClientSide);
            }
            return InteractionResult.PASS;
        }
        if (!b.isClientSide) {
            for (int i = 3; i >= 0; i--) {
                ItemStack j = g.getInventory().getStackInSlot(i);
                if (j.isEmpty()) continue;
                ItemStack k = g.getInventory().extractItem(i, j.getCount(), false);
                if (!d.getInventory().add(k)) d.drop(k, false);
                break;
            }
        }
        return InteractionResult.sidedSuccess(b.isClientSide);
    }
}