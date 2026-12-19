package com.wtz.createwinter.block;

import com.wtz.createwinter.item.VodkaBottleItem;
import com.wtz.createwinter.item.WinterDrinkItem;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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
import net.minecraftforge.items.ItemHandlerHelper;

public class CocktailStationBlock extends BaseEntityBlock {
    public CocktailStationBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new CocktailStationBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return null;
    }

    @Override
    public void onRemove(BlockState a, Level b, BlockPos c, BlockState d, boolean e) {
        if (!a.is(d.getBlock()) && b.getBlockEntity(c) instanceof CocktailStationBlockEntity g) {
            for (int i = 0; i < g.getInventory().getSlots(); i++) {
                ItemStack h = g.getInventory().getStackInSlot(i);
                if (!h.isEmpty()) Block.popResource(b, c, h);
            }
        }
        super.onRemove(a, b, c, d, e);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof CocktailStationBlockEntity g)) return InteractionResult.PASS;
        ItemStack h = d.getItemInHand(e);
        if (!h.isEmpty()) {
            if (!b.isClientSide) {
                ItemStack i = ItemHandlerHelper.insertItem(g.getInventory(), h.copy(), false);
                if (i.getCount() != h.getCount()) {
                    if (!d.getAbilities().instabuild) d.setItemInHand(e, i);
                    b.playSound(null, c, net.minecraft.sounds.SoundEvents.BREWING_STAND_BREW, net.minecraft.sounds.SoundSource.BLOCKS, 0.7f, 1.3f);
                }
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (!b.isClientSide) {
            ItemStack i = g.tryCraft();
            if (i.isEmpty()) {
                if (d.isShiftKeyDown()) {
                    for (int j = g.getInventory().getSlots() - 1; j >= 0; j--) {
                        ItemStack k = g.getInventory().extractItem(j, 64, false);
                        if (!k.isEmpty()) { if (!d.getInventory().add(k)) d.drop(k, false); break; }
                    }
                } else {
                    return InteractionResult.PASS;
                }
            } else {
                if (!d.getInventory().add(i)) d.drop(i, false);
                b.playSound(null, c, net.minecraft.sounds.SoundEvents.BREWING_STAND_BREW, net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 1.5f);
            }
        }
        return InteractionResult.sidedSuccess(b.isClientSide);
    }
}