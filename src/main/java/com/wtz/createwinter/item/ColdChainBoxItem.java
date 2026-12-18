package com.wtz.createwinter.item;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class ColdChainBoxItem extends Item {
    public static final int CAPACITY = 1000;
    public static final int CHILL_COST = 100;
    public static final int PRESERVE_COST = 200;

    public ColdChainBoxItem(Properties a) {
        super(a);
    }

    public static int getColdAir(ItemStack a) {
        return a.getOrCreateTag().getInt("ColdAir");
    }

    public static void setColdAir(ItemStack a, int b) {
        a.getOrCreateTag().putInt("ColdAir", Mth.clamp(b, 0, CAPACITY));
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("tooltip.create_winter.cold_air", getColdAir(a), CAPACITY).withStyle(ChatFormatting.AQUA));
        c.add(Component.translatable("item.create_winter.cold_chain_box.desc").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        ItemStack e = b.getOffhandItem();
        if (a.isClientSide) return InteractionResultHolder.success(d);
        if (e.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            if (getColdAir(d) >= CAPACITY) return InteractionResultHolder.fail(d);
            setColdAir(d, CAPACITY);
            ItemStack f = new ItemStack(Items.BUCKET);
            if (!b.getAbilities().instabuild) {
                if (e.getCount() == 1) b.setItemInHand(InteractionHand.OFF_HAND, f);
                else {
                    e.shrink(1);
                    if (!b.getInventory().add(f)) b.drop(f, false);
                }
            }
            a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.8f, 1.4f);
            return InteractionResultHolder.success(d);
        }
        if (e.getItem() instanceof VodkaBottleItem f) {
            if (getColdAir(d) < CHILL_COST) return InteractionResultHolder.fail(d);
            if (f.getGrade() == VodkaBottleItem.PREMIUM) return InteractionResultHolder.fail(d);
            int g = VodkaBottleItem.getAged(e) >= 3 ? VodkaBottleItem.PREMIUM : VodkaBottleItem.CHILLED;
            ItemStack h = new ItemStack(g == VodkaBottleItem.PREMIUM ? ModBlocks.PREMIUM_VODKA.get() : ModBlocks.CHILLED_VODKA.get(), e.getCount());
            h.getOrCreateTag().putInt("Aged", VodkaBottleItem.getAged(e));
            h.getOrCreateTag().putString("Flavor", VodkaBottleItem.getFlavor(e));
            b.setItemInHand(InteractionHand.OFF_HAND, h);
            setColdAir(d, getColdAir(d) - CHILL_COST);
            a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7f, 1.6f);
            return InteractionResultHolder.success(d);
        }
        if (e.is(ModBlocks.BOUQUET_ITEM.get())) {
            if (getColdAir(d) < PRESERVE_COST) return InteractionResultHolder.fail(d);
            if (e.hasTag() && e.getTag().getBoolean("Preserved")) return InteractionResultHolder.fail(d);
            CompoundTag g = e.getOrCreateTag();
            g.putBoolean("Preserved", true);
            setColdAir(d, getColdAir(d) - PRESERVE_COST);
            a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.SNOW_BREAK, SoundSource.PLAYERS, 0.7f, 1.5f);
            return InteractionResultHolder.success(d);
        }
        return InteractionResultHolder.pass(d);
    }
}