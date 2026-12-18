package com.wtz.createwinter.recipe;

import com.google.gson.JsonObject;
import com.wtz.createwinter.registry.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

public class FreezingRecipe implements Recipe<Container> {
    private final Ingredient input;
    private final ItemStack result;
    private ResourceLocation id;

    public FreezingRecipe(ResourceLocation a, Ingredient b, ItemStack c) {
        id = a;
        input = b;
        result = c;
    }

    public Ingredient getInput() {
        return input;
    }

    @Override
    public boolean matches(Container a, Level b) {
        return input.test(a.getItem(0));
    }

    @Override
    public ItemStack assemble(Container a, RegistryAccess b) {
        ItemStack c = result.copy();
        ItemStack d = a.getItem(0);
        if (d.hasTag()) {
            if (d.getTag().contains("Flavor")) c.getOrCreateTag().putString("Flavor", d.getTag().getString("Flavor"));
            if (d.getTag().contains("Aged")) c.getOrCreateTag().putInt("Aged", d.getTag().getInt("Aged"));
        }
        return c;
    }

    @Override
    public boolean canCraftInDimensions(int a, int b) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess a) {
        return result;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(Container a) {
        return NonNullList.withSize(a.getContainerSize(), ItemStack.EMPTY);
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(com.wtz.createwinter.registry.ModBlocks.FREEZER_ITEM.get());
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.FREEZING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.FREEZING_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<FreezingRecipe> {
        @Override
        public FreezingRecipe fromJson(ResourceLocation a, JsonObject b) {
            Ingredient c = Ingredient.fromJson(GsonHelper.getAsJsonObject(b, "ingredient"));
            JsonObject d = GsonHelper.getAsJsonObject(b, "result");
            String e = GsonHelper.getAsString(d, "item");
            int f = GsonHelper.getAsInt(d, "count", 1);
            ItemStack g = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(e)), f);
            return new FreezingRecipe(a, c, g);
        }

        @Override
        public FreezingRecipe fromNetwork(ResourceLocation a, FriendlyByteBuf b) {
            Ingredient c = Ingredient.fromNetwork(b);
            ItemStack d = b.readItem();
            return new FreezingRecipe(a, c, d);
        }

        @Override
        public void toNetwork(FriendlyByteBuf a, FreezingRecipe b) {
            b.input.toNetwork(a);
            a.writeItem(b.result);
        }
    }
}