package com.wtz.createwinter.mixin;

import com.wtz.createwinter.util.BrittleOre;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {
    @Unique
    private boolean cwBrittle;

    @Inject(method = "getTotalCookTime", at = @At("RETURN"), cancellable = true)
    private static void cwCookTime(Level a, AbstractFurnaceBlockEntity b, CallbackInfoReturnable<Integer> c) {
        if (BrittleOre.isBrittle(b.getItem(0))) c.setReturnValue(Math.max(1, c.getReturnValue() / 10));
    }

    @Inject(method = "burn", at = @At("HEAD"))
    private void cwBurnHead(RegistryAccess a, Recipe<?> b, NonNullList<ItemStack> c, int d, CallbackInfoReturnable<Boolean> e) {
        cwBrittle = BrittleOre.isBrittle(c.get(0));
    }

    @Inject(method = "burn", at = @At("RETURN"), cancellable = true)
    private void cwBurnReturn(RegistryAccess a, Recipe<?> b, NonNullList<ItemStack> c, int d, CallbackInfoReturnable<Boolean> e) {
        if (cwBrittle && Boolean.TRUE.equals(e.getReturnValue())) {
            ItemStack out = c.get(2);
            if (!out.isEmpty() && out.getCount() < out.getMaxStackSize() && java.util.concurrent.ThreadLocalRandom.current().nextFloat() < 0.5f) out.grow(1);
        }
        cwBrittle = false;
    }
}
