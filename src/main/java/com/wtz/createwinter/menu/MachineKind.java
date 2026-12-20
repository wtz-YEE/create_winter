package com.wtz.createwinter.menu;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

public enum MachineKind {
    FERMENTING_BARREL("fermenting_barrel", 2, () -> ModBlocks.FERMENTING_BARREL.get()),
    FROST_CRYSTAL_GROWER("frost_crystal_grower", 2, () -> ModBlocks.FROST_CRYSTAL_GROWER.get()),
    FIRE_STILL("fire_still", 3, () -> ModBlocks.FIRE_STILL.get()),
    PICKLE_BARREL("pickle_barrel", 3, () -> ModBlocks.PICKLE_BARREL.get()),
    VODKA_BARREL("vodka_barrel", 9, () -> ModBlocks.VODKA_BARREL.get()),
    COCKTAIL_STATION("cocktail_station", 7, () -> ModBlocks.COCKTAIL_STATION.get()),
    REFRIGERATED_CONTAINER("refrigerated_container", 27, () -> ModBlocks.REFRIGERATED_CONTAINER.get()),
    FLOWER_STAND("flower_stand", 4, () -> ModBlocks.FLOWER_STAND.get()),
    COLD_AIR_TURBINE("cold_air_turbine", 1, () -> ModBlocks.COLD_AIR_TURBINE.get()),
    COLD_AIR_CHARGER("cold_air_charger", 0, () -> ModBlocks.COLD_AIR_CHARGER.get()),
    COLD_AIR_MAKER("cold_air_maker", 0, () -> ModBlocks.COLD_AIR_MAKER.get()),
    STATION_COLD_AIR_PORT("station_cold_air_port", 0, () -> ModBlocks.STATION_COLD_AIR_PORT.get()),
    ICE_PLACER("ice_placer", 0, () -> ModBlocks.ICE_PLACER.get()),
    SNOW_MAKER("snow_maker", 0, () -> ModBlocks.SNOW_MAKER.get()),
    FREEZER("freezer", 0, () -> ModBlocks.FREEZER.get()),
    COLD_CRISPER("cold_crisper", 0, () -> ModBlocks.COLD_CRISPER.get()),
    FIREWORK_RACK("firework_rack", 6, () -> ModBlocks.FIREWORK_RACK.get()),
    DINING_COUNTER("dining_counter", 0, () -> ModBlocks.DINING_COUNTER.get()),
    AURORA_BEACON("aurora_beacon", 0, () -> ModBlocks.AURORA_BEACON.get()),
    FLOWER_BED("flower_bed", 3, () -> ModBlocks.FLOWER_BED.get()),
    GRAIN_MILL("grain_mill", 2, () -> ModBlocks.GRAIN_MILL.get()),
    INFUSION_JAR("infusion_jar", 4, () -> ModBlocks.INFUSION_JAR.get());

    private final String id;
    public final int slots;
    private final Supplier<Block> block;

    MachineKind(String a, int b, Supplier<Block> c) {
        id = a;
        slots = b;
        block = c;
    }

    public String id() {
        return id;
    }

    public Block block() {
        return block.get();
    }

    public ItemStack icon() {
        return new ItemStack(block.get());
    }

    public Component title() {
        return Component.translatable("block.create_winter." + id);
    }

    public static MachineKind of(Block a) {
        if (a == null) return null;
        for (MachineKind b : values()) {
            if (b.block() == a) return b;
        }
        return null;
    }
}