package com.wtz.createwinter.block;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.util.Hands;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class DiningCounterBlock extends BaseEntityBlock {
    public DiningCounterBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new DiningCounterBlockEntity(a, b);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof DiningCounterBlockEntity g)) return InteractionResult.PASS;
        ItemStack h = d.getItemInHand(e);
        if (h.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            if (DiningCounterBlockEntity.CAPACITY - g.getCold() < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                g.addCold(1000);
                Hands.give(d, e, h, new ItemStack(Items.BUCKET));
                b.playSound(null, c, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (h.is(Items.BUCKET)) {
            if (g.getCold() < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                g.drainCold(1000);
                Hands.give(d, e, h, new ItemStack(ModBlocks.COLD_AIR_BUCKET.get()));
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 1f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (h.isEmpty()) {
            if (g.getCold() < DiningCounterBlockEntity.COST) return InteractionResult.PASS;
            if (!b.isClientSide) {
                g.drainCold(DiningCounterBlockEntity.COST);
                ItemStack i = new ItemStack(ModBlocks.CHILLED_VODKA.get());
                if (!d.getInventory().add(i)) d.drop(i, false);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 1.3f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }
}