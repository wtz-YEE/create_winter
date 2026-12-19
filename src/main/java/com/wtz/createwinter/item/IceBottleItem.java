package com.wtz.createwinter.item;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class IceBottleItem extends Item {
    public IceBottleItem(Properties a) {
        super(a);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        BlockHitResult e = getPlayerPOVHitResult(a, b, ClipContext.Fluid.SOURCE_ONLY);
        if (e.getType() == HitResult.Type.BLOCK) {
            BlockPos f = e.getBlockPos();
            BlockState g = a.getBlockState(f);
            if (g.getFluidState().is(Fluids.WATER) && g.getFluidState().isSource()) {
                if (a.isClientSide) return InteractionResultHolder.success(d);
                a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1f, 1f);
                return InteractionResultHolder.sidedSuccess(turn(d, b, PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER)), false);
            }
            if (g.is(Blocks.WATER_CAULDRON)) {
                if (a.isClientSide) return InteractionResultHolder.success(d);
                int h = g.getValue(LayeredCauldronBlock.LEVEL);
                a.setBlockAndUpdate(f, h > 1 ? g.setValue(LayeredCauldronBlock.LEVEL, h - 1) : Blocks.CAULDRON.defaultBlockState());
                a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1f, 1f);
                return InteractionResultHolder.sidedSuccess(turn(d, b, PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER)), false);
            }
        }
        b.startUsingItem(c);
        return InteractionResultHolder.consume(d);
    }

    private ItemStack turn(ItemStack a, Player b, ItemStack c) {
        if (!b.getAbilities().instabuild) a.shrink(1);
        if (a.isEmpty()) return c;
        if (!b.getInventory().add(c)) b.drop(c, false);
        return a;
    }

    @Override
    public int getUseDuration(ItemStack a) {
        return 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack a) {
        return UseAnim.DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack a, Level b, LivingEntity c) {
        if (c instanceof Player d) {
            if (!b.isClientSide) b.playSound(null, d.getX(), d.getY(), d.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1f, 1f);
            d.setRemainingFireTicks(0);
            VodkaBottleItem.cure(d);
            if (!d.getAbilities().instabuild) a.shrink(1);
        }
        return a.isEmpty() ? ItemStack.EMPTY : a;
    }
}