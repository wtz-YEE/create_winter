package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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

import java.util.List;

public class FermentingBarrelBlock extends BaseEntityBlock {
    public FermentingBarrelBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new FermentingBarrelBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return a.isClientSide ? null : createTickerHelper(c, ModBlocks.FERMENTING_BARREL_ENTITY.get(), FermentingBarrelBlockEntity::tick);
    }

    @Override
    public void onRemove(BlockState a, Level b, BlockPos c, BlockState d, boolean e) {
        if (!a.is(d.getBlock()) && b.getBlockEntity(c) instanceof FermentingBarrelBlockEntity g) {
            for (int i = 0; i < g.getInventory().getSlots(); i++) {
                ItemStack h = g.getInventory().getStackInSlot(i);
                if (!h.isEmpty()) Block.popResource(b, c, h);
            }
        }
        super.onRemove(a, b, c, d, e);
    }

    public static boolean isPetal(ItemStack a) {
        for (var b : ModBlocks.PETALS) if (a.is(b.get())) return true;
        return false;
    }

    public static boolean isFermentable(ItemStack a) {
        return isPetal(a) || a.is(ModBlocks.NECTAR.get()) || a.is(Items.SUGAR) || a.is(Items.POTATO) || a.is(Items.APPLE) || a.is(Items.SWEET_BERRIES);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof FermentingBarrelBlockEntity g)) return InteractionResult.PASS;
        ItemStack h = d.getItemInHand(e);
        if (!h.isEmpty()) {
            if (isFermentable(h)) {
                if (!b.isClientSide) {
                    ItemStack i = ItemHandlerHelper.insertItem(g.getInventory(), h.copy(), false);
                    if (i.getCount() != h.getCount()) {
                        if (!d.getAbilities().instabuild) d.setItemInHand(e, i);
                        b.playSound(null, c, SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, 0.7f, 1.1f);
                    }
                }
                return InteractionResult.sidedSuccess(b.isClientSide);
            }
            return InteractionResult.PASS;
        }
        if (!b.isClientSide) {
            ItemStack i = g.getInventory().getStackInSlot(1);
            if (!i.isEmpty()) {
                ItemStack j = g.getInventory().extractItem(1, i.getCount(), false);
                if (!d.getInventory().add(j)) d.drop(j, false);
            } else {
                ItemStack j = g.getInventory().getStackInSlot(0);
                if (!j.isEmpty()) {
                    ItemStack k = g.getInventory().extractItem(0, j.getCount(), false);
                    if (!d.getInventory().add(k)) d.drop(k, false);
                }
            }
            b.playSound(null, c, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 0.7f, 1.0f);
        }
        return InteractionResult.sidedSuccess(b.isClientSide);
    }
}