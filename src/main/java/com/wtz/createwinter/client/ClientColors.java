package com.wtz.createwinter.client;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.block.BouquetBlockEntity;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CreateWinter.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientColors {
    @SubscribeEvent
    public static void onBlockColors(RegisterColorHandlersEvent.Block a) {
        a.register((b, c, d, e) -> {
            if (c == null || d == null) return 0xFFFFFF;
            return c.getBlockEntity(d) instanceof BouquetBlockEntity f ? f.getColor() : 0xFFFFFF;
        }, ModBlocks.BOUQUET.get());
    }

    @SubscribeEvent
    public static void onItemColors(RegisterColorHandlersEvent.Item a) {
        a.register((b, c) -> b.hasTag() && b.getTag().contains("Colors") && b.getTag().getIntArray("Colors").length > 0 ? b.getTag().getIntArray("Colors")[0] : 0xF38BAA, ModBlocks.BOUQUET_ITEM.get());
        a.register((b, c) -> com.wtz.createwinter.item.MixedCocktailItem.color(b), ModBlocks.MIXED_COCKTAIL.get());
    }
}