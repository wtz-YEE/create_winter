package com.wtz.createwinter.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.List;

public class WinterCategory implements IRecipeCategory<WinterRecipe> {
    private final RecipeType<WinterRecipe> type;
    private final String titleKey;
    private final IDrawable icon;
    private final IDrawable arrow;

    public WinterCategory(RecipeType<WinterRecipe> a, String b, IGuiHelper c, ItemLike d) {
        type = a;
        titleKey = b;
        icon = c.createDrawableItemStack(new ItemStack(d));
        arrow = c.getRecipeArrow();
    }

    @Override
    public RecipeType<WinterRecipe> getRecipeType() {
        return type;
    }

    @Override
    public Component getTitle() {
        return Component.translatable(titleKey);
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return 168;
    }

    @Override
    public int getHeight() {
        return 44;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder a, WinterRecipe b, IFocusGroup c) {
        List<List<ItemStack>> d = b.inputs();
        for (int i = 0; i < d.size(); i++) {
            a.addSlot(RecipeIngredientRole.INPUT, 6 + i * 19, 12).addItemStacks(d.get(i)).setStandardSlotBackground();
        }
        int ox = 6 + Math.max(1, d.size()) * 19 + 8;
        var e = a.addSlot(RecipeIngredientRole.OUTPUT, ox, 12).addItemStack(b.output()).setOutputSlotBackground();
        String f = b.note();
        if (f != null && !f.isEmpty()) e.addRichTooltipCallback((g, h) -> h.add(Component.translatable(f)));
    }

    @Override
    public void draw(WinterRecipe a, IRecipeSlotsView b, GuiGraphics c, double d, double e) {
        int ox = 6 + Math.max(1, a.inputs().size()) * 19 + 8;
        arrow.draw(c, ox - 21, 12);
        Component f = a.time() <= 0 ? Component.translatable("create_winter.jei.instant") : Component.translatable("create_winter.jei.time", a.time());
        c.drawString(Minecraft.getInstance().font, f, 6, 34, 0x808080, false);
    }
}