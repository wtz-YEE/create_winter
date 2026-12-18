package com.wtz.createwinter.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class FrostTurbineBladeItem extends Item {
    private final int tier;

    public FrostTurbineBladeItem(int a, Properties b) {
        super(b);
        tier = a;
    }

    public int getTier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("tooltip.create_winter.turbine_blade.tier", tier).withStyle(ChatFormatting.AQUA));
        c.add(Component.translatable("tooltip.create_winter.turbine_blade.desc").withStyle(ChatFormatting.GRAY));
    }
}