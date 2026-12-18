package com.wtz.createwinter.item;

import com.wtz.createwinter.CreateWinter;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class ExoskeletonItem extends ArmorItem {
    private final ExoTier tier;

    public ExoskeletonItem(ExoTier a, Properties b) {
        super(a.getMaterial(), ArmorItem.Type.CHESTPLATE, b);
        tier = a;
    }

    public ExoTier getTier() {
        return tier;
    }

    @Override
    public String getArmorTexture(ItemStack a, Entity b, EquipmentSlot c, String d) {
        return CreateWinter.MODID + ":textures/models/armor/exoskeleton_" + tier.getName() + "_layer_1.png";
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("tooltip.create_winter.exoskeleton.tier", tier.getArms(), tier.getModules())
                .withStyle(ChatFormatting.AQUA));
        c.add(Component.translatable("tooltip.create_winter.exoskeleton.cold", ExoData.getColdAir(a), ExoData.getCapacity(a), ExoData.getConsumption(a))
                .withStyle(ChatFormatting.GRAY));
        c.add(Component.translatable("tooltip.create_winter.exoskeleton.key").withStyle(ChatFormatting.DARK_GRAY));
    }
}