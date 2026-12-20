package com.wtz.createwinter.menu;

import java.util.List;

public class MachineLayout {
    public static final int WIDTH = 176;
    public static final int INV_Y = 82;

    public record Btn(int action, int x, int y, int w, int h, String key) {
    }

    public static int invY(MachineKind a) {
        return a == MachineKind.REFRIGERATED_CONTAINER || a == MachineKind.COCKTAIL_STATION ? 92 : INV_Y;
    }

    public static int height(MachineKind a) {
        return invY(a) + 83;
    }

    public static int slotX(MachineKind a, int b) {
        return switch (a) {
            case FERMENTING_BARREL -> b == 0 ? 44 : 112;
            case FIRE_STILL -> b == 0 ? 24 : b == 1 ? 62 : 126;
            case FROST_CRYSTAL_GROWER -> b == 0 ? 36 : 124;
            case PICKLE_BARREL -> b < 2 ? 36 + b * 18 : 116;
            case VODKA_BARREL -> 8 + b * 18;
            case COCKTAIL_STATION -> b == 0 ? 82 : 10 + ((b - 1) % 2) * 18;
            case REFRIGERATED_CONTAINER -> 7 + (b % 9) * 18;
            case FLOWER_STAND -> b < 3 ? 34 + b * 18 : 122;
            case COLD_AIR_TURBINE -> 36;
            case FIREWORK_RACK -> 28 + b * 20;
            case FLOWER_BED -> 52 + b * 24;
            default -> 0;
        };
    }

    public static int slotY(MachineKind a, int b) {
        return switch (a) {
            case FERMENTING_BARREL -> 32;
            case VODKA_BARREL -> 32;
            case COCKTAIL_STATION -> b == 0 ? 34 : 20 + ((b - 1) / 2) * 20;
            case COLD_AIR_TURBINE -> 34;
            case GRAIN_MILL, INFUSION_JAR -> 34;
            case FROST_CRYSTAL_GROWER, FIREWORK_RACK -> 36;
            case FIRE_STILL -> 32;
            case PICKLE_BARREL -> 40;
            case FLOWER_STAND -> 44;
            case FLOWER_BED -> 42;
            case REFRIGERATED_CONTAINER -> 24 + (b / 9) * 18;
            default -> 0;
        };
    }

    public static boolean isOutput(MachineKind a, int b) {
        return switch (a) {
            case FERMENTING_BARREL, FROST_CRYSTAL_GROWER, GRAIN_MILL -> b == 1;
            case FIRE_STILL -> b == 2;
            case PICKLE_BARREL -> b == 2;
            case FLOWER_STAND -> b == 3;
            case FLOWER_BED -> true;
            case INFUSION_JAR -> b == 3;
            default -> false;
        };
    }

    public static List<Btn> buttons(MachineKind a) {
        return switch (a) {
            case COCKTAIL_STATION -> List.of(new Btn(0, 66, 62, 56, 14, "gui.create_winter.machine.stir"));
            case FIRE_STILL -> List.of(new Btn(0, 104, 52, 64, 14, "gui.create_winter.machine.still_mode"));
            case ICE_PLACER -> List.of(new Btn(0, 108, 54, 60, 14, "gui.create_winter.machine.cycle_width"));
            case SNOW_MAKER -> List.of(new Btn(0, 78, 58, 42, 14, "gui.create_winter.machine.width_btn"), new Btn(1, 124, 58, 42, 14, "gui.create_winter.machine.mode_btn"));
            case COLD_AIR_CHARGER, STATION_COLD_AIR_PORT -> List.of(new Btn(0, 78, 50, 86, 16, "gui.create_winter.machine.charge_exo"));
            case DINING_COUNTER -> List.of(new Btn(0, 78, 50, 86, 16, "gui.create_winter.machine.dispense"));
            default -> List.of();
        };
    }
}