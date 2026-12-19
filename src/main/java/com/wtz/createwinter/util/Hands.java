package com.wtz.createwinter.util;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class Hands {
    public static void give(Player a, InteractionHand b, ItemStack c, ItemStack d) {
        if (!a.getAbilities().instabuild) {
            if (c.getCount() == 1) a.setItemInHand(b, d);
            else {
                c.shrink(1);
                if (!a.getInventory().add(d)) a.drop(d, false);
            }
        }
        a.getInventory().setChanged();
    }

    public static void replace(Player a, InteractionHand b, ItemStack c, ItemStack d) {
        if (!a.getAbilities().instabuild) a.setItemInHand(b, d);
        a.getInventory().setChanged();
    }

    public static void fill(Player a, InteractionHand b, ItemStack c, ItemStack d) {
        if (c.getCount() == 1) a.setItemInHand(b, d);
        else {
            c.shrink(1);
            if (!a.getInventory().add(d)) a.drop(d, false);
        }
        a.getInventory().setChanged();
    }
}