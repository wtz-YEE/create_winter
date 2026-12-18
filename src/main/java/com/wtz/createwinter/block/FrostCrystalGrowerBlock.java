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
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class FrostCrystalGrowerBlock extends BaseEntityBlock {
    public FrostCrystalGrowerBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new FrostCrystalGrowerBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return a.isClientSide ? null : createTickerHelper(c, ModBlocks.FROST_CRYSTAL_GROWER_ENTITY.get(), FrostCrystalGrowerBlockEntity::tick);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        BlockEntity g = b.getBlockEntity(c);
        if (!(g instanceof FrostCrystalGrowerBlockEntity h)) return InteractionResult.PASS;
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
        if (!i.isEmpty()) {
            if (h.getInventory().isItemValid(0, i)) {
                if (!b.isClientSide) {
                    ItemStack j = ItemHandlerHelper.insertItem(h.getInventory(), i.copy(), false);
                    d.setItemInHand(e, j);
                }
                return InteractionResult.sidedSuccess(b.isClientSide);
            }
            return InteractionResult.PASS;
        }
        if (!b.isClientSide) {
            ItemStack j = h.getInventory().getStackInSlot(1);
            if (j.isEmpty()) j = h.getInventory().getStackInSlot(0);
            if (!j.isEmpty()) {
                ItemStack k = j.copy();
                int l = k.isEmpty() ? 1 : 0;
                if (h.getInventory().getStackInSlot(1).isEmpty()) h.getInventory().setStackInSlot(0, ItemStack.EMPTY);
                else h.getInventory().setStackInSlot(1, ItemStack.EMPTY);
                if (!d.getInventory().add(k)) d.drop(k, false);
            }
        }
        return InteractionResult.sidedSuccess(b.isClientSide);
    }
}