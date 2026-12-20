package com.wtz.createwinter.block;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import com.wtz.createwinter.menu.MachineKind;
import com.wtz.createwinter.menu.MachineMenu;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class ColdCrisperBlock extends DirectionalKineticBlock implements IBE<ColdCrisperBlockEntity> {
    public ColdCrisperBlock(Properties a) {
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
    public Class<ColdCrisperBlockEntity> getBlockEntityClass() {
        return ColdCrisperBlockEntity.class;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new ColdCrisperBlockEntity(a, b);
    }

    @Override
    public BlockEntityType<? extends ColdCrisperBlockEntity> getBlockEntityType() {
        return ModBlocks.COLD_CRISPER_ENTITY.get();
    }

    @Override
    public BlockState getRotatedBlockState(BlockState a, Direction b) {
        return a.setValue(FACING, a.getValue(FACING).getOpposite());
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        BlockEntity g = b.getBlockEntity(c);
        if (!(g instanceof ColdCrisperBlockEntity h)) return InteractionResult.PASS;
        ItemStack i = d.getItemInHand(e);
        if (i.isEmpty()) {
            if (!b.isClientSide && d instanceof ServerPlayer sp) MachineMenu.open(sp, MachineKind.COLD_CRISPER, c);
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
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
                com.wtz.createwinter.util.Hands.fill(d, e, i, new ItemStack(ModBlocks.COLD_AIR_BUCKET.get()));
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 1f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
