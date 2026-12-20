package com.wtz.createwinter.jei;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.recipe.FreezingRecipe;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class WinterJeiPlugin implements IModPlugin {
    private static RecipeType<WinterRecipe> type(String a) {
        return new RecipeType<>(new ResourceLocation(CreateWinter.MODID, a), WinterRecipe.class);
    }

    public static final RecipeType<WinterRecipe> FREEZING = type("freezing");
    public static final RecipeType<WinterRecipe> FERMENTING = type("fermenting");
    public static final RecipeType<WinterRecipe> DISTILLING = type("distilling");
    public static final RecipeType<WinterRecipe> PICKLING = type("pickling");
    public static final RecipeType<WinterRecipe> COCKTAIL = type("cocktail");

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(CreateWinter.MODID, "jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration a) {
        IGuiHelper b = a.getJeiHelpers().getGuiHelper();
        a.addRecipeCategories(
                new WinterCategory(FREEZING, "create_winter.jei.freezing", b, ModBlocks.FREEZER_ITEM.get()),
                new WinterCategory(FERMENTING, "create_winter.jei.fermenting", b, ModBlocks.FERMENTING_BARREL_ITEM.get()),
                new WinterCategory(DISTILLING, "create_winter.jei.distilling", b, ModBlocks.FIRE_STILL_ITEM.get()),
                new WinterCategory(PICKLING, "create_winter.jei.pickling", b, ModBlocks.PICKLE_BARREL_ITEM.get()),
                new WinterCategory(COCKTAIL, "create_winter.jei.cocktail", b, ModBlocks.COCKTAIL_STATION_ITEM.get()));
    }

    private static List<ItemStack> one(ItemLike a) {
        return List.of(new ItemStack(a));
    }

    private static List<ItemStack> many(ItemLike a, int b) {
        return List.of(new ItemStack(a, b));
    }

    private static List<ItemStack> alt(List<ItemLike> a) {
        List<ItemStack> b = new ArrayList<>();
        for (ItemLike c : a) b.add(new ItemStack(c));
        return b;
    }

    private static List<ItemStack> petals() {
        List<ItemLike> a = new ArrayList<>();
        for (var b : ModBlocks.PETALS) a.add(b.get());
        a.add(ModBlocks.FROST_PETAL.get());
        a.add(ModBlocks.FLAME_PETAL.get());
        return alt(a);
    }

    private static List<ItemStack> pickles() {
        List<ItemLike> a = new ArrayList<>();
        a.add(Items.APPLE);
        a.add(Items.CARROT);
        a.add(Items.POTATO);
        a.add(Items.SWEET_BERRIES);
        a.add(Items.BEETROOT);
        a.add(Items.MELON_SLICE);
        for (var b : ModBlocks.PETALS) a.add(b.get());
        a.add(ModBlocks.FROST_PETAL.get());
        a.add(ModBlocks.FLAME_PETAL.get());
        return alt(a);
    }

    private static WinterRecipe recipe(List<ItemStack> a, ItemLike b, int c, String d) {
        List<List<ItemStack>> e = new ArrayList<>();
        for (ItemStack f : a) e.add(List.of(f));
        return new WinterRecipe(e, new ItemStack(b), c, d);
    }

    private static WinterRecipe slots(List<List<ItemStack>> a, ItemLike b, int c, String d) {
        return new WinterRecipe(a, new ItemStack(b), c, d);
    }

    private static List<WinterRecipe> freezing(Level a) {
        List<WinterRecipe> b = new ArrayList<>();
        if (a == null) return b;
        RecipeManager c = a.getRecipeManager();
        RegistryAccess d = a.registryAccess();
        for (FreezingRecipe e : c.getAllRecipesFor(ModRecipes.FREEZING_TYPE.get())) {
            ItemStack[] f = e.getInput().getItems();
            if (f.length == 0) continue;
            ItemStack g = e.getResultItem(d).copy();
            if (g.isEmpty()) continue;
            List<List<ItemStack>> h = new ArrayList<>();
            h.add(List.of(f));
            b.add(new WinterRecipe(h, g, 160, null));
        }
        return b;
    }

    private static List<WinterRecipe> fermenting() {
        List<WinterRecipe> a = new ArrayList<>();
        List<ItemStack> b = petals();
        b.add(new ItemStack(ModBlocks.NECTAR.get()));
        a.add(slots(List.of(b), ModBlocks.MASH.get(), 120, "create_winter.jei.note.flavor_flower"));
        a.add(recipe(many(Items.SUGAR, 2), ModBlocks.MASH.get(), 200, "create_winter.jei.note.flavor_plain"));
        a.add(recipe(one(Items.SWEET_BERRIES), ModBlocks.MASH.get(), 200, "create_winter.jei.note.flavor_berry"));
        a.add(recipe(one(Items.APPLE), ModBlocks.MASH.get(), 200, "create_winter.jei.note.flavor_apple"));
        a.add(recipe(one(Items.POTATO), ModBlocks.MASH.get(), 200, "create_winter.jei.note.flavor_plain"));
        return a;
    }

    private static List<WinterRecipe> distilling() {
        List<WinterRecipe> a = new ArrayList<>();
        a.add(recipe(one(ModBlocks.MASH.get()), ModBlocks.VODKA_BOTTLE.get(), 160, "create_winter.jei.note.heat"));
        a.add(recipe(one(ModBlocks.MASH.get()), ModBlocks.RECTIFIED_VODKA.get(), 80, "create_winter.jei.note.coil"));
        return a;
    }

    private static List<WinterRecipe> pickling() {
        List<WinterRecipe> a = new ArrayList<>();
        a.add(slots(List.of(pickles(), one(ModBlocks.NECTAR.get())), ModBlocks.PICKLED_SNACK.get(), 200, null));
        return a;
    }

    private static List<WinterRecipe> cocktail() {
        List<WinterRecipe> a = new ArrayList<>();
        a.add(slots(List.of(one(Items.GLASS_BOTTLE), one(ModBlocks.NECTAR.get()), petals(), one(Items.ICE)), ModBlocks.ICED_TEA.get(), 0, null));
        List<ItemStack> b = alt(List.of(ModBlocks.CHILLED_VODKA.get(), ModBlocks.PREMIUM_VODKA.get()));
        a.add(slots(List.of(b, one(ModBlocks.NECTAR.get()), one(Items.ICE)), ModBlocks.COCKTAIL_AURORA.get(), 0, null));
        List<ItemStack> c = alt(List.of(ModBlocks.VODKA_BOTTLE.get(), ModBlocks.RECTIFIED_VODKA.get()));
        a.add(slots(List.of(c, one(ModBlocks.NECTAR.get()), petals()), ModBlocks.COCKTAIL_FLOWER.get(), 0, null));
        a.add(slots(List.of(one(ModBlocks.VODKA_BOTTLE.get()), one(Items.SWEET_BERRIES), one(Items.SUGAR)), ModBlocks.COCKTAIL_BERRY.get(), 0, null));
        return a;
    }

    @Override
    public void registerRecipes(IRecipeRegistration a) {
        a.addRecipes(FREEZING, freezing(Minecraft.getInstance().level));
        a.addRecipes(FERMENTING, fermenting());
        a.addRecipes(DISTILLING, distilling());
        a.addRecipes(PICKLING, pickling());
        a.addRecipes(COCKTAIL, cocktail());
        a.addIngredientInfo(ModBlocks.SNOW_MAKER_ITEM.get(), Component.translatable("create_winter.jei.info.snow_maker"));
        a.addIngredientInfo(ModBlocks.ICE_PLACER_ITEM.get(), Component.translatable("create_winter.jei.info.ice_placer"));
        a.addIngredientInfo(ModBlocks.FROST_CRYSTAL_GROWER_ITEM.get(), Component.translatable("create_winter.jei.info.frost_crystal_grower"));
        a.addIngredientInfo(ModBlocks.VODKA_BARREL_ITEM.get(), Component.translatable("create_winter.jei.info.vodka_barrel"));
        a.addIngredientInfo(ModBlocks.COLD_AIR_MAKER_ITEM.get(), Component.translatable("create_winter.jei.info.cold_air_maker"));
        a.addIngredientInfo(ModBlocks.COLD_AIR_TURBINE_ITEM.get(), Component.translatable("create_winter.jei.info.cold_air_turbine"));
        a.addIngredientInfo(ModBlocks.COLD_AIR_CHARGER_ITEM.get(), Component.translatable("create_winter.jei.info.cold_air_charger"));
        a.addIngredientInfo(ModBlocks.MODULE_AUTO_ATTACK.get(), Component.translatable("create_winter.jei.info.auto_attack_upgrade"));
        a.addIngredientInfo(ModBlocks.MODULE_INJECTION.get(), Component.translatable("create_winter.jei.info.injection_upgrade"));
        a.addIngredientInfo(ModBlocks.INSULATION_PANEL_ITEM.get(), Component.translatable("create_winter.jei.info.insulation_panel"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration a) {
        a.addRecipeCatalysts(FREEZING, ModBlocks.FREEZER_ITEM.get());
        a.addRecipeCatalysts(FERMENTING, ModBlocks.FERMENTING_BARREL_ITEM.get());
        a.addRecipeCatalysts(DISTILLING, ModBlocks.FIRE_STILL_ITEM.get());
        a.addRecipeCatalysts(PICKLING, ModBlocks.PICKLE_BARREL_ITEM.get());
        a.addRecipeCatalysts(COCKTAIL, ModBlocks.COCKTAIL_STATION_ITEM.get());
    }
}