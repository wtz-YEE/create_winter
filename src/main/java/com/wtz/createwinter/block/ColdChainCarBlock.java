package com.wtz.createwinter.block;

import com.wtz.createwinter.item.PortableColdAirTankItem;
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

public class ColdChainCarBlock extends BaseEntityBlock {
    public ColdChainCarBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new ColdChainCarBlockEntity(a, b);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof ColdChainCarBlockEntity g)) return InteractionResult.PASS;
        ItemStack h = d.getItemInHand(e);
        if (h.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            if (ColdChainCarBlockEntity.CAPACITY - g.getColdAir() < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                g.addColdAir(1000);
                Hands.give(d, e, h, new ItemStack(Items.BUCKET));
                b.playSound(null, c, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (h.is(Items.BUCKET)) {
            if (g.getColdAir() < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                g.drainColdAir(1000);
                Hands.give(d, e, h, new ItemStack(ModBlocks.COLD_AIR_BUCKET.get()));
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 1f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (h.getItem() instanceof PortableColdAirTankItem) {
            int i = Math.min(ColdChainCarBlockEntity.CAPACITY - g.getColdAir(), PortableColdAirTankItem.getColdAir(h));
            if (i <= 0) return InteractionResult.PASS;
            if (!b.isClientSide) {
                g.addColdAir(i);
                PortableColdAirTankItem.setColdAir(h, PortableColdAirTankItem.getColdAir(h) - i);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8f, 1.3f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }
}