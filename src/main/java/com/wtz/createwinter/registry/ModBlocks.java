package com.wtz.createwinter.registry;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.block.BouquetBlock;
import com.wtz.createwinter.block.BouquetBlockEntity;
import com.wtz.createwinter.block.ColdAirLiquidBlock;
import com.wtz.createwinter.block.ColdAirChargerBlock;
import com.wtz.createwinter.block.ColdAirChargerBlockEntity;
import com.wtz.createwinter.block.ColdAirMakerBlock;
import com.wtz.createwinter.block.ColdAirMakerBlockEntity;
import com.wtz.createwinter.block.ColdAirTurbineBlock;
import com.wtz.createwinter.block.ColdAirTurbineBlockEntity;
import com.wtz.createwinter.block.ColdCrisperBlock;
import com.wtz.createwinter.block.ColdCrisperBlockEntity;
import com.wtz.createwinter.block.FreezerBlock;
import com.wtz.createwinter.block.FreezerBlockEntity;
import com.wtz.createwinter.block.FermentingBarrelBlock;
import com.wtz.createwinter.block.FermentingBarrelBlockEntity;
import com.wtz.createwinter.block.FireStillBlock;
import com.wtz.createwinter.block.FireStillBlockEntity;
import com.wtz.createwinter.block.FlowerBedBlock;
import com.wtz.createwinter.block.FlowerBedBlockEntity;
import com.wtz.createwinter.block.FlowerStandBlock;
import com.wtz.createwinter.block.FlowerStandBlockEntity;
import com.wtz.createwinter.block.FrostBurnerBlock;
import com.wtz.createwinter.block.FrostBurnerBlockEntity;
import com.wtz.createwinter.block.FrostCrystalGrowerBlock;
import com.wtz.createwinter.block.FrostCrystalGrowerBlockEntity;
import com.wtz.createwinter.block.FrostLampBlock;
import com.wtz.createwinter.block.IcePlacerBlock;
import com.wtz.createwinter.block.IcePlacerBlockEntity;
import com.wtz.createwinter.block.IncenseBlock;
import com.wtz.createwinter.block.IncenseBlockEntity;
import com.wtz.createwinter.block.SnowMakerBlock;
import com.wtz.createwinter.block.SnowMakerBlockEntity;
import com.wtz.createwinter.block.VodkaBarrelBlock;
import com.wtz.createwinter.block.VodkaBarrelBlockEntity;
import com.wtz.createwinter.item.BouquetItem;
import com.wtz.createwinter.item.ColdChainBoxItem;
import com.wtz.createwinter.item.FireworkTubeItem;
import com.wtz.createwinter.item.MolotovItem;
import com.wtz.createwinter.item.SachetItem;
import com.wtz.createwinter.item.VodkaBottleItem;
import com.wtz.createwinter.item.WreathItem;
import com.wtz.createwinter.item.ColdAirGunItem;
import com.wtz.createwinter.item.ExoModuleItem;
import com.wtz.createwinter.item.ExoTier;
import com.wtz.createwinter.item.ExoskeletonItem;
import com.wtz.createwinter.item.FrostCoatingItem;
import com.wtz.createwinter.item.FrostGrenadeItem;
import com.wtz.createwinter.item.GoggleUpgradeItem;
import com.wtz.createwinter.item.WinterGogglesItem;
import com.wtz.createwinter.item.FrostTurbineBladeItem;
import com.wtz.createwinter.item.HovercraftItem;
import com.wtz.createwinter.item.IceBottleItem;
import com.wtz.createwinter.item.IcePickaxeItem;
import com.wtz.createwinter.item.PortableColdAirTankItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> a = DeferredRegister.create(ForgeRegistries.BLOCKS, CreateWinter.MODID);
    public static final DeferredRegister<Item> b = DeferredRegister.create(ForgeRegistries.ITEMS, CreateWinter.MODID);
    public static final DeferredRegister<BlockEntityType<?>> c = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CreateWinter.MODID);

    public static final RegistryObject<Block> FROST_BURNER = a.register("frost_burner", () -> new FrostBurnerBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(3.5f)
            .sound(SoundType.METAL)
            .lightLevel(s -> s.getValue(FrostBurnerBlock.HEAT_LEVEL) != BlazeBurnerBlock.HeatLevel.NONE ? 7 : 0)));

    public static final RegistryObject<Item> FROST_BURNER_ITEM = b.register("frost_burner", () -> new BlockItem(FROST_BURNER.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<FrostBurnerBlockEntity>> FROST_BURNER_ENTITY = c.register("frost_burner",
            () -> BlockEntityType.Builder.of(FrostBurnerBlockEntity::new, FROST_BURNER.get()).build(null));

    public static final RegistryObject<Block> COLD_AIR_MAKER = a.register("cold_air_maker", () -> new ColdAirMakerBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(3.0f)
            .sound(SoundType.METAL)
            .noOcclusion()));

    public static final RegistryObject<Item> COLD_AIR_MAKER_ITEM = b.register("cold_air_maker", () -> new BlockItem(COLD_AIR_MAKER.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<ColdAirMakerBlockEntity>> COLD_AIR_MAKER_ENTITY = c.register("cold_air_maker",
            () -> BlockEntityType.Builder.of(ColdAirMakerBlockEntity::new, COLD_AIR_MAKER.get()).build(null));

    public static final RegistryObject<Block> FREEZER = a.register("freezer", () -> new FreezerBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(3.5f)
            .sound(SoundType.METAL)
            .noOcclusion()));

    public static final RegistryObject<Item> FREEZER_ITEM = b.register("freezer", () -> new BlockItem(FREEZER.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<FreezerBlockEntity>> FREEZER_ENTITY = c.register("freezer",
            () -> BlockEntityType.Builder.of(FreezerBlockEntity::new, FREEZER.get()).build(null));

    public static final RegistryObject<Block> COLD_CRISPER = a.register("cold_crisper", () -> new ColdCrisperBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(3.5f)
            .sound(SoundType.METAL)
            .noOcclusion()));

    public static final RegistryObject<Item> COLD_CRISPER_ITEM = b.register("cold_crisper", () -> new BlockItem(COLD_CRISPER.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<ColdCrisperBlockEntity>> COLD_CRISPER_ENTITY = c.register("cold_crisper",
            () -> BlockEntityType.Builder.of(ColdCrisperBlockEntity::new, COLD_CRISPER.get()).build(null));

    public static final RegistryObject<Block> COLD_AIR_CHARGER = a.register("cold_air_charger", () -> new ColdAirChargerBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(3.0f)
            .sound(SoundType.METAL)
            .noOcclusion()));

    public static final RegistryObject<Item> COLD_AIR_CHARGER_ITEM = b.register("cold_air_charger", () -> new BlockItem(COLD_AIR_CHARGER.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<ColdAirChargerBlockEntity>> COLD_AIR_CHARGER_ENTITY = c.register("cold_air_charger",
            () -> BlockEntityType.Builder.of(ColdAirChargerBlockEntity::new, COLD_AIR_CHARGER.get()).build(null));

    public static final RegistryObject<Block> COLD_AIR_TURBINE = a.register("cold_air_turbine", () -> new ColdAirTurbineBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(3.5f)
            .sound(SoundType.METAL)
            .noOcclusion()));

    public static final RegistryObject<Item> COLD_AIR_TURBINE_ITEM = b.register("cold_air_turbine", () -> new BlockItem(COLD_AIR_TURBINE.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<ColdAirTurbineBlockEntity>> COLD_AIR_TURBINE_ENTITY = c.register("cold_air_turbine",
            () -> BlockEntityType.Builder.of(ColdAirTurbineBlockEntity::new, COLD_AIR_TURBINE.get()).build(null));

    public static final RegistryObject<Block> SNOW_MAKER = a.register("snow_maker", () -> new SnowMakerBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.SNOW)
            .strength(3.0f)
            .sound(SoundType.METAL)
            .noOcclusion()));

    public static final RegistryObject<Item> SNOW_MAKER_ITEM = b.register("snow_maker", () -> new BlockItem(SNOW_MAKER.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<SnowMakerBlockEntity>> SNOW_MAKER_ENTITY = c.register("snow_maker",
            () -> BlockEntityType.Builder.of(SnowMakerBlockEntity::new, SNOW_MAKER.get()).build(null));

    public static final RegistryObject<Block> ICE_PLACER = a.register("ice_placer", () -> new IcePlacerBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(3.0f)
            .sound(SoundType.METAL)
            .noOcclusion()));

    public static final RegistryObject<Item> ICE_PLACER_ITEM = b.register("ice_placer", () -> new BlockItem(ICE_PLACER.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<IcePlacerBlockEntity>> ICE_PLACER_ENTITY = c.register("ice_placer",
            () -> BlockEntityType.Builder.of(IcePlacerBlockEntity::new, ICE_PLACER.get()).build(null));

    public static final RegistryObject<Block> FROST_CRYSTAL_GROWER = a.register("frost_crystal_grower", () -> new FrostCrystalGrowerBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(3.0f)
            .sound(SoundType.GLASS)
            .noOcclusion()));

    public static final RegistryObject<Item> FROST_CRYSTAL_GROWER_ITEM = b.register("frost_crystal_grower", () -> new BlockItem(FROST_CRYSTAL_GROWER.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<FrostCrystalGrowerBlockEntity>> FROST_CRYSTAL_GROWER_ENTITY = c.register("frost_crystal_grower",
            () -> BlockEntityType.Builder.of(FrostCrystalGrowerBlockEntity::new, FROST_CRYSTAL_GROWER.get()).build(null));

    public static final RegistryObject<Block> FROST_LAMP = a.register("frost_lamp", () -> new FrostLampBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(2.0f)
            .sound(SoundType.GLASS)
            .lightLevel(s -> s.getValue(FrostLampBlock.LIT) ? 14 : 3)));

    public static final RegistryObject<Item> FROST_LAMP_ITEM = b.register("frost_lamp", () -> new BlockItem(FROST_LAMP.get(), new Item.Properties()));

    public static final RegistryObject<Block> ICE_BRICKS = a.register("ice_bricks", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(2.0f)
            .sound(SoundType.GLASS)));

    public static final RegistryObject<Item> ICE_BRICKS_ITEM = b.register("ice_bricks", () -> new BlockItem(ICE_BRICKS.get(), new Item.Properties()));

    public static final RegistryObject<Block> INSULATION_PANEL = a.register("insulation_panel", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.SNOW)
            .strength(2.5f)
            .sound(SoundType.GLASS)));

    public static final RegistryObject<Item> INSULATION_PANEL_ITEM = b.register("insulation_panel", () -> new BlockItem(INSULATION_PANEL.get(), new Item.Properties()));

    public static final RegistryObject<Block> FROST_BRICKS = a.register("frost_bricks", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(2.5f)
            .sound(SoundType.STONE)));

    public static final RegistryObject<Item> FROST_BRICKS_ITEM = b.register("frost_bricks", () -> new BlockItem(FROST_BRICKS.get(), new Item.Properties()));

    public static final RegistryObject<Item> EXOSKELETON_ANDESITE = b.register("exoskeleton_andesite", () -> new ExoskeletonItem(ExoTier.ANDESITE, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> EXOSKELETON_BRASS = b.register("exoskeleton_brass", () -> new ExoskeletonItem(ExoTier.BRASS, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> EXOSKELETON_STURDY = b.register("exoskeleton_sturdy", () -> new ExoskeletonItem(ExoTier.STURDY, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> MODULE_STORAGE = b.register("storage_module", () -> new ExoModuleItem(ExoModuleItem.ModuleType.STORAGE, new Item.Properties()));
    public static final RegistryObject<Item> MODULE_EFFICIENCY = b.register("efficiency_module", () -> new ExoModuleItem(ExoModuleItem.ModuleType.EFFICIENCY, new Item.Properties()));
    public static final RegistryObject<Item> MODULE_CAPACITY = b.register("capacity_module", () -> new ExoModuleItem(ExoModuleItem.ModuleType.CAPACITY, new Item.Properties()));
    public static final RegistryObject<Item> MODULE_REINFORCE = b.register("reinforce_module", () -> new ExoModuleItem(ExoModuleItem.ModuleType.REINFORCE, new Item.Properties()));
    public static final RegistryObject<Item> MODULE_PUMP = b.register("portable_pump_upgrade", () -> new ExoModuleItem(ExoModuleItem.ModuleType.PUMP, new Item.Properties()));
    public static final RegistryObject<Item> MODULE_MOBILITY = b.register("mobility_upgrade", () -> new ExoModuleItem(ExoModuleItem.ModuleType.MOBILITY, new Item.Properties()));
    public static final RegistryObject<Item> MODULE_JET = b.register("jet_upgrade", () -> new ExoModuleItem(ExoModuleItem.ModuleType.JET, new Item.Properties()));
    public static final RegistryObject<Item> MODULE_TANK = b.register("fluid_tank_upgrade", () -> new ExoModuleItem(ExoModuleItem.ModuleType.FLUID_TANK, new Item.Properties()));
    public static final RegistryObject<Item> MODULE_AUTO_CHARGE = b.register("auto_charge_upgrade", () -> new ExoModuleItem(ExoModuleItem.ModuleType.AUTO_CHARGE, new Item.Properties()));
    public static final RegistryObject<Item> MODULE_PICKUP = b.register("pickup_upgrade", () -> new ExoModuleItem(ExoModuleItem.ModuleType.PICKUP, new Item.Properties()));
    public static final RegistryObject<Item> MODULE_INSULATION = b.register("insulation_module", () -> new ExoModuleItem(ExoModuleItem.ModuleType.INSULATION, new Item.Properties()));
    public static final RegistryObject<Item> MODULE_PORTABLE_TOOL = b.register("portable_tool_upgrade", () -> new ExoModuleItem(ExoModuleItem.ModuleType.PORTABLE_TOOL, new Item.Properties()));
    public static final RegistryObject<Item> MODULE_AUTO_ATTACK = b.register("auto_attack_upgrade", () -> new ExoModuleItem(ExoModuleItem.ModuleType.AUTO_ATTACK, new Item.Properties()));
    public static final RegistryObject<Item> MODULE_INJECTION = b.register("injection_upgrade", () -> new ExoModuleItem(ExoModuleItem.ModuleType.INJECTION, new Item.Properties()));

    public static final RegistryObject<Item> PORTABLE_COLD_AIR_TANK = b.register("portable_cold_air_tank", () -> new PortableColdAirTankItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> COLD_AIR_GUN = b.register("cold_air_gun", () -> new ColdAirGunItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> HOVERCRAFT_ITEM = b.register("cold_air_hovercraft", () -> new HovercraftItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ICE_BOTTLE = b.register("ice_bottle", () -> new IceBottleItem(new Item.Properties()));
    public static final RegistryObject<Item> ICE_CUP = b.register("ice_cup", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> FROST_CRYSTAL = b.register("frost_crystal", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FROST_TURBINE_BLADE = b.register("frost_turbine_blade", () -> new FrostTurbineBladeItem(1, new Item.Properties()));
    public static final RegistryObject<Item> TEMPERED_TURBINE_BLADE = b.register("tempered_turbine_blade", () -> new FrostTurbineBladeItem(2, new Item.Properties()));
    public static final RegistryObject<Item> CRYO_TURBINE_BLADE = b.register("cryo_turbine_blade", () -> new FrostTurbineBladeItem(3, new Item.Properties()));
    public static final RegistryObject<Item> FROST_GRENADE = b.register("frost_grenade", () -> new FrostGrenadeItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> ICE_PICKAXE = b.register("ice_pickaxe", () -> new IcePickaxeItem(new Item.Properties()));
    public static final RegistryObject<Item> FROST_COATING = b.register("frost_coating", () -> new FrostCoatingItem(new Item.Properties()));
    public static final RegistryObject<Item> WINTER_GOGGLES = b.register("winter_goggles", () -> new WinterGogglesItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> THERMAL_VISION_UPGRADE = b.register("thermal_vision_upgrade", () -> new GoggleUpgradeItem(GoggleUpgradeItem.UpgradeType.THERMAL, new Item.Properties()));

    public static final RegistryObject<Block> FLOWER_BED = a.register("flower_bed", () -> new FlowerBedBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.PLANT)
            .strength(0.8f)
            .sound(SoundType.GRASS)
            .noOcclusion()));
    public static final RegistryObject<Item> FLOWER_BED_ITEM = b.register("flower_bed", () -> new BlockItem(FLOWER_BED.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<FlowerBedBlockEntity>> FLOWER_BED_ENTITY = c.register("flower_bed",
            () -> BlockEntityType.Builder.of(FlowerBedBlockEntity::new, FLOWER_BED.get()).build(null));

    public static final RegistryObject<Block> FLOWER_STAND = a.register("flower_stand", () -> new FlowerStandBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(1.0f)
            .sound(SoundType.WOOD)
            .noOcclusion()));
    public static final RegistryObject<Item> FLOWER_STAND_ITEM = b.register("flower_stand", () -> new BlockItem(FLOWER_STAND.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<FlowerStandBlockEntity>> FLOWER_STAND_ENTITY = c.register("flower_stand",
            () -> BlockEntityType.Builder.of(FlowerStandBlockEntity::new, FLOWER_STAND.get()).build(null));

    public static final RegistryObject<Block> BOUQUET = a.register("bouquet", () -> new BouquetBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.PLANT)
            .strength(0.5f)
            .sound(SoundType.GRASS)
            .noOcclusion()));
    public static final RegistryObject<Item> BOUQUET_ITEM = b.register("bouquet", () -> new BouquetItem(BOUQUET.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<BouquetBlockEntity>> BOUQUET_ENTITY = c.register("bouquet",
            () -> BlockEntityType.Builder.of(BouquetBlockEntity::new, BOUQUET.get()).build(null));

    public static final RegistryObject<Block> WREATH = a.register("wreath", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.PLANT)
            .strength(0.6f)
            .sound(SoundType.GRASS)));
    public static final RegistryObject<Item> WREATH_ITEM = b.register("wreath", () -> new WreathItem(WREATH.get(), new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Block> INCENSE = a.register("incense", () -> new IncenseBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(0.6f)
            .sound(SoundType.WOOD)
            .lightLevel(s -> s.getValue(IncenseBlock.LIT) ? 10 : 0)
            .noOcclusion()));
    public static final RegistryObject<Item> INCENSE_ITEM = b.register("incense", () -> new BlockItem(INCENSE.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<IncenseBlockEntity>> INCENSE_ENTITY = c.register("incense",
            () -> BlockEntityType.Builder.of(IncenseBlockEntity::new, INCENSE.get()).build(null));

    public static final RegistryObject<Block> FERMENTING_BARREL = a.register("fermenting_barrel", () -> new FermentingBarrelBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(2.0f)
            .sound(SoundType.WOOD)));
    public static final RegistryObject<Item> FERMENTING_BARREL_ITEM = b.register("fermenting_barrel", () -> new BlockItem(FERMENTING_BARREL.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<FermentingBarrelBlockEntity>> FERMENTING_BARREL_ENTITY = c.register("fermenting_barrel",
            () -> BlockEntityType.Builder.of(FermentingBarrelBlockEntity::new, FERMENTING_BARREL.get()).build(null));

    public static final RegistryObject<Block> FIRE_STILL = a.register("fire_still", () -> new FireStillBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(3.0f)
            .sound(SoundType.METAL)));
    public static final RegistryObject<Item> FIRE_STILL_ITEM = b.register("fire_still", () -> new BlockItem(FIRE_STILL.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<FireStillBlockEntity>> FIRE_STILL_ENTITY = c.register("fire_still",
            () -> BlockEntityType.Builder.of(FireStillBlockEntity::new, FIRE_STILL.get()).build(null));

    public static final RegistryObject<Block> VODKA_BARREL = a.register("vodka_barrel", () -> new VodkaBarrelBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(2.0f)
            .sound(SoundType.WOOD)));
    public static final RegistryObject<Item> VODKA_BARREL_ITEM = b.register("vodka_barrel", () -> new BlockItem(VODKA_BARREL.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<VodkaBarrelBlockEntity>> VODKA_BARREL_ENTITY = c.register("vodka_barrel",
            () -> BlockEntityType.Builder.of(VodkaBarrelBlockEntity::new, VODKA_BARREL.get()).build(null));

    public static final RegistryObject<Item> NECTAR = b.register("nectar", () -> new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(2).saturationMod(0.3f).build())));
    public static final RegistryObject<Item> MASH = b.register("mash", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SACHET = b.register("sachet", () -> new SachetItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> FIREWORK_TUBE = b.register("firework_tube", () -> new FireworkTubeItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> MOLOTOV = b.register("molotov", () -> new MolotovItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> VODKA_BOTTLE = b.register("vodka_bottle", () -> new VodkaBottleItem(VodkaBottleItem.NORMAL, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> CHILLED_VODKA = b.register("chilled_vodka", () -> new VodkaBottleItem(VodkaBottleItem.CHILLED, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> PREMIUM_VODKA = b.register("premium_vodka", () -> new VodkaBottleItem(VodkaBottleItem.PREMIUM, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> MODULE_FLASK = b.register("flask_upgrade", () -> new ExoModuleItem(ExoModuleItem.ModuleType.FLASK, new Item.Properties()));
    public static final RegistryObject<Item> GARDENER_PART = b.register("gardener_part", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> COLD_CHAIN_BOX = b.register("cold_chain_box", () -> new ColdChainBoxItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Block> BARREL_TAP = a.register("barrel_tap", () -> new com.wtz.createwinter.block.BarrelTapBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(1.2f)
            .sound(SoundType.METAL)
            .noOcclusion()));
    public static final RegistryObject<Item> BARREL_TAP_ITEM = b.register("barrel_tap", () -> new BlockItem(BARREL_TAP.get(), new Item.Properties()));

    public static final RegistryObject<Block> COCKTAIL_STATION = a.register("cocktail_station", () -> new com.wtz.createwinter.block.CocktailStationBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(2.5f)
            .sound(SoundType.METAL)));
    public static final RegistryObject<Item> COCKTAIL_STATION_ITEM = b.register("cocktail_station", () -> new BlockItem(COCKTAIL_STATION.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.wtz.createwinter.block.CocktailStationBlockEntity>> COCKTAIL_STATION_ENTITY = c.register("cocktail_station",
            () -> BlockEntityType.Builder.of(com.wtz.createwinter.block.CocktailStationBlockEntity::new, COCKTAIL_STATION.get()).build(null));

    public static final RegistryObject<Block> BRAZIER = a.register("brazier", () -> new com.wtz.createwinter.block.BrazierBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(2.0f)
            .sound(SoundType.METAL)
            .lightLevel(s -> s.getValue(com.wtz.createwinter.block.BrazierBlock.LIT) ? 14 : 0)
            .noOcclusion()));
    public static final RegistryObject<Item> BRAZIER_ITEM = b.register("brazier", () -> new BlockItem(BRAZIER.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.wtz.createwinter.block.BrazierBlockEntity>> BRAZIER_ENTITY = c.register("brazier",
            () -> BlockEntityType.Builder.of(com.wtz.createwinter.block.BrazierBlockEntity::new, BRAZIER.get()).build(null));

    public static final RegistryObject<Block> FIREWORK_RACK = a.register("firework_rack", () -> new com.wtz.createwinter.block.FireworkRackBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(1.5f)
            .sound(SoundType.WOOD)));
    public static final RegistryObject<Item> FIREWORK_RACK_ITEM = b.register("firework_rack", () -> new BlockItem(FIREWORK_RACK.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.wtz.createwinter.block.FireworkRackBlockEntity>> FIREWORK_RACK_ENTITY = c.register("firework_rack",
            () -> BlockEntityType.Builder.of(com.wtz.createwinter.block.FireworkRackBlockEntity::new, FIREWORK_RACK.get()).build(null));

    public static final RegistryObject<Block> PICKLE_BARREL = a.register("pickle_barrel", () -> new com.wtz.createwinter.block.PickleBarrelBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(2.0f)
            .sound(SoundType.WOOD)));
    public static final RegistryObject<Item> PICKLE_BARREL_ITEM = b.register("pickle_barrel", () -> new BlockItem(PICKLE_BARREL.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.wtz.createwinter.block.PickleBarrelBlockEntity>> PICKLE_BARREL_ENTITY = c.register("pickle_barrel",
            () -> BlockEntityType.Builder.of(com.wtz.createwinter.block.PickleBarrelBlockEntity::new, PICKLE_BARREL.get()).build(null));

    public static final RegistryObject<Item> WINE_MUG = b.register("wine_mug", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.MUG, 0, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> FIRELIGHTER = b.register("firelighter", () -> new com.wtz.createwinter.item.FirelighterItem(new Item.Properties().stacksTo(1).durability(64)));
    public static final RegistryObject<Item> COCKTAIL_AURORA = b.register("cocktail_aurora", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.COCKTAIL, 0, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> COCKTAIL_FLOWER = b.register("cocktail_flower", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.COCKTAIL, 1, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> COCKTAIL_BERRY = b.register("cocktail_berry", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.COCKTAIL, 2, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> ICED_TEA = b.register("iced_tea", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.TEA, 0, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> PICKLED_SNACK = b.register("pickled_snack", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.SNACK, 0, new Item.Properties().stacksTo(16).food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(5).saturationMod(0.6f).build())));
    public static final RegistryObject<Item> CONDENSER_COIL = b.register("condenser_coil", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RECTIFIED_VODKA = b.register("rectified_vodka", () -> new com.wtz.createwinter.item.VodkaBottleItem(com.wtz.createwinter.item.VodkaBottleItem.RECTIFIED, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> MIXED_COCKTAIL = b.register("mixed_cocktail", () -> new com.wtz.createwinter.item.MixedCocktailItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> FROST_PETAL = b.register("frost_petal", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FLAME_PETAL = b.register("flame_petal", () -> new Item(new Item.Properties()));

    public static final String[] PETAL_NAMES = com.wtz.createwinter.item.PetalColors.NAMES;
    public static final RegistryObject<Item>[] PETALS = new RegistryObject[16];
    public static final RegistryObject<Block>[] PETAL_BLOCKS = new RegistryObject[16];
    public static final RegistryObject<Item>[] PETAL_BLOCK_ITEMS = new RegistryObject[16];

    static {
        for (int i = 0; i < 16; i++) {
            final int k = i;
            final String n = PETAL_NAMES[i];
            PETALS[i] = b.register("petal_" + n, () -> new Item(new Item.Properties()));
            PETAL_BLOCKS[i] = a.register("petal_block_" + n, () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .strength(0.6f)
                    .sound(SoundType.GRASS)));
            PETAL_BLOCK_ITEMS[i] = b.register("petal_block_" + n, () -> new BlockItem(PETAL_BLOCKS[k].get(), new Item.Properties()));
        }
    }

    public static final RegistryObject<ColdAirLiquidBlock> COLD_AIR_BLOCK = a.register("cold_air", () -> new ColdAirLiquidBlock(ModFluids.COLD_AIR.get(), BlockBehaviour.Properties.of()
            .mapColor(MapColor.SNOW)
            .replaceable()
            .noCollission()
            .strength(100.0f)
            .pushReaction(PushReaction.DESTROY)
            .noLootTable()
            .liquid()
            .sound(SoundType.EMPTY)));

    public static final RegistryObject<Item> COLD_AIR_BUCKET = b.register("cold_air_bucket", () -> new BucketItem(ModFluids.COLD_AIR, new Item.Properties()
            .craftRemainder(Items.BUCKET)
            .stacksTo(1)));

    public static final RegistryObject<Block> ICE_OUTPOST = a.register("ice_outpost", () -> new com.wtz.createwinter.block.IceOutpostBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(3.5f)
            .sound(SoundType.METAL)
            .noOcclusion()));
    public static final RegistryObject<Item> ICE_OUTPOST_ITEM = b.register("ice_outpost", () -> new BlockItem(ICE_OUTPOST.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.wtz.createwinter.block.IceOutpostBlockEntity>> ICE_OUTPOST_ENTITY = c.register("ice_outpost",
            () -> BlockEntityType.Builder.of(com.wtz.createwinter.block.IceOutpostBlockEntity::new, ICE_OUTPOST.get()).build(null));

    public static final RegistryObject<Block> AURORA_BEACON = a.register("aurora_beacon", () -> new com.wtz.createwinter.block.AuroraBeaconBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(3.0f)
            .sound(SoundType.GLASS)
            .lightLevel(s -> s.getValue(com.wtz.createwinter.block.AuroraBeaconBlock.LIT) ? (s.getValue(com.wtz.createwinter.block.AuroraBeaconBlock.TIER) > 0 ? 15 : 11) : 4)
            .noOcclusion()));
    public static final RegistryObject<Item> AURORA_BEACON_ITEM = b.register("aurora_beacon", () -> new BlockItem(AURORA_BEACON.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.wtz.createwinter.block.AuroraBeaconBlockEntity>> AURORA_BEACON_ENTITY = c.register("aurora_beacon",
            () -> BlockEntityType.Builder.of(com.wtz.createwinter.block.AuroraBeaconBlockEntity::new, AURORA_BEACON.get()).build(null));

    public static final RegistryObject<Block> AURORA_SIGNAL = a.register("aurora_signal", () -> new com.wtz.createwinter.block.AuroraSignalBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(2.0f)
            .sound(SoundType.GLASS)
            .lightLevel(s -> s.getValue(com.wtz.createwinter.block.AuroraSignalBlock.LIT) ? 12 : 0)
            .noOcclusion()));
    public static final RegistryObject<Item> AURORA_SIGNAL_ITEM = b.register("aurora_signal", () -> new BlockItem(AURORA_SIGNAL.get(), new Item.Properties()));

    public static final RegistryObject<Block> FROST_ROUTE_BOARD = a.register("frost_route_board", () -> new com.wtz.createwinter.block.FrostRouteBoardBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(2.0f)
            .sound(SoundType.WOOD)));
    public static final RegistryObject<Item> FROST_ROUTE_BOARD_ITEM = b.register("frost_route_board", () -> new BlockItem(FROST_ROUTE_BOARD.get(), new Item.Properties()));

    public static final RegistryObject<Block> STATION_COLD_AIR_PORT = a.register("station_cold_air_port", () -> new com.wtz.createwinter.block.StationColdAirPortBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(3.0f)
            .sound(SoundType.METAL)
            .noOcclusion()));
    public static final RegistryObject<Item> STATION_COLD_AIR_PORT_ITEM = b.register("station_cold_air_port", () -> new BlockItem(STATION_COLD_AIR_PORT.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.wtz.createwinter.block.StationColdAirPortBlockEntity>> STATION_COLD_AIR_PORT_ENTITY = c.register("station_cold_air_port",
            () -> BlockEntityType.Builder.of(com.wtz.createwinter.block.StationColdAirPortBlockEntity::new, STATION_COLD_AIR_PORT.get()).build(null));

    public static final RegistryObject<Block> JET_LOCOMOTIVE = a.register("jet_locomotive", () -> new com.wtz.createwinter.block.JetLocomotiveBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(3.0f)
            .sound(SoundType.METAL)));
    public static final RegistryObject<Item> JET_LOCOMOTIVE_ITEM = b.register("jet_locomotive", () -> new BlockItem(JET_LOCOMOTIVE.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.wtz.createwinter.block.JetLocomotiveBlockEntity>> JET_LOCOMOTIVE_ENTITY = c.register("jet_locomotive",
            () -> BlockEntityType.Builder.of(com.wtz.createwinter.block.JetLocomotiveBlockEntity::new, JET_LOCOMOTIVE.get()).build(null));

    public static final RegistryObject<Block> COLD_CHAIN_CAR = a.register("cold_chain_car", () -> new com.wtz.createwinter.block.ColdChainCarBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(3.0f)
            .sound(SoundType.METAL)));
    public static final RegistryObject<Item> COLD_CHAIN_CAR_ITEM = b.register("cold_chain_car", () -> new BlockItem(COLD_CHAIN_CAR.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.wtz.createwinter.block.ColdChainCarBlockEntity>> COLD_CHAIN_CAR_ENTITY = c.register("cold_chain_car",
            () -> BlockEntityType.Builder.of(com.wtz.createwinter.block.ColdChainCarBlockEntity::new, COLD_CHAIN_CAR.get()).build(null));

    public static final RegistryObject<Block> REFRIGERATED_CONTAINER = a.register("refrigerated_container", () -> new com.wtz.createwinter.block.RefrigeratedContainerBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(3.0f)
            .sound(SoundType.METAL)));
    public static final RegistryObject<Item> REFRIGERATED_CONTAINER_ITEM = b.register("refrigerated_container", () -> new BlockItem(REFRIGERATED_CONTAINER.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.wtz.createwinter.block.RefrigeratedContainerBlockEntity>> REFRIGERATED_CONTAINER_ENTITY = c.register("refrigerated_container",
            () -> BlockEntityType.Builder.of(com.wtz.createwinter.block.RefrigeratedContainerBlockEntity::new, REFRIGERATED_CONTAINER.get()).build(null));

    public static final RegistryObject<Block> DINING_COUNTER = a.register("dining_counter", () -> new com.wtz.createwinter.block.DiningCounterBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(2.0f)
            .sound(SoundType.WOOD)));
    public static final RegistryObject<Item> DINING_COUNTER_ITEM = b.register("dining_counter", () -> new BlockItem(DINING_COUNTER.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.wtz.createwinter.block.DiningCounterBlockEntity>> DINING_COUNTER_ENTITY = c.register("dining_counter",
            () -> BlockEntityType.Builder.of(com.wtz.createwinter.block.DiningCounterBlockEntity::new, DINING_COUNTER.get()).build(null));

    public static final RegistryObject<Block> ICE_STATION_PLATFORM = a.register("ice_station_platform", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(2.0f)
            .sound(SoundType.STONE)));
    public static final RegistryObject<Item> ICE_STATION_PLATFORM_ITEM = b.register("ice_station_platform", () -> new BlockItem(ICE_STATION_PLATFORM.get(), new Item.Properties()));

    public static final RegistryObject<Block> ICE_STATION_SIGN = a.register("ice_station_sign", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .strength(1.5f)
            .sound(SoundType.WOOD)));
    public static final RegistryObject<Item> ICE_STATION_SIGN_ITEM = b.register("ice_station_sign", () -> new BlockItem(ICE_STATION_SIGN.get(), new Item.Properties()));

    public static final RegistryObject<Block> DRINK_CART = a.register("drink_cart", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(1.5f)
            .sound(SoundType.WOOD)));
    public static final RegistryObject<Item> DRINK_CART_ITEM = b.register("drink_cart", () -> new BlockItem(DRINK_CART.get(), new Item.Properties()));

    public static final RegistryObject<Item> FROST_COMPASS = b.register("frost_compass", () -> new com.wtz.createwinter.item.FrostCompassItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ICE_SLED = b.register("ice_sled", () -> new com.wtz.createwinter.item.IceSledItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> FROST_NOZZLE = b.register("frost_nozzle", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> TEMPERED_NOZZLE = b.register("tempered_nozzle", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CRYO_NOZZLE = b.register("cryo_nozzle", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> LOCOMOTIVE_TANK = b.register("locomotive_tank", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> TRAIN_CREW_GOGGLES = b.register("train_crew_goggles", () -> new com.wtz.createwinter.item.TrainCrewGogglesItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> MODULE_EXPEDITION = b.register("expedition_module", () -> new ExoModuleItem(ExoModuleItem.ModuleType.EXPEDITION, new Item.Properties()));
    public static final RegistryObject<Item> COLD_CHAIN_BACKPACK = b.register("cold_chain_backpack", () -> new ExoModuleItem(ExoModuleItem.ModuleType.COLD_CHAIN, new Item.Properties()));
    public static final RegistryObject<Item> TRAIN_TICKET = b.register("train_ticket", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Block> GRAIN_MILL = a.register("grain_mill", () -> new com.wtz.createwinter.block.GrainMillBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(2.5f)
            .sound(SoundType.WOOD)
            .noOcclusion()));
    public static final RegistryObject<Item> GRAIN_MILL_ITEM = b.register("grain_mill", () -> new BlockItem(GRAIN_MILL.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.wtz.createwinter.block.GrainMillBlockEntity>> GRAIN_MILL_ENTITY = c.register("grain_mill",
            () -> BlockEntityType.Builder.of(com.wtz.createwinter.block.GrainMillBlockEntity::new, GRAIN_MILL.get()).build(null));

    public static final RegistryObject<Block> INFUSION_JAR = a.register("infusion_jar", () -> new com.wtz.createwinter.block.InfusionJarBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(2.5f)
            .sound(SoundType.GLASS)
            .noOcclusion()));
    public static final RegistryObject<Item> INFUSION_JAR_ITEM = b.register("infusion_jar", () -> new BlockItem(INFUSION_JAR.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<com.wtz.createwinter.block.InfusionJarBlockEntity>> INFUSION_JAR_ENTITY = c.register("infusion_jar",
            () -> BlockEntityType.Builder.of(com.wtz.createwinter.block.InfusionJarBlockEntity::new, INFUSION_JAR.get()).build(null));

    public static final RegistryObject<Item> BARLEY_EAR = b.register("barley_ear", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> MALT_GRAIN = b.register("malt_grain", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GRAIN_GRIST = b.register("grain_grist", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> STARCH = b.register("starch", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> COCOA_SOLID = b.register("cocoa_solid", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SUGAR_SYRUP = b.register("sugar_syrup", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FLAVOR_EXTRACT = b.register("flavor_extract", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BARREL_STAVE = b.register("barrel_stave", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> IRON_HOOP = b.register("iron_hoop", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FROST_ALLOY_PLATE = b.register("frost_alloy_plate", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> INSULATED_FABRIC = b.register("insulated_fabric", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GLACIER_CORE = b.register("glacier_core", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ICE_BATTERY = b.register("ice_battery", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> FROST_MINT = b.register("frost_mint", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SMOKED_SPICE = b.register("smoked_spice", () -> new Item(new Item.Properties()));

    private static RegistryObject<Item> alcohol(String a, Item.Properties c) {
        return b.register(a, () -> new com.wtz.createwinter.item.SpecialAlcoholItem(a, c));
    }

    public static final RegistryObject<Item> WHEAT_BEER = alcohol("wheat_beer", new Item.Properties().stacksTo(16));
    public static final RegistryObject<Item> HONEY_MEAD = alcohol("honey_mead", new Item.Properties().stacksTo(16));
    public static final RegistryObject<Item> BERRY_WINE = alcohol("berry_wine", new Item.Properties().stacksTo(16));
    public static final RegistryObject<Item> APPLE_CIDER = alcohol("apple_cider", new Item.Properties().stacksTo(16));
    public static final RegistryObject<Item> MINT_LIQUEUR = alcohol("mint_liqueur", new Item.Properties().stacksTo(16));
    public static final RegistryObject<Item> COFFEE_LIQUEUR = alcohol("coffee_liqueur", new Item.Properties().stacksTo(16));
    public static final RegistryObject<Item> SPICED_RUM = alcohol("spiced_rum", new Item.Properties().stacksTo(16));
    public static final RegistryObject<Item> GLACIER_GIN = alcohol("glacier_gin", new Item.Properties().stacksTo(16));
    public static final RegistryObject<Item> SMOKY_WHISKY = alcohol("smoky_whisky", new Item.Properties().stacksTo(16));
    public static final RegistryObject<Item> AURORA_CHAMPAGNE = alcohol("aurora_champagne", new Item.Properties().stacksTo(16));
    public static final RegistryObject<Item> SNOW_PLUM_WINE = alcohol("snow_plum_wine", new Item.Properties().stacksTo(16));
    public static final RegistryObject<Item> EMBER_BRANDY = alcohol("ember_brandy", new Item.Properties().stacksTo(16));

    public static final RegistryObject<Item> COCKTAIL_POLAR = b.register("cocktail_polar", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.COCKTAIL, 3, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> COCKTAIL_EMBER = b.register("cocktail_ember", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.COCKTAIL, 4, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> COCKTAIL_HONEYDEW = b.register("cocktail_honeydew", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.COCKTAIL, 5, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> COCKTAIL_MINT = b.register("cocktail_mint", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.COCKTAIL, 6, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> COCKTAIL_MIDNIGHT = b.register("cocktail_midnight", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.COCKTAIL, 7, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> COCKTAIL_BERRY_FIZZ = b.register("cocktail_berry_fizz", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.COCKTAIL, 8, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> COCKTAIL_ORCHARD = b.register("cocktail_orchard", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.COCKTAIL, 9, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> COCKTAIL_GLACIER = b.register("cocktail_glacier", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.COCKTAIL, 10, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> COCKTAIL_ROYAL = b.register("cocktail_royal", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.COCKTAIL, 11, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> COCKTAIL_SMOKE = b.register("cocktail_smoke", () -> new com.wtz.createwinter.item.WinterDrinkItem(com.wtz.createwinter.item.WinterDrinkItem.COCKTAIL, 12, new Item.Properties().stacksTo(8)));

    public static final RegistryObject<Item> ICE_SKIFF = b.register("ice_skiff", () -> new com.wtz.createwinter.item.WinterVehicleItem(com.wtz.createwinter.registry.ModEntities.ICE_SKIFF, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SNOW_CRAWLER = b.register("snow_crawler", () -> new com.wtz.createwinter.item.WinterVehicleItem(com.wtz.createwinter.registry.ModEntities.SNOW_CRAWLER, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> GLACIER_DRILL = b.register("glacier_drill", () -> new com.wtz.createwinter.item.WinterVehicleItem(com.wtz.createwinter.registry.ModEntities.GLACIER_DRILL, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> AURORA_GLIDER = b.register("aurora_glider", () -> new com.wtz.createwinter.item.WinterVehicleItem(com.wtz.createwinter.registry.ModEntities.AURORA_GLIDER, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> LUGGAGE_TAG = b.register("luggage_tag", () -> new Item(new Item.Properties()));

    public static void register(IEventBus bus) {
        a.register(bus);
        b.register(bus);
        c.register(bus);
    }
}