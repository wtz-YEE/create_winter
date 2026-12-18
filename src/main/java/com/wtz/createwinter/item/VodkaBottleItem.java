package com.wtz.createwinter.item;

import com.wtz.createwinter.registry.ModEffects;
import net.minecraft.ChatFormatting;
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

    public static void drink(Player a, int b, String c, int d) {
        int e = d * 200;
        int f = 600 + e;
        int g = 400 + d * 100;
        int h = 180;
        if ("flower".equals(c)) f = (int) (f * 1.6f);
        if ("berry".equals(c)) g = (int) (g * 1.6f);
        if ("apple".equals(c)) h += 100;
        if (b == CHILLED) {
            f = 1200 + e;
            g = 1200 + d * 100;
            h = 120;
        } else if (b == PREMIUM) {
            f = 1800 + e;
            g = 1800 + d * 100;
            h = 120;
        }
        a.addEffect(new MobEffectInstance(ModEffects.WARMTH.get(), f, 0));
        a.addEffect(new MobEffectInstance(ModEffects.COLD_RESIST.get(), g, 0));
        a.addEffect(new MobEffectInstance(ModEffects.DRUNK.get(), h, b == PREMIUM ? 1 : 0));
        if (b == PREMIUM) a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0));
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
            drink(b, grade, getFlavor(d), getAged(d));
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
        c.add(Component.translatable(grade == PREMIUM ? "item.create_winter.premium_vodka.desc" : grade == CHILLED ? "item.create_winter.chilled_vodka.desc" : "item.create_winter.vodka_bottle.desc").withStyle(ChatFormatting.GRAY));
        String e = getFlavor(a);
        if (!"plain".equals(e)) c.add(Component.translatable("tooltip.create_winter.vodka.flavor." + e).withStyle(ChatFormatting.LIGHT_PURPLE));
        int f = getAged(a);
        if (f > 0) c.add(Component.translatable("tooltip.create_winter.vodka.aged", f).withStyle(ChatFormatting.GOLD));
        c.add(Component.translatable("tooltip.create_winter.vodka.store").withStyle(ChatFormatting.AQUA));
    }
}