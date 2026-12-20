package com.wtz.createwinter.item;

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

public class SpecialAlcoholItem extends Item {
    private final String id;

    public SpecialAlcoholItem(String a, Properties b) {
        super(b);
        id = a;
    }

    public String getDrinkId() {
        return id;
    }

    public static int getAged(ItemStack a) {
        return a.getOrCreateTag().getInt("Aged");
    }

    public static void setAged(ItemStack a, int b) {
        a.getOrCreateTag().putInt("Aged", Math.max(0, Math.min(3, b)));
    }

    private static void fx(Player a, MobEffect b, int c, int d, int extra) {
        a.addEffect(new MobEffectInstance(b, Math.max(60, c + extra), d));
    }

    public static void apply(String a, Player b, int aged) {
        int e = aged * 240;
        switch (a) {
            case "wheat_beer" -> {
                fx(b, ModEffects.WARMTH.get(), 1200, 0, e);
                fx(b, ModEffects.COLD_RESIST.get(), 1200, 0, e);
                fx(b, MobEffects.SATURATION, 80, 0, e);
            }
            case "honey_mead" -> {
                fx(b, MobEffects.REGENERATION, 160, 1, e);
                fx(b, ModEffects.WARMTH.get(), 1800, 0, e);
                fx(b, ModEffects.COLD_RESIST.get(), 1400, 0, e);
                fx(b, ModEffects.FRAGRANCE.get(), 1200, 0, e);
            }
            case "berry_wine" -> {
                fx(b, MobEffects.NIGHT_VISION, 1800, 0, e);
                fx(b, ModEffects.COLD_RESIST.get(), 1400, 0, e);
                fx(b, ModEffects.WARMTH.get(), 1000, 0, e);
            }
            case "apple_cider" -> {
                fx(b, ModEffects.WARMTH.get(), 2000, 1, e);
                fx(b, ModEffects.COLD_RESIST.get(), 1800, 0, e);
                fx(b, MobEffects.DAMAGE_BOOST, 800, 0, e);
            }
            case "mint_liqueur" -> {
                fx(b, MobEffects.MOVEMENT_SPEED, 1600, 1, e);
                fx(b, MobEffects.JUMP, 1000, 1, e);
                fx(b, ModEffects.COLD_RESIST.get(), 2000, 0, e);
            }
            case "coffee_liqueur" -> {
                fx(b, MobEffects.DIG_SPEED, 2000, 1, e);
                fx(b, MobEffects.MOVEMENT_SPEED, 1600, 0, e);
                fx(b, MobEffects.NIGHT_VISION, 1600, 0, e);
            }
            case "spiced_rum" -> {
                fx(b, MobEffects.FIRE_RESISTANCE, 1800, 0, e);
                fx(b, MobEffects.DAMAGE_BOOST, 1400, 1, e);
                fx(b, ModEffects.WARMTH.get(), 2400, 0, e);
            }
            case "glacier_gin" -> {
                fx(b, ModEffects.COLD_RESIST.get(), 2600, 1, e);
                fx(b, MobEffects.WATER_BREATHING, 1400, 0, e);
                fx(b, MobEffects.MOVEMENT_SPEED, 1400, 0, e);
            }
            case "smoky_whisky" -> {
                fx(b, MobEffects.DAMAGE_RESISTANCE, 1200, 0, e);
                fx(b, MobEffects.FIRE_RESISTANCE, 1200, 0, e);
                fx(b, MobEffects.ABSORPTION, 1600, 1, e);
                fx(b, ModEffects.WARMTH.get(), 1600, 0, e);
            }
            case "aurora_champagne" -> {
                fx(b, MobEffects.SLOW_FALLING, 1600, 0, e);
                fx(b, MobEffects.NIGHT_VISION, 2400, 0, e);
                fx(b, ModEffects.COLD_RESIST.get(), 2400, 0, e);
            }
            case "snow_plum_wine" -> {
                fx(b, MobEffects.REGENERATION, 200, 1, e);
                fx(b, ModEffects.COLD_RESIST.get(), 1800, 0, e);
                fx(b, MobEffects.DAMAGE_RESISTANCE, 600, 0, e);
            }
            case "ember_brandy" -> {
                fx(b, MobEffects.FIRE_RESISTANCE, 2600, 0, e);
                fx(b, MobEffects.DAMAGE_BOOST, 1200, 1, e);
                fx(b, MobEffects.DAMAGE_RESISTANCE, 800, 0, e);
                fx(b, ModEffects.WARMTH.get(), 2600, 0, e);
            }
            default -> {
                fx(b, ModEffects.WARMTH.get(), 1200, 0, e);
                fx(b, ModEffects.COLD_RESIST.get(), 1200, 0, e);
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        if (!a.isClientSide) {
            int e = getAged(d);
            apply(id, b, e);
            b.addEffect(new MobEffectInstance(ModEffects.DRUNK.get(), Math.max(80, 140 - e * 20), e >= 2 ? 1 : 0));
            VodkaBottleItem.addDrunkLoad(b, 1 + e / 2);
            a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8f, 1.05f);
            if (!b.getAbilities().instabuild) {
                if (d.getCount() == 1) b.setItemInHand(c, new ItemStack(Items.GLASS_BOTTLE));
                else {
                    d.shrink(1);
                    if (!b.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) b.drop(new ItemStack(Items.GLASS_BOTTLE), false);
                }
            }
            b.getCooldowns().addCooldown(this, 20);
            b.getInventory().setChanged();
        }
        return InteractionResultHolder.sidedSuccess(b.getItemInHand(c), a.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("item.create_winter." + id + ".desc").withStyle(ChatFormatting.GOLD));
        int e = getAged(a);
        if (e > 0) c.add(Component.translatable("tooltip.create_winter.vodka.aged", e).withStyle(ChatFormatting.YELLOW));
        c.add(Component.translatable("tooltip.create_winter.alcohol.bottle").withStyle(ChatFormatting.GRAY));
    }
}
