package com.wtz.createwinter.item;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class MixedCocktailItem extends Item {
    public MixedCocktailItem(Properties a) {
        super(a);
    }

    public static int color(ItemStack a) {
        return a.hasTag() && a.getTag().contains("MixColor") ? a.getTag().getInt("MixColor") : 0xFFD27A;
    }

    public static int attr(ItemStack a, String b) {
        return a.hasTag() ? a.getTag().getInt("Mix" + b) : 0;
    }

    public static int grade(ItemStack a) {
        return a.hasTag() ? a.getTag().getInt("MixGrade") : 0;
    }

    public static ItemStack create(int a, int b, int c, int d, int e, int f, int g, int h, int i, int j, int k, int l) {
        ItemStack m = new ItemStack(ModBlocks.MIXED_COCKTAIL.get());
        CompoundTag n = m.getOrCreateTag();
        n.putInt("MixColor", a);
        n.putInt("MixSweet", b);
        n.putInt("MixSour", c);
        n.putInt("MixCold", d);
        n.putInt("MixHeat", e);
        n.putInt("MixFizz", f);
        n.putInt("MixFlower", g);
        n.putInt("MixFruit", h);
        n.putInt("MixBitter", i);
        n.putInt("MixSmoke", j);
        n.putInt("MixAlcohol", k);
        n.putInt("MixGrade", Math.max(0, Math.min(3, l)));
        return m;
    }

    private static void fx(Player a, MobEffect b, int c, int d) {
        a.addEffect(new MobEffectInstance(b, Math.max(40, c), d));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        if (!a.isClientSide) {
            int e = grade(d);
            int f = 1000 + e * 350;
            int g = attr(d, "Sweet");
            int h = attr(d, "Sour");
            int i = attr(d, "Cold");
            int j = attr(d, "Heat");
            int k = attr(d, "Fizz");
            int l = attr(d, "Flower");
            int m = attr(d, "Fruit");
            int n = attr(d, "Bitter");
            int o = attr(d, "Smoke");
            int p = attr(d, "Alcohol");
            if (g >= 2) fx(b, MobEffects.REGENERATION, f + g * 120, g >= 4 ? 1 : 0);
            if (g >= 3) fx(b, MobEffects.ABSORPTION, f, Math.min(2, g / 2));
            if (g >= 5) fx(b, MobEffects.SATURATION, 120, 0);
            if (h >= 2) fx(b, MobEffects.MOVEMENT_SPEED, f + h * 80, h >= 4 ? 1 : 0);
            if (h >= 4) fx(b, MobEffects.DIG_SPEED, f, 0);
            if (i >= 2) fx(b, MobEffects.DAMAGE_RESISTANCE, f + i * 100, i >= 4 ? 1 : 0);
            if (i >= 3) fx(b, MobEffects.WATER_BREATHING, f / 2, 0);
            if (i >= 4) fx(b, MobEffects.MOVEMENT_SPEED, 400, 0);
            if (j >= 2) fx(b, MobEffects.FIRE_RESISTANCE, f + j * 120, 0);
            if (j >= 3) fx(b, MobEffects.DAMAGE_BOOST, f, j >= 4 ? 1 : 0);
            if (j >= 4) fx(b, MobEffects.DAMAGE_RESISTANCE, f, 0);
            if (k >= 1) fx(b, MobEffects.JUMP, f / 2, Math.min(1, k / 3));
            if (k >= 3) fx(b, MobEffects.SLOW_FALLING, f, 0);
            if (l >= 2) fx(b, MobEffects.LUCK, f, 0);
            if (l >= 3) fx(b, ModEffects.FRAGRANCE.get(), f + l * 100, 0);
            if (m >= 2) fx(b, MobEffects.NIGHT_VISION, f, 0);
            if (m >= 4) fx(b, MobEffects.HEAL, 1, 0);
            if (n >= 2) fx(b, MobEffects.DIG_SPEED, f + n * 80, 0);
            if (n >= 3) fx(b, MobEffects.NIGHT_VISION, f / 2, 0);
            if (o >= 1) fx(b, MobEffects.DAMAGE_RESISTANCE, f / 2, 0);
            if (o >= 2) fx(b, MobEffects.ABSORPTION, f, 1);
            if (o >= 3) fx(b, MobEffects.FIRE_RESISTANCE, f / 2, 0);
            if (e >= 1 || p >= 1) fx(b, MobEffects.DAMAGE_BOOST, f / 2, 0);
            if (e >= 2 || p >= 2) fx(b, MobEffects.DAMAGE_RESISTANCE, f / 2, 0);
            if (e >= 3) fx(b, MobEffects.REGENERATION, 300, 1);
            if (p >= 2 || j >= 2) fx(b, ModEffects.WARMTH.get(), f, Math.min(1, j / 3));
            if (p >= 1 || i >= 1) fx(b, ModEffects.COLD_RESIST.get(), f, Math.min(1, i / 3));
            b.addEffect(new MobEffectInstance(ModEffects.DRUNK.get(), Math.max(80, 140 - e * 15), e >= 2 ? 1 : 0));
            VodkaBottleItem.addDrunkLoad(b, 1 + e / 2);
            a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.9f, 1.3f);
            if (!b.getAbilities().instabuild) {
                if (d.getCount() == 1) b.setItemInHand(c, new ItemStack(Items.GLASS_BOTTLE));
                else {
                    d.shrink(1);
                    if (!b.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) b.drop(new ItemStack(Items.GLASS_BOTTLE), false);
                }
            }
            b.getInventory().setChanged();
            b.getCooldowns().addCooldown(this, 24);
        }
        return InteractionResultHolder.sidedSuccess(b.getItemInHand(c), a.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("item.create_winter.mixed_cocktail.desc").withStyle(ChatFormatting.GOLD));
        int e = grade(a);
        c.add(Component.translatable("tooltip.create_winter.mix.grade", e).withStyle(ChatFormatting.YELLOW));
        String[] f = {"Sweet", "Sour", "Cold", "Heat", "Fizz", "Flower", "Fruit", "Bitter", "Smoke", "Alcohol"};
        String[] g = {"sweet", "sour", "cold", "heat", "fizz", "flower", "fruit", "bitter", "smoke", "alcohol"};
        for (int i = 0; i < f.length; i++) {
            int j = attr(a, f[i]);
            if (j > 0) c.add(Component.translatable("tooltip.create_winter.mix." + g[i] + ".v", j).withStyle(i == 2 ? ChatFormatting.AQUA : i == 3 ? ChatFormatting.RED : ChatFormatting.GRAY));
        }
        c.add(Component.translatable("tooltip.create_winter.alcohol.bottle").withStyle(ChatFormatting.GRAY));
    }
}
