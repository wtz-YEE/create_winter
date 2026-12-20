package com.wtz.createwinter.jei;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.recipe.AlcoholRecipes;
import com.wtz.createwinter.recipe.CocktailMixer;
import com.wtz.createwinter.util.BrittleOre;
import com.wtz.createwinter.item.MixedCocktailItem;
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
    public static final RecipeType<WinterRecipe> GRINDING = type("grinding");
    public static final RecipeType<WinterRecipe> INFUSING = type("infusing");
    public static final RecipeType<WinterRecipe> CRISPING = type("crisping");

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
                new WinterCategory(COCKTAIL, "create_winter.jei.cocktail", b, ModBlocks.COCKTAIL_STATION_ITEM.get()),
                new WinterCategory(GRINDING, "create_winter.jei.grinding", b, ModBlocks.GRAIN_MILL_ITEM.get()),
                new WinterCategory(INFUSING, "create_winter.jei.infusing", b, ModBlocks.INFUSION_JAR_ITEM.get()),
                new WinterCategory(CRISPING, "create_winter.jei.crisping", b, ModBlocks.COLD_CRISPER_ITEM.get()));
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
        a.add(recipe(one(ModBlocks.FROST_MINT.get()), ModBlocks.MASH.get(), 200, "tooltip.create_winter.vodka.flavor.mint"));
        a.add(recipe(one(Items.COCOA_BEANS), ModBlocks.MASH.get(), 200, "tooltip.create_winter.vodka.flavor.coffee"));
        a.add(recipe(one(ModBlocks.SMOKED_SPICE.get()), ModBlocks.MASH.get(), 200, "tooltip.create_winter.vodka.flavor.smoke"));
        a.add(recipe(one(Items.HONEYCOMB), ModBlocks.MASH.get(), 200, "tooltip.create_winter.vodka.flavor.honey"));
        a.add(recipe(one(ModBlocks.BARLEY_EAR.get()), ModBlocks.MASH.get(), 200, "tooltip.create_winter.vodka.flavor.malt"));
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
        for (CocktailMixer.Entry b : CocktailMixer.catalog()) {
            CocktailMixer.Spec c = b.spec();
            ItemStack d = MixedCocktailItem.create(c.color(), c.sweet(), c.sour(), c.cold(), c.heat(), c.fizz(), c.flower(), c.fruit(), c.bitter(), c.smoke(), c.alcohol(), c.grade());
            String e = c.key();
            if (e == null || e.equals("malt")) e = "sweet";
            List<List<ItemStack>> f = new ArrayList<>();
            f.add(List.of(new ItemStack(Items.GLASS_BOTTLE)));
            f.add(List.of(b.stack().copy()));
            a.add(new WinterRecipe(f, d, 0, "create_winter.jei.note.mix_" + e));
        }
        return a;
    }

    private static List<WinterRecipe> crisping() {
        List<WinterRecipe> a = new ArrayList<>();
        List<net.minecraft.world.item.Item> b = new ArrayList<>();
        b.add(Items.RAW_IRON);
        b.add(Items.RAW_COPPER);
        b.add(Items.RAW_GOLD);
        net.minecraft.world.item.Item c = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation("create", "crushed_raw_iron"));
        if (c != Items.AIR) b.add(c);
        net.minecraft.world.item.Item d = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation("create", "crushed_raw_copper"));
        if (d != Items.AIR) b.add(d);
        net.minecraft.world.item.Item e = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation("create", "crushed_raw_gold"));
        if (e != Items.AIR) b.add(e);
        net.minecraft.world.item.Item f = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation("create", "crushed_raw_zinc"));
        if (f != Items.AIR) b.add(f);
        for (net.minecraft.world.item.Item g : b) {
            ItemStack h = new ItemStack(g);
            ItemStack i = h.copy();
            BrittleOre.makeBrittle(i);
            List<List<ItemStack>> j = new ArrayList<>();
            j.add(List.of(h));
            a.add(new WinterRecipe(j, i, 0, "create_winter.jei.note.brittle"));
        }
        return a;
    }

    private static List<WinterRecipe> grinding() {
        List<WinterRecipe> a = new ArrayList<>();
        a.add(recipe(one(ModBlocks.BARLEY_EAR.get()), ModBlocks.MALT_GRAIN.get(), 100, null));
        a.add(recipe(one(Items.WHEAT), ModBlocks.GRAIN_GRIST.get(), 100, null));
        a.add(recipe(one(Items.POTATO), ModBlocks.STARCH.get(), 100, null));
        a.add(recipe(one(Items.COCOA_BEANS), ModBlocks.COCOA_SOLID.get(), 100, null));
        return a;
    }

    private static List<WinterRecipe> infusing() {
        List<WinterRecipe> a = new ArrayList<>();
        for (AlcoholRecipes.Infusion b : AlcoholRecipes.infusions()) {
            List<List<ItemStack>> c = new ArrayList<>();
            c.add(one(b.base()));
            c.add(one(b.a()));
            if (b.b() != Items.AIR) c.add(one(b.b()));
            a.add(slots(c, b.out().get(), b.time(), null));
        }
        return a;
    }

    @Override
    public void registerRecipes(IRecipeRegistration a) {
        a.addRecipes(FREEZING, freezing(Minecraft.getInstance().level));
        a.addRecipes(FERMENTING, fermenting());
        a.addRecipes(DISTILLING, distilling());
        a.addRecipes(PICKLING, pickling());
        a.addRecipes(COCKTAIL, cocktail());
        a.addRecipes(GRINDING, grinding());
        a.addRecipes(INFUSING, infusing());
        a.addRecipes(CRISPING, crisping());
        a.addIngredientInfo(ModBlocks.GRAIN_MILL_ITEM.get(), Component.translatable("create_winter.jei.info.grain_mill"));
        a.addIngredientInfo(ModBlocks.INFUSION_JAR_ITEM.get(), Component.translatable("create_winter.jei.info.infusion_jar"));
        a.addIngredientInfo(ModBlocks.COCKTAIL_STATION_ITEM.get(), Component.translatable("create_winter.jei.info.cocktail_station"));
        a.addIngredientInfo(ModBlocks.ICE_SKIFF.get(), Component.translatable("create_winter.jei.info.ice_skiff"));
        a.addIngredientInfo(ModBlocks.SNOW_CRAWLER.get(), Component.translatable("create_winter.jei.info.snow_crawler"));
        a.addIngredientInfo(ModBlocks.GLACIER_DRILL.get(), Component.translatable("create_winter.jei.info.glacier_drill"));
        a.addIngredientInfo(ModBlocks.AURORA_GLIDER.get(), Component.translatable("create_winter.jei.info.aurora_glider"));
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
        a.addIngredientInfo(ModBlocks.COLD_CRISPER_ITEM.get(), Component.translatable("create_winter.jei.info.cold_crisper"));
        a.addIngredientInfo(ModBlocks.MIXED_COCKTAIL.get(), Component.translatable("item.create_winter.mixed_cocktail.desc"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration a) {
        a.addRecipeCatalysts(FREEZING, ModBlocks.FREEZER_ITEM.get());
        a.addRecipeCatalysts(FERMENTING, ModBlocks.FERMENTING_BARREL_ITEM.get());
        a.addRecipeCatalysts(DISTILLING, ModBlocks.FIRE_STILL_ITEM.get());
        a.addRecipeCatalysts(PICKLING, ModBlocks.PICKLE_BARREL_ITEM.get());
        a.addRecipeCatalysts(COCKTAIL, ModBlocks.COCKTAIL_STATION_ITEM.get());
        a.addRecipeCatalysts(GRINDING, ModBlocks.GRAIN_MILL_ITEM.get());
        a.addRecipeCatalysts(INFUSING, ModBlocks.INFUSION_JAR_ITEM.get());
        a.addRecipeCatalysts(CRISPING, ModBlocks.COLD_CRISPER_ITEM.get());
    }
}