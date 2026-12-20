package com.wtz.createwinter.client;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.item.PetalColors;
import com.wtz.createwinter.registry.ModBlocks;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

public class ModPonderPlugin implements PonderPlugin {
    public static final ResourceLocation FROST_TAG = new ResourceLocation(CreateWinter.MODID, "frost");
    public static final ResourceLocation LIFE_TAG = new ResourceLocation(CreateWinter.MODID, "life");
    public static final ResourceLocation RAIL_TAG = new ResourceLocation(CreateWinter.MODID, "railway");

    private static ResourceLocation id(String a) {
        return new ResourceLocation(CreateWinter.MODID, a);
    }

    @Override
    public String getModId() {
        return CreateWinter.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> a) {
        a.forComponents(id("frost_burner"))
                .addStoryBoard("frost_burner", ModPonderScenes::frostBurner, FROST_TAG);
        a.forComponents(id("cold_air_maker"), id("cold_air_bucket"))
                .addStoryBoard("cold_air_maker", ModPonderScenes::coldAirMaker, FROST_TAG);
        a.forComponents(id("freezer"))
                .addStoryBoard("freezer", ModPonderScenes::freezer, FROST_TAG);
        a.forComponents(id("cold_air_charger"))
                .addStoryBoard("cold_air_charger", ModPonderScenes::coldAirCharger, FROST_TAG);
        a.forComponents(id("exoskeleton_andesite"), id("exoskeleton_brass"), id("exoskeleton_sturdy"))
                .addStoryBoard("exoskeleton", ModPonderScenes::exoskeleton, FROST_TAG);
        a.forComponents(
                        id("storage_module"),
                        id("efficiency_module"),
                        id("capacity_module"),
                        id("reinforce_module"),
                        id("portable_pump_upgrade"),
                        id("mobility_upgrade"),
                        id("jet_upgrade"),
                        id("fluid_tank_upgrade"),
                        id("auto_charge_upgrade"),
                        id("pickup_upgrade"),
                        id("portable_tool_upgrade"),
                        id("auto_attack_upgrade"),
                        id("injection_upgrade"))
                .addStoryBoard("exo_modules", ModPonderScenes::exoModules, FROST_TAG);
        a.forComponents(id("portable_cold_air_tank"))
                .addStoryBoard("portable_cold_air_tank", ModPonderScenes::portableTank, FROST_TAG);
        a.forComponents(id("cold_air_gun"))
                .addStoryBoard("cold_air_gun", ModPonderScenes::coldAirGun, FROST_TAG);
        a.forComponents(id("cold_air_hovercraft"))
                .addStoryBoard("cold_air_hovercraft", ModPonderScenes::hovercraft, FROST_TAG);
        a.forComponents(id("ice_bottle"))
                .addStoryBoard("ice_bottle", ModPonderScenes::iceBottle, FROST_TAG);

        a.forComponents(id("cold_air_turbine"), id("frost_turbine_blade"), id("tempered_turbine_blade"), id("cryo_turbine_blade"))
                .addStoryBoard("cold_air_turbine", ModPonderScenesExtra::coldAirTurbine, FROST_TAG);
        a.forComponents(id("snow_maker"))
                .addStoryBoard("snow_maker", ModPonderScenesExtra::snowMaker, FROST_TAG);
        a.forComponents(id("ice_placer"))
                .addStoryBoard("ice_placer", ModPonderScenesExtra::icePlacer, FROST_TAG);
        a.forComponents(id("frost_crystal_grower"), id("frost_crystal"))
                .addStoryBoard("frost_crystal_grower", ModPonderScenesExtra::frostCrystalGrower, FROST_TAG);
        a.forComponents(id("frost_lamp"))
                .addStoryBoard("frost_lamp", ModPonderScenesExtra::frostLamp, FROST_TAG);
        a.forComponents(id("insulation_panel"), id("ice_bricks"), id("frost_bricks"))
                .addStoryBoard("cold_survival", ModPonderScenesExtra::coldSurvival, FROST_TAG);
        a.forComponents(id("winter_goggles"), id("thermal_vision_upgrade"))
                .addStoryBoard("winter_goggles", ModPonderScenesExtra::winterGoggles, FROST_TAG);
        a.forComponents(id("insulation_module"), id("flask_upgrade"), id("expedition_module"), id("cold_chain_backpack"), id("gardener_part"))
                .addStoryBoard("exo_advanced_modules", ModPonderScenesExtra::exoAdvancedModules, FROST_TAG);

        ResourceLocation[] d = new ResourceLocation[21];
        ResourceLocation[] e = new ResourceLocation[20];
        d[0] = id("flower_bed");
        d[1] = id("flower_stand");
        d[2] = id("frost_petal");
        d[3] = id("flame_petal");
        d[4] = id("nectar");
        e[0] = id("bouquet");
        e[1] = id("wreath");
        e[2] = id("incense");
        e[3] = id("sachet");
        for (int i = 0; i < 16; i++) {
            d[5 + i] = id("petal_" + PetalColors.NAMES[i]);
            e[4 + i] = id("petal_block_" + PetalColors.NAMES[i]);
        }
        a.forComponents(d)
                .addStoryBoard("flower_cultivation", ModPonderScenesExtra::flowerCultivation, LIFE_TAG);
        a.forComponents(e)
                .addStoryBoard("bouquet_wreath", ModPonderScenesExtra::bouquetWreath, LIFE_TAG);
        a.forComponents(id("fermenting_barrel"), id("mash"))
                .addStoryBoard("fermenting_barrel", ModPonderScenesExtra::fermentingBarrel, LIFE_TAG);
        a.forComponents(id("fire_still"), id("condenser_coil"), id("rectified_vodka"))
                .addStoryBoard("fire_still", ModPonderScenesExtra::fireStill, LIFE_TAG);
        a.forComponents(id("vodka_barrel"), id("barrel_tap"), id("vodka_bottle"), id("chilled_vodka"), id("premium_vodka"))
                .addStoryBoard("vodka_barrel", ModPonderScenesExtra::vodkaBarrel, LIFE_TAG);
        a.forComponents(id("pickle_barrel"), id("pickled_snack"))
                .addStoryBoard("pickle_barrel", ModPonderScenesExtra::pickleBarrel, LIFE_TAG);
        a.forComponents(id("cocktail_station"), id("cocktail_aurora"), id("cocktail_flower"), id("cocktail_berry"), id("iced_tea"), id("wine_mug"))
                .addStoryBoard("cocktail_station", ModPonderScenesExtra::cocktailStation, LIFE_TAG);
        a.forComponents(id("brazier"), id("firework_rack"), id("firework_tube"), id("molotov"), id("firelighter"))
                .addStoryBoard("winter_festival", ModPonderScenesExtra::winterFestival, LIFE_TAG);
        a.forComponents(id("frost_grenade"), id("ice_pickaxe"), id("frost_coating"))
                .addStoryBoard("winter_gear", ModPonderScenesExtra::winterGear, LIFE_TAG);

        a.forComponents(id("frost_compass"), id("ice_sled"))
                .addStoryBoard("frost_compass", ModPonderScenesExtra::frostCompass, RAIL_TAG);
        a.forComponents(id("ice_outpost"), id("aurora_beacon"), id("aurora_signal"))
                .addStoryBoard("ice_outpost", ModPonderScenesExtra::iceOutpost, RAIL_TAG);
        a.forComponents(id("jet_locomotive"), id("frost_nozzle"), id("tempered_nozzle"), id("cryo_nozzle"), id("locomotive_tank"))
                .addStoryBoard("jet_locomotive", ModPonderScenesExtra::jetLocomotive, RAIL_TAG);
        a.forComponents(id("cold_chain_car"), id("refrigerated_container"), id("cold_chain_box"))
                .addStoryBoard("cold_chain_rail", ModPonderScenesExtra::coldChainRail, RAIL_TAG);
        a.forComponents(id("station_cold_air_port"), id("frost_route_board"), id("ice_station_platform"), id("ice_station_sign"), id("train_ticket"), id("luggage_tag"), id("dining_counter"), id("drink_cart"), id("train_crew_goggles"))
                .addStoryBoard("railway_station", ModPonderScenesExtra::railwayStation, RAIL_TAG);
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
                .item(ModBlocks.COLD_AIR_TURBINE.get(), true, true)
                .item(ModBlocks.SNOW_MAKER.get(), true, true)
                .item(ModBlocks.ICE_PLACER.get(), true, true)
                .item(ModBlocks.FROST_CRYSTAL_GROWER.get(), true, true)
                .item(ModBlocks.FROST_LAMP.get(), true, true)
                .item(ModBlocks.INSULATION_PANEL.get(), true, true)
                .item(ModBlocks.EXOSKELETON_ANDESITE.get(), true, true)
                .item(ModBlocks.EXOSKELETON_BRASS.get(), true, true)
                .item(ModBlocks.EXOSKELETON_STURDY.get(), true, true)
                .item(ModBlocks.WINTER_GOGGLES.get(), true, true)
                .addToIndex()
                .register();
        a.registerTag("life")
                .title("Winter Life")
                .description("Flowers, brewing, festivals and warm drinks")
                .item(ModBlocks.FLOWER_BED.get(), true, true)
                .item(ModBlocks.FLOWER_STAND.get(), true, true)
                .item(ModBlocks.FERMENTING_BARREL.get(), true, true)
                .item(ModBlocks.FIRE_STILL.get(), true, true)
                .item(ModBlocks.VODKA_BARREL.get(), true, true)
                .item(ModBlocks.BARREL_TAP.get(), true, true)
                .item(ModBlocks.PICKLE_BARREL.get(), true, true)
                .item(ModBlocks.COCKTAIL_STATION.get(), true, true)
                .item(ModBlocks.BRAZIER.get(), true, true)
                .item(ModBlocks.FIREWORK_RACK.get(), true, true)
                .addToIndex()
                .register();
        a.registerTag("railway")
                .title("Frozen Railway")
                .description("Jet locomotives, stations, cold chain and icefield exploration")
                .item(ModBlocks.JET_LOCOMOTIVE.get(), true, true)
                .item(ModBlocks.COLD_CHAIN_CAR.get(), true, true)
                .item(ModBlocks.REFRIGERATED_CONTAINER.get(), true, true)
                .item(ModBlocks.STATION_COLD_AIR_PORT.get(), true, true)
                .item(ModBlocks.FROST_ROUTE_BOARD.get(), true, true)
                .item(ModBlocks.AURORA_BEACON.get(), true, true)
                .item(ModBlocks.ICE_OUTPOST.get(), true, true)
                .item(ModBlocks.FROST_COMPASS.get(), true, true)
                .item(ModBlocks.ICE_SLED.get(), true, true)
                .addToIndex()
                .register();
    }
}