package com.wtz.createwinter.block;

import com.wtz.createwinter.item.ColdAirGunItem;
import com.wtz.createwinter.item.ExoData;
import com.wtz.createwinter.item.PortableColdAirTankItem;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.util.Hands;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class StationColdAirPortBlock extends BaseEntityBlock {
    public StationColdAirPortBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new StationColdAirPortBlockEntity(a, b);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof StationColdAirPortBlockEntity h)) return InteractionResult.PASS;
        ItemStack i = d.getItemInHand(e);
        if (i.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            if (h.getColdAir() + 1000 > StationColdAirPortBlockEntity.CAPACITY) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.addColdAir(1000);
                Hands.give(d, e, i, new ItemStack(Items.BUCKET));
                b.playSound(null, c, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.is(Items.BUCKET)) {
            if (h.getColdAir() < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.drainColdAir(1000);
                Hands.fill(d, e, i, new ItemStack(ModBlocks.COLD_AIR_BUCKET.get()));
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 1f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.getItem() instanceof ColdAirGunItem) {
            int j = Math.min(h.getColdAir(), ColdAirGunItem.CAPACITY - ColdAirGunItem.getColdAir(i));
            if (j <= 0) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.drainColdAir(j);
                ColdAirGunItem.addColdAir(i, j);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 0.8f, 1.4f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.getItem() instanceof PortableColdAirTankItem) {
            int j = Math.min(h.getColdAir(), PortableColdAirTankItem.CAPACITY - PortableColdAirTankItem.getColdAir(i));
            if (j <= 0) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.drainColdAir(j);
                PortableColdAirTankItem.setColdAir(i, PortableColdAirTankItem.getColdAir(i) + j);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 0.8f, 1.4f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.isEmpty()) {
            ItemStack j = d.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
            if (!ExoData.isExo(j)) return InteractionResult.PASS;
            int k = Math.min(h.getColdAir(), ExoData.getCapacity(j) - ExoData.getColdAir(j));
            if (k <= 0) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.drainColdAir(k);
                ExoData.setColdAir(j, ExoData.getColdAir(j) + k);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 0.8f, 1.4f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }
}