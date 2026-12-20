package com.wtz.createwinter.registry;

import com.wtz.createwinter.CreateWinter;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTab {
    public static final DeferredRegister<CreativeModeTab> a = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateWinter.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = a.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + CreateWinter.MODID))
            .icon(() -> new ItemStack(ModBlocks.FROST_BURNER_ITEM.get()))
            .displayItems((p, o) -> {
                o.accept(ModBlocks.FROST_BURNER_ITEM.get());
                o.accept(ModBlocks.COLD_AIR_MAKER_ITEM.get());
                o.accept(ModBlocks.FREEZER_ITEM.get());
                o.accept(ModBlocks.COLD_AIR_CHARGER_ITEM.get());
                o.accept(ModBlocks.COLD_AIR_TURBINE_ITEM.get());
                o.accept(ModBlocks.SNOW_MAKER_ITEM.get());
                o.accept(ModBlocks.ICE_PLACER_ITEM.get());
                o.accept(ModBlocks.FROST_CRYSTAL_GROWER_ITEM.get());
                o.accept(ModBlocks.FROST_LAMP_ITEM.get());
                o.accept(ModBlocks.ICE_BRICKS_ITEM.get());
                o.accept(ModBlocks.INSULATION_PANEL_ITEM.get());
                o.accept(ModBlocks.FROST_BRICKS_ITEM.get());
                o.accept(ModBlocks.COLD_AIR_BUCKET.get());
                o.accept(ModBlocks.EXOSKELETON_ANDESITE.get());
                o.accept(ModBlocks.EXOSKELETON_BRASS.get());
                o.accept(ModBlocks.EXOSKELETON_STURDY.get());
                o.accept(ModBlocks.MODULE_STORAGE.get());
                o.accept(ModBlocks.MODULE_EFFICIENCY.get());
                o.accept(ModBlocks.MODULE_CAPACITY.get());
                o.accept(ModBlocks.MODULE_REINFORCE.get());
                o.accept(ModBlocks.MODULE_PUMP.get());
                o.accept(ModBlocks.MODULE_PORTABLE_TOOL.get());
                o.accept(ModBlocks.MODULE_AUTO_ATTACK.get());
                o.accept(ModBlocks.MODULE_INJECTION.get());
                o.accept(ModBlocks.MODULE_MOBILITY.get());
                o.accept(ModBlocks.MODULE_JET.get());
                o.accept(ModBlocks.MODULE_TANK.get());
                o.accept(ModBlocks.MODULE_AUTO_CHARGE.get());
                o.accept(ModBlocks.MODULE_PICKUP.get());
                o.accept(ModBlocks.MODULE_INSULATION.get());
                o.accept(ModBlocks.PORTABLE_COLD_AIR_TANK.get());
                o.accept(ModBlocks.COLD_AIR_GUN.get());
                o.accept(ModBlocks.HOVERCRAFT_ITEM.get());
                o.accept(ModBlocks.ICE_BOTTLE.get());
                o.accept(ModBlocks.FROST_CRYSTAL.get());
                o.accept(ModBlocks.FROST_TURBINE_BLADE.get());
                o.accept(ModBlocks.TEMPERED_TURBINE_BLADE.get());
                o.accept(ModBlocks.CRYO_TURBINE_BLADE.get());
                o.accept(ModBlocks.FROST_GRENADE.get());
                o.accept(ModBlocks.ICE_PICKAXE.get());
                o.accept(ModBlocks.FROST_COATING.get());
                o.accept(ModBlocks.WINTER_GOGGLES.get());
                o.accept(ModBlocks.THERMAL_VISION_UPGRADE.get());
                o.accept(ModBlocks.FLOWER_BED_ITEM.get());
                o.accept(ModBlocks.FLOWER_STAND_ITEM.get());
                o.accept(ModBlocks.BOUQUET_ITEM.get());
                o.accept(ModBlocks.WREATH_ITEM.get());
                o.accept(ModBlocks.INCENSE_ITEM.get());
                o.accept(ModBlocks.FERMENTING_BARREL_ITEM.get());
                o.accept(ModBlocks.FIRE_STILL_ITEM.get());
                o.accept(ModBlocks.VODKA_BARREL_ITEM.get());
                o.accept(ModBlocks.NECTAR.get());
                o.accept(ModBlocks.NECTAR.get());
                o.accept(ModBlocks.MASH.get());
                o.accept(ModBlocks.SACHET.get());
                o.accept(ModBlocks.FIREWORK_TUBE.get());
                o.accept(ModBlocks.MOLOTOV.get());
                o.accept(ModBlocks.VODKA_BOTTLE.get());
                o.accept(ModBlocks.CHILLED_VODKA.get());
                o.accept(ModBlocks.MODULE_FLASK.get());
                o.accept(ModBlocks.GARDENER_PART.get());
                o.accept(ModBlocks.PREMIUM_VODKA.get());
                o.accept(ModBlocks.COLD_CHAIN_BOX.get());
                o.accept(ModBlocks.BARREL_TAP_ITEM.get());
                o.accept(ModBlocks.COCKTAIL_STATION_ITEM.get());
                o.accept(ModBlocks.BRAZIER_ITEM.get());
                o.accept(ModBlocks.FIREWORK_RACK_ITEM.get());
                o.accept(ModBlocks.PICKLE_BARREL_ITEM.get());
                o.accept(ModBlocks.WINE_MUG.get());
                o.accept(ModBlocks.FIRELIGHTER.get());
                o.accept(ModBlocks.COCKTAIL_AURORA.get());
                o.accept(ModBlocks.COCKTAIL_FLOWER.get());
                o.accept(ModBlocks.COCKTAIL_BERRY.get());
                o.accept(ModBlocks.ICED_TEA.get());
                o.accept(ModBlocks.PICKLED_SNACK.get());
                o.accept(ModBlocks.CONDENSER_COIL.get());
                o.accept(ModBlocks.RECTIFIED_VODKA.get());
                o.accept(ModBlocks.FROST_PETAL.get());
                o.accept(ModBlocks.FLAME_PETAL.get());
                for (var x : ModBlocks.PETALS) o.accept(x.get());
                for (var x : ModBlocks.PETAL_BLOCK_ITEMS) o.accept(x.get());
                o.accept(ModBlocks.ICE_OUTPOST_ITEM.get());
                o.accept(ModBlocks.AURORA_BEACON_ITEM.get());
                o.accept(ModBlocks.AURORA_SIGNAL_ITEM.get());
                o.accept(ModBlocks.FROST_ROUTE_BOARD_ITEM.get());
                o.accept(ModBlocks.STATION_COLD_AIR_PORT_ITEM.get());
                o.accept(ModBlocks.JET_LOCOMOTIVE_ITEM.get());
                o.accept(ModBlocks.COLD_CHAIN_CAR_ITEM.get());
                o.accept(ModBlocks.REFRIGERATED_CONTAINER_ITEM.get());
                o.accept(ModBlocks.DINING_COUNTER_ITEM.get());
                o.accept(ModBlocks.ICE_STATION_PLATFORM_ITEM.get());
                o.accept(ModBlocks.ICE_STATION_SIGN_ITEM.get());
                o.accept(ModBlocks.DRINK_CART_ITEM.get());
                o.accept(ModBlocks.FROST_COMPASS.get());
                o.accept(ModBlocks.ICE_SLED.get());
                o.accept(ModBlocks.FROST_NOZZLE.get());
                o.accept(ModBlocks.TEMPERED_NOZZLE.get());
                o.accept(ModBlocks.CRYO_NOZZLE.get());
                o.accept(ModBlocks.LOCOMOTIVE_TANK.get());
                o.accept(ModBlocks.TRAIN_CREW_GOGGLES.get());
                o.accept(ModBlocks.MODULE_EXPEDITION.get());
                o.accept(ModBlocks.COLD_CHAIN_BACKPACK.get());
                o.accept(ModBlocks.TRAIN_TICKET.get());
                o.accept(ModBlocks.LUGGAGE_TAG.get());
            })
            .build());

    public static void register(IEventBus bus) {
        a.register(bus);
    }
}