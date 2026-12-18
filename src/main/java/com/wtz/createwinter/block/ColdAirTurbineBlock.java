package com.wtz.createwinter.block;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import com.wtz.createwinter.item.ColdAirGunItem;
import com.wtz.createwinter.item.FrostTurbineBladeItem;
import com.wtz.createwinter.item.PortableColdAirTankItem;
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

public class ColdAirTurbineBlock extends DirectionalKineticBlock implements IBE<ColdAirTurbineBlockEntity> {
    public ColdAirTurbineBlock(Properties a) {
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
    public Class<ColdAirTurbineBlockEntity> getBlockEntityClass() {
        return ColdAirTurbineBlockEntity.class;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new ColdAirTurbineBlockEntity(a, b);
    }

    @Override
    public BlockEntityType<? extends ColdAirTurbineBlockEntity> getBlockEntityType() {
        return ModBlocks.COLD_AIR_TURBINE_ENTITY.get();
    }

    @Override
    public BlockState getRotatedBlockState(BlockState a, Direction b) {
        return a.setValue(FACING, a.getValue(FACING).getOpposite());
    }

    @Override
    public void onRemove(BlockState a, Level b, BlockPos c, BlockState d, boolean e) {
        if (!a.is(d.getBlock())) {
            BlockEntity f = b.getBlockEntity(c);
            if (f instanceof ColdAirTurbineBlockEntity g) {
                ItemStack h = g.getBlade();
                if (!h.isEmpty()) Block.popResource(b, c, h);
            }
        }
        super.onRemove(a, b, c, d, e);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        BlockEntity g = b.getBlockEntity(c);
        if (!(g instanceof ColdAirTurbineBlockEntity h)) return InteractionResult.PASS;
        ItemStack i = d.getItemInHand(e);
        if (i.getItem() instanceof FrostTurbineBladeItem) {
            if (!b.isClientSide) {
                ItemStack j = h.getBlade();
                ItemStack k = i.copy();
                k.setCount(1);
                h.setBlade(k);
                if (!d.getAbilities().instabuild) i.shrink(1);
                if (!j.isEmpty()) {
                    if (!d.getInventory().add(j)) d.drop(j, false);
                }
                b.playSound(null, c, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8f, 1.2f);
                d.getInventory().setChanged();
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.isEmpty() && d.isShiftKeyDown()) {
            ItemStack j = h.getBlade();
            if (!j.isEmpty()) {
                if (!b.isClientSide) {
                    h.setBlade(ItemStack.EMPTY);
                    if (!d.getInventory().add(j)) d.drop(j, false);
                    b.playSound(null, c, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8f, 0.8f);
                    d.getInventory().setChanged();
                }
                return InteractionResult.sidedSuccess(b.isClientSide);
            }
        }
        if (i.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            FluidStack j = new FluidStack(ModFluids.COLD_AIR.get(), 1000);
            if (h.getTank().fill(j, IFluidHandler.FluidAction.SIMULATE) < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.getTank().fill(j, IFluidHandler.FluidAction.EXECUTE);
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
        if (i.is(Items.BUCKET)) {
            if (h.getTank().getFluidAmount() < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.getTank().drain(1000, IFluidHandler.FluidAction.EXECUTE);
                ItemStack k = new ItemStack(ModBlocks.COLD_AIR_BUCKET.get());
                if (!d.getAbilities().instabuild) {
                    if (i.getCount() == 1) d.setItemInHand(e, k);
                    else {
                        i.shrink(1);
                        if (!d.getInventory().add(k)) d.drop(k, false);
                    }
                }
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 1f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.getItem() instanceof ColdAirGunItem) {
            int j = Math.min(h.getTank().getFluidAmount(), ColdAirGunItem.CAPACITY - ColdAirGunItem.getColdAir(i));
            if (j <= 0) return InteractionResult.PASS;
            if (!b.isClientSide) {
                int k = h.getTank().drain(j, IFluidHandler.FluidAction.EXECUTE).getAmount();
                ColdAirGunItem.addColdAir(i, k);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 0.8f, 1.4f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.getItem() instanceof PortableColdAirTankItem) {
            int j = Math.min(h.getTank().getFluidAmount(), PortableColdAirTankItem.CAPACITY - PortableColdAirTankItem.getColdAir(i));
            if (j <= 0) return InteractionResult.PASS;
            if (!b.isClientSide) {
                int k = h.getTank().drain(j, IFluidHandler.FluidAction.EXECUTE).getAmount();
                PortableColdAirTankItem.setColdAir(i, PortableColdAirTankItem.getColdAir(i) + k);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 0.8f, 1.4f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }
}