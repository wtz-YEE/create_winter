package com.wtz.createwinter.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class WinterGogglesData {
    public static final int SLOTS = 3;
    private static final String KEY = "GoggleUpgrades";

    public static List<GoggleUpgradeItem.UpgradeType> getUpgrades(ItemStack a) {
        List<GoggleUpgradeItem.UpgradeType> b = new ArrayList<>();
        if (!(a.getItem() instanceof WinterGogglesItem)) return b;
        ListTag c = a.getOrCreateTag().getList(KEY, Tag.TAG_STRING);
        for (int d = 0; d < c.size(); d++) {
            GoggleUpgradeItem.UpgradeType e = GoggleUpgradeItem.UpgradeType.byName(c.getString(d));
            if (e != null && !b.contains(e)) b.add(e);
        }
        return b;
    }

    public static boolean has(ItemStack a, GoggleUpgradeItem.UpgradeType b) {
        return getUpgrades(a).contains(b);
    }

    public static boolean install(ItemStack a, GoggleUpgradeItem.UpgradeType b) {
        if (!(a.getItem() instanceof WinterGogglesItem) || b == null) return false;
        List<GoggleUpgradeItem.UpgradeType> c = getUpgrades(a);
        if (c.contains(b) || c.size() >= SLOTS) return false;
        c.add(b);
        save(a, c);
        return true;
    }

    private static void save(ItemStack a, List<GoggleUpgradeItem.UpgradeType> b) {
        ListTag c = new ListTag();
        for (GoggleUpgradeItem.UpgradeType d : b) c.add(StringTag.valueOf(d.getName()));
        CompoundTag e = a.getOrCreateTag();
        e.put(KEY, c);
    }
}