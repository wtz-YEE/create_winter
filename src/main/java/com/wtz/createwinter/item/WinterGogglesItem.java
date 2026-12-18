package com.wtz.createwinter.item;

import com.simibubi.create.content.equipment.goggles.GogglesItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class WinterGogglesItem extends GogglesItem {
    static {
        GogglesItem.addIsWearingPredicate(a -> a.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof WinterGogglesItem);
    }

    public WinterGogglesItem(Properties a) {
        super(a);
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("item.create_winter.winter_goggles.desc").withStyle(ChatFormatting.AQUA));
        List<GoggleUpgradeItem.UpgradeType> e = WinterGogglesData.getUpgrades(a);
        if (e.isEmpty()) {
            c.add(Component.translatable("tooltip.create_winter.goggles.upgrades_none").withStyle(ChatFormatting.GRAY));
        } else {
            StringBuilder f = new StringBuilder();
            for (int g = 0; g < e.size(); g++) {
                if (g > 0) f.append("、");
                f.append(Component.translatable(e.get(g).getTranslationKey()).getString());
            }
            c.add(Component.translatable("tooltip.create_winter.goggles.upgrades", f.toString()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        c.add(Component.translatable("tooltip.create_winter.goggles.upgrade_slots", e.size(), WinterGogglesData.SLOTS).withStyle(ChatFormatting.DARK_AQUA));
        c.add(Component.translatable("tooltip.create_winter.goggles.install_hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}