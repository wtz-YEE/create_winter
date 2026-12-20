package com.wtz.createwinter.client;

import com.wtz.createwinter.registry.ModBlocks;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class ModPonderScenes {
    public static void frostBurner(SceneBuilder a, SceneBuildingUtil b) {
        a.title("frost_burner", "Frost Blaze Cryo Chamber");
        a.configureBasePlate(0, 0, 5);
        a.showBasePlate();
        a.idle(10);

        BlockPos c = b.grid().at(2, 1, 2);
        a.world().showSection(b.select().position(c), Direction.DOWN);
        a.idle(20);
        a.overlay().showText(80).text("A Frost Blaze Cryo Chamber spreads cold around itself while it is fueled.").pointAt(b.vector().topOf(c)).placeNearTarget();
        a.idle(70);
        a.addKeyframe();

        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).rightClick().withItem(new ItemStack(Items.SNOWBALL));
        a.idle(10);
        a.overlay().showText(80).text("Right-click it with Snowballs, Snow or Snow Blocks to feed the Frost Blaze. Each Snow Block burns much longer.").pointAt(b.vector().topOf(c)).placeNearTarget();
        a.idle(70);
        a.addKeyframe();

        BlockPos d = b.grid().at(1, 1, 2);
        BlockPos e = b.grid().at(3, 1, 2);
        BlockPos f = b.grid().at(2, 1, 1);
        a.world().setBlock(d, Blocks.WATER.defaultBlockState(), false);
        a.world().setBlock(e, Blocks.WATER.defaultBlockState(), false);
        a.world().setBlock(f, Blocks.WATER.defaultBlockState(), false);
        a.idle(15);
        a.overlay().showText(80).text("Nearby water freezes into ice ...").pointAt(b.vector().topOf(d)).placeNearTarget();
        a.idle(45);
        a.world().setBlock(d, Blocks.ICE.defaultBlockState(), true);
        a.world().setBlock(e, Blocks.ICE.defaultBlockState(), true);
        a.world().setBlock(f, Blocks.ICE.defaultBlockState(), true);
        a.idle(20);
        a.addKeyframe();

        a.overlay().showText(90).text("... flames go out, and creatures standing in the cold are frozen and slowed down. More fuel raises the cold stage and extends the range.").pointAt(b.vector().topOf(c)).placeNearTarget();
        a.idle(80);
    }

    public static void coldAirMaker(SceneBuilder a, SceneBuildingUtil b) {
        a.title("cold_air_maker", "Cold Air Maker");
        a.configureBasePlate(0, 0, 5);
        a.showBasePlate();
        a.idle(10);

        BlockPos c = b.grid().at(2, 1, 2);
        BlockPos d = b.grid().at(2, 2, 2);
        a.world().showSection(b.select().fromTo(c, d), Direction.DOWN);
        a.idle(20);
        a.overlay().showText(90).text("The Cold Air Maker must sit above an active Frost Blaze Cryo Chamber and receive rotational power from its side gear or along its shaft.").pointAt(b.vector().of(2.5, 2.5, 2.5)).placeNearTarget();
        a.idle(80);
        a.addKeyframe();

        a.overlay().showText(90).text("While powered, it turns the cold below into Cold Air and stores up to 1000 mB inside.").pointAt(b.vector().of(2.5, 2.5, 2.5)).placeNearTarget();
        a.idle(80);
        a.addKeyframe();

        a.overlay().showControls(b.vector().of(2.5, 3.25, 2.5), Pointing.DOWN, 50).rightClick().withItem(new ItemStack(Items.BUCKET));
        a.idle(10);
        a.overlay().showText(90).text("Use a bucket or connect a fluid pump to extract the Cold Air from the side.").pointAt(b.vector().of(2.5, 3.25, 2.5)).placeNearTarget();
        a.idle(80);
    }

    public static void freezer(SceneBuilder a, SceneBuildingUtil b) {
        a.title("freezer", "Freezer");
        a.configureBasePlate(0, 0, 5);
        a.showBasePlate();
        a.idle(10);

        BlockPos c = b.grid().at(2, 1, 2);
        a.world().showSection(b.select().position(c), Direction.DOWN);
        a.idle(20);
        a.overlay().showText(90).text("The Freezer receives rotational power from a cogwheel on its side, and consumes Cold Air while working.").pointAt(b.vector().topOf(c)).placeNearTarget();
        a.idle(80);
        a.addKeyframe();

        a.overlay().showText(90).text("Each craft uses 100 mB of Cold Air and takes 2 seconds at full speed. Connect a fluid pump to supply it.").pointAt(b.vector().topOf(c)).placeNearTarget();
        a.idle(80);
        a.addKeyframe();

        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).rightClick().withItem(new ItemStack(Items.ICE));
        a.idle(10);
        a.overlay().showText(90).text("Right-click with an item to insert it, then right-click again to take the frozen result. Try Ice into Packed Ice, or Water Bucket into Ice.").pointAt(b.vector().topOf(c)).placeNearTarget();
        a.idle(80);
    }

    public static void coldAirCharger(SceneBuilder a, SceneBuildingUtil b) {
        a.title("cold_air_charger", "Cold Air Refill Station");
        a.configureBasePlate(0, 0, 5);
        a.showBasePlate();
        a.idle(10);

        BlockPos c = b.grid().at(2, 1, 2);
        a.world().showSection(b.select().position(c), Direction.DOWN);
        a.idle(20);
        a.overlay().showText(80).text("The Cold Air Refill Station stores up to 1000 mB of Cold Air and accepts it from fluid pumps.").pointAt(b.vector().topOf(c)).placeNearTarget();
        a.idle(70);
        a.addKeyframe();

        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).rightClick().withItem(new ItemStack(ModBlocks.COLD_AIR_BUCKET.get()));
        a.idle(10);
        a.overlay().showText(90).text("Right-click it with a Cold Air Bucket, an empty bucket, or a worn Winter Exoskeleton to transfer Cold Air.").pointAt(b.vector().topOf(c)).placeNearTarget();
        a.idle(80);
        a.addKeyframe();

        a.overlay().showText(80).text("With the Auto Charge Upgrade installed, an exoskeleton pulls up to 100 mB per second from nearby stations.").pointAt(b.vector().topOf(c)).placeNearTarget();
        a.idle(70);
    }

    public static void exoskeleton(SceneBuilder a, SceneBuildingUtil b) {
        a.title("exoskeleton", "Winter Exoskeleton");
        a.configureBasePlate(0, 0, 5);
        a.showBasePlate();
        a.idle(10);

        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).withItem(new ItemStack(ModBlocks.EXOSKELETON_ANDESITE.get()));
        a.idle(10);
        a.overlay().showText(90).text("Winter Exoskeletons come in Andesite, Brass and Sturdy Sheet tiers with 2, 4 and 8 mechanical arms.").pointAt(b.vector().of(2.5, 2.25, 2.5)).placeNearTarget();
        a.idle(80);
        a.addKeyframe();

        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).withItem(new ItemStack(ModBlocks.MODULE_STORAGE.get()));
        a.idle(10);
        a.overlay().showText(100).text("Wear it as chest armor and press V to open the panel. Give each arm a tool, wrench, spout, sticker or cold air gun, and install modules in the module slots.").pointAt(b.vector().of(2.5, 2.25, 2.5)).placeNearTarget();
        a.idle(90);
        a.addKeyframe();

        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).withItem(new ItemStack(ModBlocks.COLD_AIR_GUN.get()));
        a.idle(10);
        a.overlay().showText(100).text("Aim at a block with an empty hand: the arms use matching tools automatically. Press Q to switch between arms when several can act.").pointAt(b.vector().of(2.5, 2.25, 2.5)).placeNearTarget();
        a.idle(90);
        a.addKeyframe();

        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).withItem(new ItemStack(ModBlocks.PORTABLE_COLD_AIR_TANK.get()));
        a.idle(10);
        a.overlay().showText(90).text("The exoskeleton consumes Cold Air while powered: 1, 4 or 8 mB per second. Refill it at a Cold Air Refill Station or with a Portable Cold Air Tank.").pointAt(b.vector().of(2.5, 2.25, 2.5)).placeNearTarget();
        a.idle(80);
    }

    public static void exoModules(SceneBuilder a, SceneBuildingUtil b) {
        a.title("exo_modules", "Exoskeleton Modules and Upgrades");
        a.configureBasePlate(0, 0, 5);
        a.showBasePlate();
        a.idle(10);

        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).withItem(new ItemStack(ModBlocks.MODULE_STORAGE.get()));
        a.idle(10);
        a.overlay().showText(100).text("Storage adds 9 slots, Efficiency cuts Cold Air use by 20%, Capacity adds 500 mB and Reinforcement adds armor and toughness.").pointAt(b.vector().of(2.5, 2.25, 2.5)).placeNearTarget();
        a.idle(90);
        a.addKeyframe();

        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).withItem(new ItemStack(ModBlocks.MODULE_PUMP.get()));
        a.idle(10);
        a.overlay().showText(100).text("Portable Pump lets an arm holding a Create Spout store fluid and move it to or from containers. Mobility boosts speed, and with a Create Sticker in an arm it climbs walls and ceilings.").pointAt(b.vector().of(2.5, 2.25, 2.5)).placeNearTarget();
        a.idle(90);
        a.addKeyframe();

        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).withItem(new ItemStack(ModBlocks.MODULE_JET.get()));
        a.idle(10);
        a.overlay().showText(100).text("Jet boosts you upward while holding Jump in the air. Fluid Tank adds 1000 mB to each arm, Auto Charge pulls Cold Air from nearby stations, and Pickup gathers dropped items. Auto Attack lets arms use weapons on nearby enemies, with bows and crossbows drawing arrows from Storage; Injection consumes 100 mB from a selected potion-filled Spout to grant the effect for 60 seconds.").pointAt(b.vector().of(2.5, 2.25, 2.5)).placeNearTarget();
        a.idle(90);
    }

    public static void portableTank(SceneBuilder a, SceneBuildingUtil b) {
        a.title("portable_cold_air_tank", "Portable Cold Air Tank");
        a.configureBasePlate(0, 0, 5);
        a.showBasePlate();
        a.idle(10);
        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).rightClick().withItem(new ItemStack(ModBlocks.PORTABLE_COLD_AIR_TANK.get()));
        a.idle(10);
        a.overlay().showText(90).text("The Portable Cold Air Tank holds up to 8000 mB. Right-click a fluid container to fill it, or sneak-right-click while wearing an exoskeleton to refill it.").pointAt(b.vector().of(2.5, 2.25, 2.5)).placeNearTarget();
        a.idle(80);
    }

    public static void coldAirGun(SceneBuilder a, SceneBuildingUtil b) {
        a.title("cold_air_gun", "Cold Air Sprayer");
        a.configureBasePlate(0, 0, 5);
        a.showBasePlate();
        a.idle(10);
        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).rightClick().withItem(new ItemStack(ModBlocks.COLD_AIR_GUN.get()));
        a.idle(10);
        a.overlay().showText(100).text("Right-click to spray Cold Air, freezing entities, water and lava. It can also be equipped in a mechanical arm slot and used automatically with an empty hand.").pointAt(b.vector().of(2.5, 2.25, 2.5)).placeNearTarget();
        a.idle(90);
    }

    public static void hovercraft(SceneBuilder a, SceneBuildingUtil b) {
        a.title("cold_air_hovercraft", "Cold Air Hovercraft");
        a.configureBasePlate(0, 0, 5);
        a.showBasePlate();
        a.idle(10);
        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).rightClick().withItem(new ItemStack(ModBlocks.HOVERCRAFT_ITEM.get()));
        a.idle(10);
        a.overlay().showText(100).text("Place the Hovercraft and fill it with Cold Air. While it has Cold Air, it moves much faster and climbs up 1-block obstacles.").pointAt(b.vector().of(2.5, 2.25, 2.5)).placeNearTarget();
        a.idle(90);
    }

    public static void iceBottle(SceneBuilder a, SceneBuildingUtil b) {
        a.title("ice_bottle", "Ice Bottle");
        a.configureBasePlate(0, 0, 5);
        a.showBasePlate();
        a.idle(10);
        a.overlay().showControls(b.vector().of(2.5, 2.25, 2.5), Pointing.DOWN, 50).rightClick().withItem(new ItemStack(ModBlocks.ICE_BOTTLE.get()));
        a.idle(10);
        a.overlay().showText(90).text("Crafted from Ice, the Ice Bottle works like a glass bottle for water and can be drunk, but it is destroyed after use.").pointAt(b.vector().of(2.5, 2.25, 2.5)).placeNearTarget();
        a.idle(80);
    }
}