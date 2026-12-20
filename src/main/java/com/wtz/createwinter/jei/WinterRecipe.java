package com.wtz.createwinter.jei;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public record WinterRecipe(List<List<ItemStack>> inputs, ItemStack output, int time, String note) {
    public WinterRecipe {
        inputs = inputs.stream().map(List::copyOf).toList();
        output = output.copy();
    }
}