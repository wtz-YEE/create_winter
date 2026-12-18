package com.wtz.createwinter.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class GoggleUpgradeItem extends Item {
    public enum UpgradeType {
        THERMAL("thermal", "item.create_winter.thermal_vision_upgrade");

        private final String name;
        private final String key;

        UpgradeType(String a, String b) {
            name = a;
            key = b;
        }

        public String getName() {
            return name;
        }

        public String getTranslationKey() {
            return key;
        }

        public static UpgradeType byName(String a) {
            for (UpgradeType b : values()) {
                if (b.name.equals(a)) return b;
            }
            return null;
        }
    }

    private final UpgradeType type;

    public GoggleUpgradeItem(UpgradeType a, Properties b) {
        super(b);
        type = a;
    }

    public UpgradeType getType() {
        return type;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        ItemStack e = b.getItemBySlot(EquipmentSlot.HEAD);
        if (!(e.getItem() instanceof WinterGogglesItem)) return InteractionResultHolder.pass(d);
        List<GoggleUpgradeItem.UpgradeType> f = WinterGogglesData.getUpgrades(e);
        if (f.contains(type) || f.size() >= WinterGogglesData.SLOTS) return InteractionResultHolder.fail(d);
        if (!a.isClientSide) {
            ItemStack g = e.copy();
            WinterGogglesData.install(g, type);
            b.setItemSlot(EquipmentSlot.HEAD, g);
            if (b instanceof net.minecraft.server.level.ServerPlayer h) h.inventoryMenu.broadcastChanges();
            if (!b.getAbilities().instabuild) d.shrink(1);
            b.getInventory().setChanged();
            a.playSound(null, b.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.8f, 1.3f);
        }
        return InteractionResultHolder.sidedSuccess(d, a.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        if (type == UpgradeType.THERMAL) {
            c.add(Component.translatable("item.create_winter.thermal_vision_upgrade.desc").withStyle(ChatFormatting.RED));
            c.add(Component.translatable("item.create_winter.thermal_vision_upgrade.desc2").withStyle(ChatFormatting.AQUA));
        }
        c.add(Component.translatable("tooltip.create_winter.goggles.install_hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}