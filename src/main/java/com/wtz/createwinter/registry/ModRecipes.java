package com.wtz.createwinter.registry;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.recipe.FreezingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> A = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, CreateWinter.MODID);
    public static final DeferredRegister<RecipeType<?>> B = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, CreateWinter.MODID);

    public static final RegistryObject<RecipeSerializer<FreezingRecipe>> FREEZING_SERIALIZER = A.register("freezing", FreezingRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<FreezingRecipe>> FREEZING_TYPE = B.register("freezing", () -> new RecipeType<FreezingRecipe>() {
        @Override
        public String toString() {
            return "create_winter:freezing";
        }
    });

    public static void register(IEventBus a) {
        A.register(a);
        B.register(a);
    }
}