package com.wtz.createwinter.client;

import com.wtz.createwinter.registry.ModBlocks;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public class ModPonderScenesExtra {
    private static BlockPos put(SceneBuilder a, SceneBuildingUtil b, int x, int y, int z, net.minecraft.world.level.block.Block c) {
        BlockPos d = b.grid().at(x, y, z);
        a.world().setBlock(d, c.defaultBlockState(), false);
        a.world().showSection(b.select().position(d), Direction.DOWN);
        return d;
    }

    private static void line(SceneBuilder a, SceneBuildingUtil b, String c, BlockPos d) {
        a.overlay().showText(90).text(c).pointAt(b.vector().topOf(d)).placeNearTarget();
        a.idle(80);
        a.addKeyframe();
    }

    private static BlockPos begin(SceneBuilder a, SceneBuildingUtil b, String c, String d, net.minecraft.world.level.block.Block e) {
        a.title(c, d);
        a.configureBasePlate(0, 0, 5);
        a.showBasePlate();
        a.idle(10);
        return put(a, b, 2, 1, 2, e);
    }

    private static BlockPos beginItem(SceneBuilder a, SceneBuildingUtil b, String c, String d) {
        a.title(c, d);
        a.configureBasePlate(0, 0, 5);
        a.showBasePlate();
        a.idle(10);
        return b.grid().at(2, 1, 2);
    }

    public static void coldAirTurbine(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "cold_air_turbine", "Cold Air Turbine", ModBlocks.COLD_AIR_TURBINE.get());
        a.idle(10);
        line(a, b, "The Cold Air Turbine consumes Cold Air and turns it into rotational power. Its three blade tiers come from Andesite, Brass and Sturdy Sheet frames.", c);
        line(a, b, "Higher blade tiers recover more stress per mB of Cold Air, with Frost, Tempered and Cryo Turbine Blades. Efficiency and minimum consumption can be tuned in the server config.", c);
    }

    public static void snowMaker(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "snow_maker", "Snow Maker", ModBlocks.SNOW_MAKER.get());
        a.idle(10);
        line(a, b, "The Snow Maker needs both Cold Air and Water. Right-click it to cycle its working width between 1, 3, 5 and 7 blocks.", c);
        line(a, b, "Right-click with an empty hand while sneaking to toggle Powder Snow. Each operation costs 5 mB Cold Air and 5 mB Water.", c);
    }

    public static void icePlacer(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "ice_placer", "Ice Paver", ModBlocks.ICE_PLACER.get());
        a.idle(10);
        line(a, b, "The Ice Paver spreads Ice over water within 6 blocks. It needs Cold Air and Water, and right-clicking cycles its width between 1, 3, 5 and 7.", c);
        line(a, b, "Each placed Ice consumes 20 mB of Cold Air and 50 mB of Water. Use it to build frozen bridges, rinks and rail beds.", c);
    }

    public static void frostCrystalGrower(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "frost_crystal_grower", "Frost Crystal Grower", ModBlocks.FROST_CRYSTAL_GROWER.get());
        a.idle(10);
        line(a, b, "Feed Snowballs, Snow or Snow Blocks into the top slot and supply Cold Air through the fluid port. Water can come from the tank, snow or the input slot.", c);
        line(a, b, "The grower spends 2 mB Cold Air and 1 mB Water per tick for 200 ticks to grow one Frost Crystal, which is used in advanced freezing and railway recipes.", c);
    }

    public static void frostLamp(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "frost_lamp", "Frost Lamp", ModBlocks.FROST_LAMP.get());
        a.idle(10);
        line(a, b, "The Frost Lamp gives cold blue light without heat. Right-click to toggle it, place it around bases and stations, or leave it off when Cold Air is scarce.", c);
    }

    public static void coldSurvival(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "cold_survival", "Cold Value and Insulation", ModBlocks.INSULATION_PANEL.get());
        a.idle(10);
        line(a, b, "In cold biomes, near Cold Air machines or evaporating Cold Air, your Cold Value rises. At 50% you are slowed, at 75% you are slowed further and take damage, and at 100% you freeze in place and take heavy damage.", c);
        line(a, b, "Stay near heat sources such as campfires, lava, torches or the Brazier to reduce Cold Value. In cold areas those heat sources will die out unless protected.", c);
        line(a, b, "Build an enclosed room from Insulation Panels to block Cold Value gain and keep heat sources alive. Ice Bricks and Frost Bricks can be used for the rest of the base, but Insulation Panels must make up most of the room's walls.", c);
    }

    public static void winterGoggles(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = beginItem(a, b, "winter_goggles", "Winter Goggles");
        a.idle(10);
        line(a, b, "Wear Winter Goggles to read Cold Value, nearby cold sources, heat sources and machine status directly on your HUD.", c);
        line(a, b, "Install the Thermal Vision Upgrade on the goggles to see heat sources and cold zones through walls.", c);
    }

    public static void flowerCultivation(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "flower_cultivation", "Flower Beds and Stands", ModBlocks.FLOWER_BED.get());
        a.idle(10);
        line(a, b, "Place a Flower Bed and right-click to plant seeds or petals. Frost and Flame Petals grow in cold and warm biomes respectively and can be harvested by hand or by a Gardener arm.", c);
        line(a, b, "Flower Stands display your flowers. Processing the petals in a Fermenting Barrel also yields Nectar, the base of all brewing.", c);
    }

    public static void bouquetWreath(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "bouquet_wreath", "Bouquets, Wreaths and Incense", ModBlocks.BOUQUET.get());
        a.idle(10);
        line(a, b, "Combine flowers into Bouquets and Wreaths for decoration and gifts. Place them in your base to add a bit of winter warmth.", c);
        line(a, b, "Place Incense and right-click to light it. Sachets can be carried to leave a pleasant scent or given to villagers as a trade item.", c);
    }

    public static void fermentingBarrel(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "fermenting_barrel", "Fermenting Barrel", ModBlocks.FERMENTING_BARREL.get());
        a.idle(10);
        line(a, b, "Right-click the Fermenting Barrel with petals, Nectar, Sugar, Potatoes, Apples or Sweet Berries. Petals ferment in 120 ticks, other ingredients in 200 ticks, and Sugar needs 2 items.", c);
        line(a, b, "The barrel produces Mash with a matching flavor: Flower, Berry, Apple or Plain. The flavor is carried into the Fire Still and into the final drink.", c);
    }

    public static void fireStill(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "fire_still", "Fire Still", ModBlocks.FIRE_STILL.get());
        a.idle(10);
        line(a, b, "Place the Fire Still above a heat source and insert Mash. It takes 160 ticks to distill, or 100 ticks over a stronger heat source such as a Blaze Burner.", c);
        line(a, b, "Install a Condenser Coil on the still to halve the time and produce Rectified Vodka instead of regular Vodka. The Mash's flavor is preserved on the bottle.", c);
    }

    public static void vodkaBarrel(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "vodka_barrel", "Vodka Barrel and Tap", ModBlocks.VODKA_BARREL.get());
        a.idle(10);
        line(a, b, "Store Vodka bottles in the Vodka Barrel to age them. Every 200 ticks all bottles gain one aging level, up to level 3, improving their warmth and trade value.", c);
        line(a, b, "Right-click with a label or flavor item to mark the barrel. Attach a Barrel Tap to pour drinks and fill glasses, mugs and cocktails directly.", c);
    }

    public static void pickleBarrel(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "pickle_barrel", "Pickle Barrel", ModBlocks.PICKLE_BARREL.get());
        a.idle(10);
        line(a, b, "Put one vegetable or flower petal together with one Nectar in the Pickle Barrel. Apples, carrots, potatoes, sweet berries, beetroots, melon slices and petals all work.", c);
        line(a, b, "After 200 ticks the barrel turns them into a Pickled Snack, a filling food that is easy to stockpile for long icefield trips.", c);
    }

    public static void cocktailStation(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "cocktail_station", "Cocktail Station", ModBlocks.COCKTAIL_STATION.get());
        a.idle(10);
        line(a, b, "The Cocktail Station mixes four recipes: Ice + Nectar + Petal + Glass Bottle gives Iced Tea; Vodka or Premium Vodka + Nectar + Ice gives Aurora Cocktail.", c);
        line(a, b, "Vodka or Rectified Vodka + Nectar + Petal gives Flower Cocktail, while Vodka + Sweet Berries + Sugar gives Berry Cocktail. Each cocktail restores Cold Value and grants a short warmth effect.", c);
    }

    public static void winterFestival(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "winter_festival", "Brazier and Fireworks", ModBlocks.BRAZIER.get());
        a.idle(10);
        line(a, b, "The Brazier is a portable heat source and also works as a firework launcher when loaded with Firework Tubes. Use a Firelighter to ignite braziers, campfires and Firework Racks.", c);
        line(a, b, "Firework Racks launch stored tubes in sequence. Molotovs spread fire on impact, which can keep you warm or burn enemies, but be careful near wooden builds.", c);
    }

    public static void winterGear(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = beginItem(a, b, "winter_gear", "Winter Gear");
        a.idle(10);
        line(a, b, "Frost Grenades burst into a cloud of Cold Air that freezes enemies and water. The Ice Pickaxe mines ice and snow faster and can carve frozen blocks.", c);
        line(a, b, "Frost Coating can be applied to gear to resist freezing. Combine these tools with the Cold Air Sprayer and exoskeleton for safe icefield exploration.", c);
    }

    public static void frostCompass(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = beginItem(a, b, "frost_compass", "Frost Compass and Ice Sled");
        a.idle(10);
        line(a, b, "The Frost Compass points toward the nearest Ice Outpost or Aurora Beacon, making it easy to find your way across the frozen plains. Right-click to switch targets.", c);
        line(a, b, "Place the Ice Sled on snow or ice and right-click to ride. It glides quickly downhill and can carry a passenger or cargo across long distances.", c);
    }

    public static void iceOutpost(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "ice_outpost", "Ice Outpost and Aurora Beacon", ModBlocks.ICE_OUTPOST.get());
        a.idle(10);
        line(a, b, "Ice Outposts generate in frozen biomes. Ring the bell or open the supply crate to receive winter materials, maps and trade offers.", c);
        line(a, b, "Place an Aurora Beacon to mark your base and protect nearby heat sources from the cold. Right-click to change its color, and link an Aurora Signal to guide travelers from far away.", c);
    }

    public static void jetLocomotive(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "jet_locomotive", "Jet Locomotive", ModBlocks.JET_LOCOMOTIVE.get());
        a.idle(10);
        line(a, b, "Assemble the Jet Locomotive with Create train tracks and a Train Station. Fill its Locomotive Tank with Cold Air or attach a Cold Air car to keep it running.", c);
        line(a, b, "Install Frost, Tempered or Cryo Nozzles to increase thrust and efficiency. The locomotive consumes Cold Air while accelerating and releases snow particles at speed.", c);
    }

    public static void coldChainRail(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "cold_chain_rail", "Cold Chain Transport", ModBlocks.COLD_CHAIN_CAR.get());
        a.idle(10);
        line(a, b, "The Cold Chain Car and Refrigerated Container keep food, Vodka and Pickled Snacks fresh during long train trips. Connect them to Cold Air to extend preservation time.", c);
        line(a, b, "Carry food in the Cold Chain Box or equip the Cold Chain Backpack module to keep your own supplies chilled on foot. The Expedition Module further extends cold resistance.", c);
    }

    public static void railwayStation(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = begin(a, b, "railway_station", "Frozen Railway Station", ModBlocks.STATION_COLD_AIR_PORT.get());
        a.idle(10);
        line(a, b, "The Station Cold Air Port refills passing trains that stop at a Train Station. Connect Cold Air pipes or a Cold Air Maker to keep the port supplied.", c);
        line(a, b, "Use the Frost Route Board to display train lines, and the Aurora Signal to light the platform and guide trains in fog or snow. Build platforms from Ice Station Platforms and Signs.", c);
        line(a, b, "Buy a Train Ticket or carry a Luggage Tag for travel. Decorate with Dining Counters and Drink Carts, and wear Train Crew Goggles to read signals and passenger counts.", c);
    }

    public static void exoAdvancedModules(SceneBuilder a, SceneBuildingUtil b) {
        BlockPos c = beginItem(a, b, "exo_advanced_modules", "Advanced Exoskeleton Modules");
        a.idle(10);
        line(a, b, "The Insulation Module slows Cold Value gain while the exoskeleton is powered. The Flask Module stores a drink in each arm and lets you drink it with a sneak right-click.", c);
        line(a, b, "The Expedition Module improves cold resistance and travel speed in frozen biomes. The Cold Chain Backpack keeps food fresh, and the Portable Tool Upgrade lets an arm carry a portable tool for automatic use.", c);
    }
}