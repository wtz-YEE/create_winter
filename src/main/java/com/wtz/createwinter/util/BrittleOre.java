package com.wtz.createwinter.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class BrittleOre {
    public static final String TAG = "Brittle";
    private static final TagKey<Item> RAW = ItemTags.create(new ResourceLocation("forge", "raw_materials"));
    private static final TagKey<Item> CRUSHED = ItemTags.create(new ResourceLocation("create", "crushed_raw_materials"));
    private static final TagKey<Item> ORES = ItemTags.create(new ResourceLocation("forge", "ores"));

    private BrittleOre() {
    }

    public static boolean isBrittle(ItemStack a) {
        return !a.isEmpty() && a.hasTag() && a.getTag().getBoolean(TAG);
    }

    public static void makeBrittle(ItemStack a) {
        if (!a.isEmpty()) a.getOrCreateTag().putBoolean(TAG, true);
    }

    public static boolean isOre(ItemStack a) {
        if (a.isEmpty()) return false;
        ResourceLocation b = BuiltInRegistries.ITEM.getKey(a.getItem());
        String c = b.getPath();
        if (c.contains("raw_") || c.contains("crushed_raw") || c.contains("crushed_ore")) return true;
        return a.is(RAW) || a.is(CRUSHED) || a.is(ORES);
    }

    public static boolean canCrisp(ItemStack a) {
        return isOre(a) && !isBrittle(a);
    }
}
