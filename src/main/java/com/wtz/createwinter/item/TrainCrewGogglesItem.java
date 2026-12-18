package com.wtz.createwinter.item;

import com.simibubi.create.content.equipment.goggles.GogglesItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class TrainCrewGogglesItem extends GogglesItem {
    static {
        GogglesItem.addIsWearingPredicate(a -> a.getInventory().armor.stream().anyMatch(b -> b.getItem() instanceof TrainCrewGogglesItem));
    }

    public TrainCrewGogglesItem(Properties a) {
        super(a);
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("item.create_winter.train_crew_goggles.desc").withStyle(ChatFormatting.GRAY));
        c.add(Component.translatable("item.create_winter.train_crew_goggles.desc2").withStyle(ChatFormatting.AQUA));
    }
}