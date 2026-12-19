package com.wtz.createwinter.item;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class PetalColors {
    public static final String[] NAMES = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
    public static final int[] RGB = {0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52, 0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21};
    public static final String[] DYES = {"white_dye", "orange_dye", "magenta_dye", "light_blue_dye", "yellow_dye", "lime_dye", "pink_dye", "gray_dye", "light_gray_dye", "cyan_dye", "purple_dye", "blue_dye", "brown_dye", "green_dye", "red_dye", "black_dye"};

    public static int index(String a) {
        if (a == null) return 0;
        return switch (a) {
            case "minecraft:poppy", "minecraft:red_tulip", "minecraft:rose_bush" -> 14;
            case "minecraft:orange_tulip", "minecraft:torchflower" -> 1;
            case "minecraft:allium", "minecraft:lilac" -> 2;
            case "minecraft:blue_orchid" -> 3;
            case "minecraft:dandelion", "minecraft:sunflower" -> 4;
            case "minecraft:pink_tulip", "minecraft:peony", "minecraft:pink_petals", "minecraft:spore_blossom" -> 6;
            case "minecraft:pitcher_plant" -> 9;
            case "minecraft:cornflower" -> 11;
            case "minecraft:wither_rose" -> 15;
            default -> 0;
        };
    }

    public static Item petal(String a) {
        return ModBlocks.PETALS[index(a)].get();
    }

    public static int indexFromColor(int a) {
        for (int i = 0; i < RGB.length; i++) {
            if (RGB[i] == a) return i;
        }
        return 6;
    }

    public static int color(Item a) {
        for (int i = 0; i < NAMES.length; i++) {
            if (ModBlocks.PETALS[i].get() == a) return RGB[i];
        }
        return 0xFFFFFF;
    }

    public static int color(int a) {
        return a >= 0 && a < RGB.length ? RGB[a] : 0xFFFFFF;
    }

    public static String tone(int a) {
        if (a < 0 || a >= NAMES.length) return "";
        String b = NAMES[a];
        if (b.equals("light_blue") || b.equals("cyan") || b.equals("blue")) return "blue";
        if (b.equals("pink") || b.equals("magenta") || b.equals("red")) return "pink";
        if (b.equals("yellow") || b.equals("orange")) return "gold";
        return "";
    }

    public static int colorOf(ItemStack a) {
        return a.isEmpty() ? 0xFFFFFF : color(a.getItem());
    }

    public static String flowerOf(ItemStack a) {
        if (a.isEmpty() || !(a.getItem() instanceof net.minecraft.world.item.BlockItem b)) return "";
        return net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(a.getItem()) == null ? "" : net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(a.getItem()).toString();
    }
}