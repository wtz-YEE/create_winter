package com.wtz.createwinter.item;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class Perishables {
    public static final TagKey<Item> PETALS = ItemTags.create(new ResourceLocation("create_winter", "petals"));

    public static boolean is(ItemStack a) {
        if (a.isEmpty()) return false;
        if (a.is(PETALS) || a.is(ItemTags.FLOWERS)) return true;
        Item b = a.getItem();
        return b == ModBlocks.NECTAR.get() || b == ModBlocks.MASH.get() || b == ModBlocks.VODKA_BOTTLE.get() || b == ModBlocks.CHILLED_VODKA.get() || b == ModBlocks.PREMIUM_VODKA.get() || b == ModBlocks.ICE_BOTTLE.get() || b == ModBlocks.BOUQUET_ITEM.get() || b == ModBlocks.WREATH_ITEM.get();
    }

    public static void preserve(ItemStack a) {
        if (a.is(ModBlocks.BOUQUET_ITEM.get()) && (a.getTag() == null || !a.getTag().getBoolean("Preserved"))) a.getOrCreateTag().putBoolean("Preserved", true);
    }
}