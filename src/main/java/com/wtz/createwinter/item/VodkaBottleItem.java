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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class VodkaBottleItem extends Item {
    public static final int NORMAL = 0;
    public static final int CHILLED = 1;
    public static final int PREMIUM = 2;
    public static final int RECTIFIED = 3;
    private final int grade;

    public VodkaBottleItem(int a, Properties b) {
        super(b);
        grade = a;
    }

    public int getGrade() {
        return grade;
    }

    public boolean isChilled() {
        return grade >= CHILLED;
    }

    public static int getAged(ItemStack a) {
        return a.getOrCreateTag().getInt("Aged");
    }

    public static void setAged(ItemStack a, int b) {
        a.getOrCreateTag().putInt("Aged", Math.max(0, Math.min(3, b)));
    }

    public static String getFlavor(ItemStack a) {
        String b = a.getOrCreateTag().getString("Flavor");
        return b.isEmpty() ? "plain" : b;
    }

    public static String getFlavor2(ItemStack a) {
        String b = a.getOrCreateTag().getString("Flavor2");
        return b.isEmpty() ? "plain" : b;
    }

    public static void setFlavor2(ItemStack a, String b) {
        a.getOrCreateTag().putString("Flavor2", b == null ? "plain" : b);
    }

    public static void cure(Player a) {
        a.removeEffect(ModEffects.HANGOVER.get());
        a.removeEffect(ModEffects.DRUNK.get());
        a.getPersistentData().putInt("CWDrunk", 0);
        a.addEffect(new MobEffectInstance(ModEffects.SOBER.get(), 600, 0, true, false));
    }

    public static void addDrunkLoad(Player a, int b) {
        if (a.hasEffect(ModEffects.SOBER.get())) return;
        CompoundTag e = a.getPersistentData();
        int f = e.getInt("CWDrunk") + 1 + b;
        if (f >= 6) {
            a.addEffect(new MobEffectInstance(ModEffects.HANGOVER.get(), 1600 + b * 600, Math.min(2, f / 6 - 1), true, false));
            f = 0;
        }
        e.putInt("CWDrunk", f);
    }

    public static void drink(Player a, int b, String c, int d) {
        drink(a, b, c, d, "plain");
    }

    public static void drink(Player a, int b, String c, int d, String c2) {
        int e = d * 200;
        int f = 600 + e;
        int g = 400 + d * 100;
        int h = 180;
        if (b == CHILLED) {
            f = 1200 + e;
            g = 1200 + d * 100;
            h = 120;
        } else if (b == PREMIUM) {
            f = 1800 + e;
            g = 1800 + d * 100;
            h = 120;
        } else if (b == RECTIFIED) {
            f = 2400 + e;
            g = 2400 + d * 100;
            h = 100;
        }
        if ("flower".equals(c)) f = (int) (f * 1.6f);
        if ("berry".equals(c)) g = (int) (g * 1.6f);
        if ("apple".equals(c)) h += 100;
        if ("frost".equals(c)) { f = (int) (f * 1.4f); g = (int) (g * 1.4f); a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400, 0)); }
        if ("flame".equals(c)) { h -= 40; a.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600, 0)); }
        if ("flower".equals(c2)) f = (int) (f * 1.3f);
        if ("berry".equals(c2)) g = (int) (g * 1.3f);
        if ("apple".equals(c2)) h += 60;
        if ("frost".equals(c2)) { f = (int) (f * 1.4f); g = (int) (g * 1.4f); a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400, 0)); }
        if ("flame".equals(c2)) { h -= 40; a.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600, 0)); }
        flavorFx(a, c, e);
        flavorFx(a, c2, e);
        a.addEffect(new MobEffectInstance(ModEffects.WARMTH.get(), Math.max(100, f), 0));
        a.addEffect(new MobEffectInstance(ModEffects.COLD_RESIST.get(), Math.max(100, g), 0));
        a.addEffect(new MobEffectInstance(ModEffects.DRUNK.get(), Math.max(80, h), b == PREMIUM || b == RECTIFIED ? 1 : 0));
        if (b == PREMIUM) a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0));
        if (b == RECTIFIED) a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 400, 0));
        addDrunkLoad(a, d);
    }

    private static void flavorFx(Player a, String b, int c) {
        switch (b) {
            case "mint" -> {
                a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600 + c, 0));
                a.addEffect(new MobEffectInstance(MobEffects.JUMP, 400 + c, 0));
            }
            case "coffee" -> {
                a.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 800 + c, 0));
                a.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600 + c, 0));
            }
            case "honey" -> {
                a.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120 + c, 0));
                a.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600 + c, 0));
            }
            case "malt" -> a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600 + c, 0));
            case "smoke" -> {
                a.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400 + c, 0));
                a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200 + c, 0));
            }
            default -> {
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        if (b.isShiftKeyDown()) {
            ItemStack e = b.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
            if (ExoData.isExo(e) && ExoData.hasModule(e, ExoModuleItem.ModuleType.FLASK)) {
                if (!a.isClientSide) {
                    int f = ExoData.getFlaskVodka(e) + ExoData.getFlaskChilled(e) + ExoData.getFlaskPremium(e);
                    if (f >= 8) {
                        b.displayClientMessage(Component.translatable("message.create_winter.flask_full").withStyle(ChatFormatting.RED), true);
                        return InteractionResultHolder.fail(d);
                    }
                    if (grade == PREMIUM) ExoData.setFlaskPremium(e, ExoData.getFlaskPremium(e) + 1);
                    else if (grade == CHILLED) ExoData.setFlaskChilled(e, ExoData.getFlaskChilled(e) + 1);
                    else ExoData.setFlaskVodka(e, ExoData.getFlaskVodka(e) + 1);
                    a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.6f, 1.5f);
                    if (!b.getAbilities().instabuild) {
                        if (d.getCount() == 1) b.setItemInHand(c, new ItemStack(Items.GLASS_BOTTLE));
                        else {
                            d.shrink(1);
                            if (!b.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) b.drop(new ItemStack(Items.GLASS_BOTTLE), false);
                        }
                    }
                    b.getInventory().setChanged();
                }
                return InteractionResultHolder.sidedSuccess(b.getItemInHand(c), a.isClientSide);
            }
        }
        if (!a.isClientSide) {
            drink(b, grade, getFlavor(d), getAged(d), getFlavor2(d));
            a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8f, 1.0f);
            if (!b.getAbilities().instabuild) {
                if (d.getCount() == 1) b.setItemInHand(c, new ItemStack(Items.GLASS_BOTTLE));
                else {
                    d.shrink(1);
                    if (!b.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) b.drop(new ItemStack(Items.GLASS_BOTTLE), false);
                }
            }
            b.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(b.getItemInHand(c), a.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        if (grade == RECTIFIED) c.add(Component.translatable("item.create_winter.rectified_vodka.desc").withStyle(ChatFormatting.GRAY));
        else c.add(Component.translatable(grade == PREMIUM ? "item.create_winter.premium_vodka.desc" : grade == CHILLED ? "item.create_winter.chilled_vodka.desc" : "item.create_winter.vodka_bottle.desc").withStyle(ChatFormatting.GRAY));
        String e = getFlavor(a);
        if (!"plain".equals(e)) c.add(Component.translatable("tooltip.create_winter.vodka.flavor." + e).withStyle(ChatFormatting.LIGHT_PURPLE));
        String e2 = getFlavor2(a);
        if (!"plain".equals(e2)) c.add(Component.translatable("tooltip.create_winter.vodka.flavor." + e2).withStyle(ChatFormatting.AQUA));
        int f = getAged(a);
        if (f > 0) c.add(Component.translatable("tooltip.create_winter.vodka.aged", f).withStyle(ChatFormatting.GOLD));
        c.add(Component.translatable("tooltip.create_winter.vodka.store").withStyle(ChatFormatting.AQUA));
    }
}