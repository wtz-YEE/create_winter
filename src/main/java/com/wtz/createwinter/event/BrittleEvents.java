package com.wtz.createwinter.event;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.util.BrittleOre;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CreateWinter.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BrittleEvents {
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent a) {
        if (BrittleOre.isBrittle(a.getItemStack())) {
            a.getToolTip().add(Component.translatable("tooltip.create_winter.brittle").withStyle(ChatFormatting.AQUA));
            a.getToolTip().add(Component.translatable("tooltip.create_winter.brittle.desc").withStyle(ChatFormatting.GRAY));
        }
    }
}
