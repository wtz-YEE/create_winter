package com.wtz.createwinter.item;

import com.wtz.createwinter.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class WinterDrinkItem extends Item {
    public static final int MUG = 0;
    public static final int COCKTAIL = 1;
    public static final int TEA = 2;
    public static final int SNACK = 3;
    private final int mode;
    private final int kind;

    public WinterDrinkItem(int a, int b, Properties c) {
        super(c);
        mode = a;
        kind = b;
    }

    public int getMode() {
        return mode;
    }

    public int getKind() {
        return kind;
    }

    public static ItemStack fillMug(ItemStack a, int b, String c, int d, String e, String f) {
        a.getOrCreateTag().putBoolean("MugFilled", true);
        a.getOrCreateTag().putInt("MugGrade", b);
        a.getOrCreateTag().putString("MugFlavor", c);
        a.getOrCreateTag().putInt("MugAged", d);
        a.getOrCreateTag().putString("MugFlavor2", e);
        if (f != null && !f.isEmpty()) a.setHoverName(Component.literal(f));
        return a;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        if (mode == SNACK) return super.use(a, b, c);
        if (mode == MUG) {
            CompoundTag e = d.getTag();
            if (e == null || !e.getBoolean("MugFilled")) {
                if (!a.isClientSide) b.displayClientMessage(Component.translatable("message.create_winter.mug_empty").withStyle(ChatFormatting.AQUA), true);
                return InteractionResultHolder.fail(d);
            }
            if (!a.isClientSide) {
                int f = e.getInt("MugGrade");
                if (b.isShiftKeyDown()) {
                    ItemStack x = b.getInventory().armor.get(net.minecraft.world.entity.EquipmentSlot.CHEST.getIndex());
                    if (ExoData.isExo(x) && ExoData.hasModule(x, ExoModuleItem.ModuleType.FLASK) && ExoData.getFlaskVodka(x) + ExoData.getFlaskChilled(x) + ExoData.getFlaskPremium(x) < 8) {
                        exoFlask(b, f);
                        a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.5f, 1.6f);
                        d.removeTagKey("MugFilled");
                        d.removeTagKey("MugGrade");
                        d.removeTagKey("MugFlavor");
                        d.removeTagKey("MugAged");
                        d.removeTagKey("MugFlavor2");
                        d.resetHoverName();
                        return InteractionResultHolder.sidedSuccess(d, false);
                    }
                }
                String g = e.getString("MugFlavor");
                if (g.isEmpty()) g = "plain";
                String h = e.getString("MugFlavor2");
                if (h.isEmpty()) h = "plain";
                VodkaBottleItem.drink(b, f, g, e.getInt("MugAged"), h);
                a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8f, 1.1f);
                d.removeTagKey("MugFilled");
                d.removeTagKey("MugGrade");
                d.removeTagKey("MugFlavor");
                d.removeTagKey("MugAged");
                d.removeTagKey("MugFlavor2");
                d.resetHoverName();
                b.getCooldowns().addCooldown(this, 24);
            }
            return InteractionResultHolder.sidedSuccess(d, a.isClientSide);
        }
        if (mode == COCKTAIL) {
            if (!a.isClientSide) {
                if (kind == 0) {
                    b.addEffect(new MobEffectInstance(ModEffects.WARMTH.get(), 1800, 0));
                    b.addEffect(new MobEffectInstance(ModEffects.COLD_RESIST.get(), 2400, 1));
                    b.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 2400, 0));
                } else if (kind == 1) {
                    b.addEffect(new MobEffectInstance(ModEffects.WARMTH.get(), 2400, 1));
                    b.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1));
                    b.addEffect(new MobEffectInstance(ModEffects.FRAGRANCE.get(), 1200, 0));
                } else {
                    switch (kind) {
                        case 2 -> {
                            b.addEffect(new MobEffectInstance(ModEffects.COLD_RESIST.get(), 1800, 0));
                            b.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 1200, 1));
                            b.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 900, 0));
                        }
                        case 3 -> {
                            b.addEffect(new MobEffectInstance(ModEffects.COLD_RESIST.get(), 2400, 1));
                            b.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 0));
                            b.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 2000, 0));
                        }
                        case 4 -> {
                            b.addEffect(new MobEffectInstance(ModEffects.WARMTH.get(), 2400, 1));
                            b.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1600, 0));
                            b.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 1));
                        }
                        case 5 -> {
                            b.addEffect(new MobEffectInstance(ModEffects.WARMTH.get(), 1800, 0));
                            b.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 300, 1));
                            b.addEffect(new MobEffectInstance(MobEffects.SATURATION, 200, 0));
                        }
                        case 6 -> {
                            b.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1800, 1));
                            b.addEffect(new MobEffectInstance(MobEffects.JUMP, 1200, 1));
                            b.addEffect(new MobEffectInstance(ModEffects.COLD_RESIST.get(), 1800, 0));
                        }
                        case 7 -> {
                            b.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 2400, 1));
                            b.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 2400, 0));
                            b.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1600, 0));
                        }
                        case 8 -> {
                            b.addEffect(new MobEffectInstance(ModEffects.COLD_RESIST.get(), 2000, 0));
                            b.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1600, 1));
                            b.addEffect(new MobEffectInstance(MobEffects.HEAL, 1, 1));
                        }
                        case 9 -> {
                            b.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 500, 1));
                            b.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1000, 0));
                            b.addEffect(new MobEffectInstance(ModEffects.WARMTH.get(), 2000, 0));
                        }
                        case 10 -> {
                            b.addEffect(new MobEffectInstance(ModEffects.COLD_RESIST.get(), 3000, 2));
                            b.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 1));
                            b.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 1600, 0));
                        }
                        case 11 -> {
                            b.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 2));
                            b.addEffect(new MobEffectInstance(ModEffects.FRAGRANCE.get(), 2400, 0));
                            b.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 1600, 0));
                        }
                        case 12 -> {
                            b.addEffect(new MobEffectInstance(ModEffects.WARMTH.get(), 2600, 1));
                            b.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1800, 0));
                            b.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1400, 1));
                            b.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 800, 0));
                        }
                        default -> {
                        }
                    }
                }
                b.addEffect(new MobEffectInstance(ModEffects.DRUNK.get(), 100, 0));
                a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.9f, 1.3f);
                consumeBottle(b, c, d);
            }
            return InteractionResultHolder.sidedSuccess(d, a.isClientSide);
        }
        if (!a.isClientSide) {
            VodkaBottleItem.cure(b);
            b.addEffect(new MobEffectInstance(ModEffects.WARMTH.get(), 900, 0));
            b.addEffect(new MobEffectInstance(ModEffects.COLD_RESIST.get(), 1400, 0));
            a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8f, 1.4f);
            consumeBottle(b, c, d);
        }
        return InteractionResultHolder.sidedSuccess(d, a.isClientSide);
    }

    private static void exoFlask(Player a, int b) {
        ItemStack e = a.getInventory().armor.get(net.minecraft.world.entity.EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isExo(e) || !ExoData.hasModule(e, ExoModuleItem.ModuleType.FLASK)) return;
        if (ExoData.getFlaskVodka(e) + ExoData.getFlaskChilled(e) + ExoData.getFlaskPremium(e) >= 8) return;
        if (b == VodkaBottleItem.PREMIUM) ExoData.setFlaskPremium(e, ExoData.getFlaskPremium(e) + 1);
        else if (b == VodkaBottleItem.CHILLED) ExoData.setFlaskChilled(e, ExoData.getFlaskChilled(e) + 1);
        else ExoData.setFlaskVodka(e, ExoData.getFlaskVodka(e) + 1);
    }

    private static void consumeBottle(Player a, InteractionHand b, ItemStack c) {
        if (a.getAbilities().instabuild) return;
        if (c.getCount() == 1) a.setItemInHand(b, new ItemStack(Items.GLASS_BOTTLE));
        else {
            c.shrink(1);
            if (!a.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) a.drop(new ItemStack(Items.GLASS_BOTTLE), false);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack a, Level b, LivingEntity c) {
        ItemStack d = super.finishUsingItem(a, b, c);
        if (!b.isClientSide && c instanceof Player e) {
            VodkaBottleItem.cure(e);
            b.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8f, 1.0f);
        }
        return d;
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        if (mode == MUG) {
            c.add(Component.translatable("item.create_winter.wine_mug.desc").withStyle(ChatFormatting.GRAY));
            if (a.getTag() != null && a.getTag().getBoolean("MugFilled")) {
                int e = a.getTag().getInt("MugGrade");
                c.add(Component.translatable(e == VodkaBottleItem.PREMIUM ? "item.create_winter.premium_vodka.desc" : e == VodkaBottleItem.CHILLED ? "item.create_winter.chilled_vodka.desc" : "item.create_winter.vodka_bottle.desc").withStyle(ChatFormatting.AQUA));
            }
        } else if (mode == COCKTAIL) {
            c.add(Component.translatable("item.create_winter.cocktail.desc." + kind).withStyle(ChatFormatting.AQUA));
        } else if (mode == TEA) {
            c.add(Component.translatable("item.create_winter.iced_tea.desc").withStyle(ChatFormatting.AQUA));
        } else {
            c.add(Component.translatable("item.create_winter.pickled_snack.desc").withStyle(ChatFormatting.GOLD));
        }
    }
}