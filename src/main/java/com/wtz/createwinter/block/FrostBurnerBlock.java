package com.wtz.createwinter.block;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import javax.annotation.Nullable;

public class FrostBurnerBlock extends BlazeBurnerBlock {
    public FrostBurnerBlock(Properties p) {
        super(p);
    }

    @Override
    public Class<BlazeBurnerBlockEntity> getBlockEntityClass() {
        return BlazeBurnerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BlazeBurnerBlockEntity> getBlockEntityType() {
        return ModBlocks.FROST_BURNER_ENTITY.get();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
        return new FrostBurnerBlockEntity(p, s);
    }

    public static int fuelValue(ItemStack a) {
        if (a.is(Items.SNOWBALL)) return 400;
        if (a.is(Items.SNOW)) return 800;
        if (a.is(Items.SNOW_BLOCK)) return 3200;
        return 0;
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        ItemStack g = d.getItemInHand(e);
        if (fuelValue(g) > 0) {
            BlockEntity h = b.getBlockEntity(c);
            if (!(h instanceof FrostBurnerBlockEntity i)) return InteractionResult.PASS;
            if (!i.tryUpdateFuel(g, true, b.isClientSide)) return InteractionResult.PASS;
            if (!b.isClientSide && !d.getAbilities().instabuild) g.shrink(1);
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (AllItems.GOGGLES.isIn(g) && a.getValue(HEAT_LEVEL) != HeatLevel.NONE) {
            return onBlockEntityUse(b, c, j -> {
                if (j.goggles) return InteractionResult.PASS;
                j.goggles = true;
                j.notifyUpdate();
                return InteractionResult.SUCCESS;
            });
        }
        if (g.isEmpty() && a.getValue(HEAT_LEVEL) != HeatLevel.NONE) {
            return onBlockEntityUse(b, c, j -> {
                if (!j.goggles) return InteractionResult.PASS;
                j.goggles = false;
                j.notifyUpdate();
                return InteractionResult.SUCCESS;
            });
        }
        return InteractionResult.PASS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext a) {
        return defaultBlockState().setValue(FACING, a.getHorizontalDirection().getOpposite());
    }

    @Override
    public ItemStack getCloneItemStack(BlockState a, HitResult b, BlockGetter c, BlockPos d, Player e) {
        return new ItemStack(ModBlocks.FROST_BURNER_ITEM.get());
    }

    @Override
    public ItemRequirement getRequiredItems(BlockState a, @Nullable BlockEntity b) {
        return new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, new ItemStack(ModBlocks.FROST_BURNER_ITEM.get()));
    }

    @Override
    public void animateTick(BlockState a, Level b, BlockPos c, RandomSource d) {
    }
}