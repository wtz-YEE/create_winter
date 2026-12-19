package com.wtz.createwinter.item;

import com.wtz.createwinter.block.BrazierBlock;
import com.wtz.createwinter.block.IncenseBlock;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class FirelighterItem extends Item {
    public FirelighterItem(Properties a) {
        super(a);
    }

    @Override
    public InteractionResult useOn(UseOnContext a) {
        Level b = a.getLevel();
        BlockPos c = a.getClickedPos();
        BlockState d = b.getBlockState(c);
        Player e = a.getPlayer();
        if (e == null) return InteractionResult.PASS;
        if (e.isShiftKeyDown()) {
            if (d.getBlock() instanceof BrazierBlock && d.getValue(BrazierBlock.LIT)) {
                if (!b.isClientSide) {
                    b.setBlockAndUpdate(c, d.setValue(BrazierBlock.LIT, false));
                    b.playSound(null, c, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 0.9f);
                }
                return InteractionResult.sidedSuccess(b.isClientSide);
            }
            if (d.getBlock() instanceof CampfireBlock && d.getValue(CampfireBlock.LIT)) {
                if (!b.isClientSide) {
                    b.setBlockAndUpdate(c, d.setValue(CampfireBlock.LIT, false));
                    b.playSound(null, c, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 0.9f);
                }
                return InteractionResult.sidedSuccess(b.isClientSide);
            }
            if (d.getBlock() instanceof IncenseBlock && d.getValue(IncenseBlock.LIT)) {
                if (!b.isClientSide) {
                    b.setBlockAndUpdate(c, d.setValue(IncenseBlock.LIT, false));
                    b.playSound(null, c, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 0.9f);
                }
                return InteractionResult.sidedSuccess(b.isClientSide);
            }
        }
        if (d.getBlock() instanceof BrazierBlock && !d.getValue(BrazierBlock.LIT)) {
            if (!b.isClientSide) {
                b.setBlockAndUpdate(c, d.setValue(BrazierBlock.LIT, true));
                b.playSound(null, c, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.8f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (d.getBlock() instanceof IncenseBlock && !d.getValue(IncenseBlock.LIT)) {
            if (!b.isClientSide) {
                b.setBlockAndUpdate(c, d.setValue(IncenseBlock.LIT, true));
                b.playSound(null, c, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.8f, 1.2f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (d.getBlock() instanceof CampfireBlock && !d.getValue(CampfireBlock.LIT)) {
            if (!b.isClientSide) {
                b.setBlockAndUpdate(c, d.setValue(CampfireBlock.LIT, true));
                b.playSound(null, c, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.8f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (b.isEmptyBlock(c.above())) {
            if (!b.isClientSide) {
                b.setBlockAndUpdate(c.above(), Blocks.FIRE.defaultBlockState());
                b.playSound(null, c.above(), SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.7f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        if (!a.isClientSide) b.displayClientMessage(Component.translatable("message.create_winter.firelighter.use").withStyle(ChatFormatting.GOLD), true);
        return InteractionResultHolder.sidedSuccess(d, a.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("item.create_winter.firelighter.desc").withStyle(ChatFormatting.GOLD));
    }
}