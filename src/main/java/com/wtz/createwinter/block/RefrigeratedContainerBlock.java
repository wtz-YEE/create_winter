package com.wtz.createwinter.block;

import com.wtz.createwinter.item.Perishables;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.items.ItemHandlerHelper;

public class RefrigeratedContainerBlock extends BaseEntityBlock {
    public RefrigeratedContainerBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new RefrigeratedContainerBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return a.isClientSide ? null : createTickerHelper(c, ModBlocks.REFRIGERATED_CONTAINER_ENTITY.get(), RefrigeratedContainerBlockEntity::tick);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof RefrigeratedContainerBlockEntity g)) return InteractionResult.PASS;
        ItemStack h = d.getItemInHand(e);
        if (h.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            if (RefrigeratedContainerBlockEntity.CAPACITY - g.getCold() < 1000) return InteractionResult.PASS;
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
                Hands.fill(d, e, h, new ItemStack(ModBlocks.COLD_AIR_BUCKET.get()));
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 1f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (Perishables.is(h)) {
            if (!b.isClientSide) {
                ItemStack i = ItemHandlerHelper.insertItem(g.inventory, h.copy(), false);
                if (i.getCount() != h.getCount()) {
                    b.playSound(null, c, SoundEvents.SNOW_PLACE, SoundSource.BLOCKS, 0.8f, 1.2f);
                    if (d.getAbilities().instabuild) {
                        d.getInventory().setChanged();
                    } else if (i.isEmpty()) {
                        Hands.replace(d, e, h, ItemStack.EMPTY);
                    } else {
                        Hands.replace(d, e, h, i);
                    }
                }
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (h.isEmpty() && !d.isShiftKeyDown()) {
            if (!b.isClientSide) {
                for (int i = g.inventory.getSlots() - 1; i >= 0; i--) {
                    ItemStack j = g.inventory.getStackInSlot(i);
                    if (j.isEmpty()) continue;
                    ItemStack k = j.copy();
                    g.inventory.extractItem(i, k.getCount(), false);
                    if (!d.getInventory().add(k)) d.drop(k, false);
                    b.playSound(null, c, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.2f);
                    break;
                }
                d.getInventory().setChanged();
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState a, Level b, BlockPos c, BlockState d, boolean e) {
        if (!a.is(d.getBlock()) && b.getBlockEntity(c) instanceof RefrigeratedContainerBlockEntity g) {
            for (int i = 0; i < g.inventory.getSlots(); i++) {
                ItemStack h = g.inventory.getStackInSlot(i);
                if (!h.isEmpty()) Block.popResource(b, c, h);
            }
        }
        super.onRemove(a, b, c, d, e);
    }
}