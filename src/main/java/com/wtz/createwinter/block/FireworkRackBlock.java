package com.wtz.createwinter.block;

import com.wtz.createwinter.item.FireworkTubeItem;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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

public class FireworkRackBlock extends BaseEntityBlock {
    public FireworkRackBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new FireworkRackBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return a.isClientSide ? null : createTickerHelper(c, ModBlocks.FIREWORK_RACK_ENTITY.get(), FireworkRackBlockEntity::tick);
    }

    @Override
    public void onRemove(BlockState a, Level b, BlockPos c, BlockState d, boolean e) {
        if (!a.is(d.getBlock()) && b.getBlockEntity(c) instanceof FireworkRackBlockEntity g) {
            for (int i = 0; i < g.getInventory().getSlots(); i++) {
                ItemStack h = g.getInventory().getStackInSlot(i);
                if (!h.isEmpty()) Block.popResource(b, c, h);
            }
        }
        super.onRemove(a, b, c, d, e);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof FireworkRackBlockEntity g)) return InteractionResult.PASS;
        ItemStack h = d.getItemInHand(e);
        if (h.getItem() instanceof FireworkTubeItem) {
            if (!b.isClientSide) {
                ItemStack i = ItemHandlerHelper.insertItem(g.getInventory(), h.copy(), false);
                if (i.getCount() != h.getCount()) {
                    if (!d.getAbilities().instabuild) d.setItemInHand(e, i);
                    b.playSound(null, c, net.minecraft.sounds.SoundEvents.ITEM_FRAME_ADD_ITEM, net.minecraft.sounds.SoundSource.BLOCKS, 0.6f, 1.2f);
                }
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (h.isEmpty() && !d.isShiftKeyDown()) {
            if (!b.isClientSide) {
                for (int i = g.getInventory().getSlots() - 1; i >= 0; i--) {
                    ItemStack j = g.getInventory().extractItem(i, 64, false);
                    if (!j.isEmpty()) { if (!d.getInventory().add(j)) d.drop(j, false); break; }
                }
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }
}