package com.wtz.createwinter;

import com.wtz.createwinter.network.ModNetwork;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModCreativeTab;
import com.wtz.createwinter.registry.ModEffects;
import com.wtz.createwinter.registry.ModEntities;
import com.wtz.createwinter.registry.ModFluids;
import com.wtz.createwinter.registry.ModMenus;
import com.wtz.createwinter.registry.ModRecipes;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CreateWinter.MODID)
public class CreateWinter {
    public static final String MODID = "create_winter";

    public CreateWinter(FMLJavaModLoadingContext context) {
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON, WinterConfig.SPEC);
        IEventBus a = context.getModEventBus();
        ModFluids.register(a);
        ModEffects.register(a);
        ModBlocks.register(a);
        ModEntities.register(a);
        ModMenus.register(a);
        ModRecipes.register(a);
        ModCreativeTab.register(a);
        ModNetwork.register();
    }

    public static ResourceLocation asResource(String a) {
        return new ResourceLocation(MODID, a);
    }
}