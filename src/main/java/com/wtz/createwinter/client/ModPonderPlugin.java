package com.wtz.createwinter.client;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.registry.ModBlocks;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

public class ModPonderPlugin implements PonderPlugin {
    public static final ResourceLocation FROST_TAG = new ResourceLocation(CreateWinter.MODID, "frost");

    @Override
    public String getModId() {
        return CreateWinter.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> a) {
        a.forComponents(new ResourceLocation(CreateWinter.MODID, "frost_burner"))
                .addStoryBoard("frost_burner", ModPonderScenes::frostBurner, FROST_TAG);
        a.forComponents(new ResourceLocation(CreateWinter.MODID, "cold_air_maker"))
                .addStoryBoard("cold_air_maker", ModPonderScenes::coldAirMaker, FROST_TAG);
        a.forComponents(new ResourceLocation(CreateWinter.MODID, "freezer"))
                .addStoryBoard("freezer", ModPonderScenes::freezer, FROST_TAG);
        a.forComponents(new ResourceLocation(CreateWinter.MODID, "cold_air_charger"))
                .addStoryBoard("cold_air_charger", ModPonderScenes::coldAirCharger, FROST_TAG);
        a.forComponents(
                        new ResourceLocation(CreateWinter.MODID, "exoskeleton_andesite"),
                        new ResourceLocation(CreateWinter.MODID, "exoskeleton_brass"),
                        new ResourceLocation(CreateWinter.MODID, "exoskeleton_sturdy"))
                .addStoryBoard("exoskeleton", ModPonderScenes::exoskeleton, FROST_TAG);
        a.forComponents(
                        new ResourceLocation(CreateWinter.MODID, "storage_module"),
                        new ResourceLocation(CreateWinter.MODID, "efficiency_module"),
                        new ResourceLocation(CreateWinter.MODID, "capacity_module"),
                        new ResourceLocation(CreateWinter.MODID, "reinforce_module"),
                        new ResourceLocation(CreateWinter.MODID, "portable_pump_upgrade"),
                        new ResourceLocation(CreateWinter.MODID, "mobility_upgrade"),
                        new ResourceLocation(CreateWinter.MODID, "jet_upgrade"),
                        new ResourceLocation(CreateWinter.MODID, "fluid_tank_upgrade"),
                        new ResourceLocation(CreateWinter.MODID, "auto_charge_upgrade"),
                        new ResourceLocation(CreateWinter.MODID, "pickup_upgrade"))
                .addStoryBoard("exo_modules", ModPonderScenes::exoModules, FROST_TAG);
        a.forComponents(new ResourceLocation(CreateWinter.MODID, "portable_cold_air_tank"))
                .addStoryBoard("portable_cold_air_tank", ModPonderScenes::portableTank, FROST_TAG);
        a.forComponents(new ResourceLocation(CreateWinter.MODID, "cold_air_gun"))
                .addStoryBoard("cold_air_gun", ModPonderScenes::coldAirGun, FROST_TAG);
        a.forComponents(new ResourceLocation(CreateWinter.MODID, "cold_air_hovercraft"))
                .addStoryBoard("cold_air_hovercraft", ModPonderScenes::hovercraft, FROST_TAG);
        a.forComponents(new ResourceLocation(CreateWinter.MODID, "ice_bottle"))
                .addStoryBoard("ice_bottle", ModPonderScenes::iceBottle, FROST_TAG);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> a) {
        a.registerTag("frost")
                .title("Frost Appliances")
                .description("Machines powered by snow and cold")
                .item(ModBlocks.FROST_BURNER.get(), true, true)
                .item(ModBlocks.COLD_AIR_MAKER.get(), true, true)
                .item(ModBlocks.FREEZER.get(), true, true)
                .item(ModBlocks.COLD_AIR_CHARGER.get(), true, true)
                .item(ModBlocks.EXOSKELETON_ANDESITE.get(), true, true)
                .item(ModBlocks.EXOSKELETON_BRASS.get(), true, true)
                .item(ModBlocks.EXOSKELETON_STURDY.get(), true, true)
                .addToIndex()
                .register();
    }
}