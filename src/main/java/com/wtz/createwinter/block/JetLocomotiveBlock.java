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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class JetLocomotiveBlock extends BaseEntityBlock {
    public JetLocomotiveBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new JetLocomotiveBlockEntity(a, b);
    }

    public static int tierOf(ItemStack a) {
        if (a.is(ModBlocks.FROST_NOZZLE.get())) return 1;
        if (a.is(ModBlocks.TEMPERED_NOZZLE.get())) return 2;
        if (a.is(ModBlocks.CRYO_NOZZLE.get())) return 3;
        return 0;
    }

    public static Item nozzleItem(int a) {
        return a == 1 ? ModBlocks.FROST_NOZZLE.get() : (a == 2 ? ModBlocks.TEMPERED_NOZZLE.get() : (a == 3 ? ModBlocks.CRYO_NOZZLE.get() : Items.AIR));
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof JetLocomotiveBlockEntity g)) return InteractionResult.PASS;
        ItemStack h = d.getItemInHand(e);
        if (h.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            if (g.getCapacity() - g.getColdAir() < 1000) return InteractionResult.PASS;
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
                Hands.fill(d, e, h, new ItemStack(ModBlocks.COLD_AIR_BUCKET.get()));
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 1f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (h.getItem() instanceof PortableColdAirTankItem) {
            int i = Math.min(g.getCapacity() - g.getColdAir(), PortableColdAirTankItem.getColdAir(h));
            if (i <= 0) return InteractionResult.PASS;
            if (!b.isClientSide) {
                g.addColdAir(i);
                PortableColdAirTankItem.setColdAir(h, PortableColdAirTankItem.getColdAir(h) - i);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8f, 1.3f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        int i = tierOf(h);
        if (i > 0) {
            if (!b.isClientSide) {
                if (g.getNozzle() > 0) d.getInventory().placeItemBackInInventory(new ItemStack(nozzleItem(g.getNozzle())));
                g.setNozzle(i);
                if (!d.getAbilities().instabuild) h.shrink(1);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.6f, 1.4f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (h.is(ModBlocks.LOCOMOTIVE_TANK.get())) {
            if (g.getTanks() >= JetLocomotiveBlockEntity.MAX_TANKS) return InteractionResult.PASS;
            if (!b.isClientSide) {
                g.setTanks(g.getTanks() + 1);
                if (!d.getAbilities().instabuild) h.shrink(1);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.6f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState a, Level b, BlockPos c, BlockState d, boolean e) {
        if (!a.is(d.getBlock()) && b.getBlockEntity(c) instanceof JetLocomotiveBlockEntity g) {
            if (g.getNozzle() > 0) Block.popResource(b, c, new ItemStack(nozzleItem(g.getNozzle())));
            for (int i = 0; i < g.getTanks(); i++) Block.popResource(b, c, new ItemStack(ModBlocks.LOCOMOTIVE_TANK.get()));
        }
        super.onRemove(a, b, c, d, e);
    }
}