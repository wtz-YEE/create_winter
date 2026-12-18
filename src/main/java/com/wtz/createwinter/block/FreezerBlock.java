package com.wtz.createwinter.block;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class FreezerBlock extends DirectionalKineticBlock implements IBE<FreezerBlockEntity> {
    public FreezerBlock(Properties a) {
        super(a);
    }

    @Override
    public VoxelShape getShape(BlockState a, BlockGetter b, BlockPos c, CollisionContext d) {
        return Shapes.block();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState a) {
        return a.getValue(FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader a, BlockPos b, BlockState c, Direction d) {
        return d.getAxis() == c.getValue(FACING).getAxis();
    }

    @Override
    public Class<FreezerBlockEntity> getBlockEntityClass() {
        return FreezerBlockEntity.class;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new FreezerBlockEntity(a, b);
    }

    @Override
    public BlockEntityType<? extends FreezerBlockEntity> getBlockEntityType() {
        return ModBlocks.FREEZER_ENTITY.get();
    }

    @Override
    public BlockState getRotatedBlockState(BlockState a, Direction b) {
        return a.setValue(FACING, a.getValue(FACING).getOpposite());
    }

    @Override
    public void onRemove(BlockState a, Level b, BlockPos c, BlockState d, boolean e) {
        if (!a.is(d.getBlock())) {
            BlockEntity f = b.getBlockEntity(c);
            if (f instanceof FreezerBlockEntity g) {
                for (int i = 0; i < 2; i++) {
                    ItemStack h = g.getInventory().getStackInSlot(i);
                    if (!h.isEmpty()) Block.popResource(b, c, h);
                }
            }
        }
        super.onRemove(a, b, c, d, e);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        BlockEntity g = b.getBlockEntity(c);
        if (!(g instanceof FreezerBlockEntity h)) return InteractionResult.PASS;
        ItemStack i = d.getItemInHand(e);
        if (i.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            FluidStack j = new FluidStack(ModFluids.COLD_AIR.get(), 1000);
            int k = h.getTank().fill(j, IFluidHandler.FluidAction.SIMULATE);
            if (k < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.getTank().fill(j, IFluidHandler.FluidAction.EXECUTE);
                ItemStack l = new ItemStack(Items.BUCKET);
                if (!d.getAbilities().instabuild) {
                    if (i.getCount() == 1) d.setItemInHand(e, l);
                    else {
                        i.shrink(1);
                        if (!d.getInventory().add(l)) d.drop(l, false);
                    }
                }
                b.playSound(null, c, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.is(Items.BUCKET)) {
            if (h.getTank().getFluidAmount() < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.getTank().drain(1000, IFluidHandler.FluidAction.EXECUTE);
                ItemStack m = new ItemStack(ModBlocks.COLD_AIR_BUCKET.get());
                if (!d.getAbilities().instabuild) {
                    if (i.getCount() == 1) d.setItemInHand(e, m);
                    else {
                        i.shrink(1);
                        if (!d.getInventory().add(m)) d.drop(m, false);
                    }
                }
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 1f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (!i.isEmpty()) {
            if (!b.isClientSide) {
                ItemStack n = ItemHandlerHelper.insertItem(h.getInventory(), i.copy(), false);
                if (n.getCount() != i.getCount() && !d.getAbilities().instabuild) d.setItemInHand(e, n);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        ItemStack o = h.getInventory().getStackInSlot(1);
        if (!o.isEmpty()) {
            if (!b.isClientSide) {
                ItemStack p = o.copy();
                h.getInventory().setStackInSlot(1, ItemStack.EMPTY);
                if (!d.getInventory().add(p)) d.drop(p, false);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        ItemStack q = h.getInventory().getStackInSlot(0);
        if (!q.isEmpty()) {
            if (!b.isClientSide) {
                ItemStack r = q.copy();
                h.getInventory().setStackInSlot(0, ItemStack.EMPTY);
                if (!d.getInventory().add(r)) d.drop(r, false);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }
}