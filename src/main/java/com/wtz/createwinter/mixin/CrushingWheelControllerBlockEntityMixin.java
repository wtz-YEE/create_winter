package com.wtz.createwinter.mixin;

import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingInventory;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.foundation.item.ItemHelper;
import com.wtz.createwinter.util.BrittleOre;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Mixin(value = CrushingWheelControllerBlockEntity.class, remap = false)
public abstract class CrushingWheelControllerBlockEntityMixin {
    @Shadow
    public ProcessingInventory inventory;

    @Shadow
    public abstract Optional<ProcessingRecipe<RecipeWrapper>> findRecipe();

    @Unique
    private boolean cwBrittle;

    @Unique
    private int cwCount;

    @Unique
    private ProcessingRecipe<?> cwRecipe;

    @Inject(method = "itemInserted", at = @At("TAIL"))
    private void cwInserted(ItemStack a, CallbackInfo b) {
        if (BrittleOre.isBrittle(inventory.getStackInSlot(0))) {
            inventory.remainingTime = Math.max(1f, inventory.remainingTime * 0.1f);
            inventory.recipeDuration = inventory.remainingTime;
        }
    }

    @Inject(method = "applyRecipe", at = @At("HEAD"))
    private void cwApplyHead(CallbackInfo a) {
        ItemStack b = inventory.getStackInSlot(0);
        cwBrittle = BrittleOre.isBrittle(b);
        cwCount = b.getCount();
        cwRecipe = cwBrittle ? findRecipe().map(c -> (ProcessingRecipe<?>) c).orElse(null) : null;
    }

    @Inject(method = "applyRecipe", at = @At("TAIL"))
    private void cwApplyTail(CallbackInfo a) {
        if (!cwBrittle || cwRecipe == null) return;
        List<ItemStack> b = new ArrayList<>();
        for (int i = 0; i < cwCount; i++) {
            if (ThreadLocalRandom.current().nextBoolean()) {
                for (ItemStack c : cwRecipe.rollResults()) ItemHelper.addToList(c, b);
            }
        }
        cwBrittle = false;
        cwRecipe = null;
        for (ItemStack c : b) {
            ItemStack d = c.copy();
            for (int i = 1; i < inventory.getSlots() && !d.isEmpty(); i++) {
                ItemStack e = inventory.getStackInSlot(i);
                if (e.isEmpty()) {
                    inventory.setStackInSlot(i, d.copy());
                    d.setCount(0);
                } else if (ItemStack.isSameItemSameTags(e, d) && e.getCount() < e.getMaxStackSize()) {
                    int f = Math.min(d.getCount(), e.getMaxStackSize() - e.getCount());
                    e.grow(f);
                    d.shrink(f);
                }
            }
        }
    }
}
