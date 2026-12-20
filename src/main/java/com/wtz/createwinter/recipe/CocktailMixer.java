package com.wtz.createwinter.recipe;

import com.wtz.createwinter.item.PetalColors;
import com.wtz.createwinter.item.SpecialAlcoholItem;
import com.wtz.createwinter.item.VodkaBottleItem;
import com.wtz.createwinter.item.WinterDrinkItem;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public final class CocktailMixer {
    public record Spec(int color, int sweet, int sour, int cold, int heat, int fizz, int flower, int fruit, int bitter, int smoke, int alcohol, int grade, String key) {
        public int total() {
            return sweet + sour + cold + heat + fizz + flower + fruit + bitter + smoke;
        }
    }

    public record Entry(ItemStack stack, Spec spec) {
    }

    private CocktailMixer() {
    }

    private static Spec spec(int a, int b, int c, int d, int e, int f, int g, int h, int i, int j, int k, int l, String m) {
        return new Spec(a, b, c, d, e, f, g, h, i, j, k, l, m);
    }

    public static boolean isBase(ItemStack a) {
        if (a.isEmpty()) return false;
        Item b = a.getItem();
        if (b == Items.GLASS_BOTTLE || b == ModBlocks.ICE_BOTTLE.get() || b == ModBlocks.ICE_CUP.get() || b == ModBlocks.WINE_MUG.get()) return true;
        if (b instanceof VodkaBottleItem || b instanceof SpecialAlcoholItem) return true;
        if (b == ModBlocks.RECTIFIED_VODKA.get() || b == ModBlocks.CHILLED_VODKA.get() || b == ModBlocks.PREMIUM_VODKA.get()) return true;
        if (b instanceof WinterDrinkItem w) return w.getMode() == WinterDrinkItem.COCKTAIL || w.getMode() == WinterDrinkItem.TEA || w.getMode() == WinterDrinkItem.MUG;
        return b == ModBlocks.MIXED_COCKTAIL.get();
    }

    public static int baseGrade(ItemStack a) {
        if (a.isEmpty()) return 0;
        Item b = a.getItem();
        if (b instanceof VodkaBottleItem v) return Math.min(3, v.getGrade());
        if (b instanceof SpecialAlcoholItem) return SpecialAlcoholItem.getAged(a);
        if (b == ModBlocks.RECTIFIED_VODKA.get()) return 3;
        if (b == ModBlocks.PREMIUM_VODKA.get()) return 2;
        if (b == ModBlocks.CHILLED_VODKA.get()) return 1;
        if (b instanceof WinterDrinkItem w) {
            if (w.getMode() == WinterDrinkItem.MUG && a.hasTag() && a.getTag().getBoolean("MugFilled")) return Math.min(3, a.getTag().getInt("MugGrade"));
            return w.getMode() == WinterDrinkItem.COCKTAIL ? 1 : 0;
        }
        return 0;
    }

    public static int baseColor(ItemStack a) {
        if (a.isEmpty()) return 0xE8F4FF;
        Item b = a.getItem();
        if (b == Items.GLASS_BOTTLE) return 0xE8F4FF;
        if (b == ModBlocks.ICE_BOTTLE.get()) return 0xBFEFFF;
        if (b == ModBlocks.ICE_CUP.get()) return 0xD8F4FF;
        if (b == ModBlocks.WINE_MUG.get()) return 0xF0D9A0;
        if (b == ModBlocks.VODKA_BOTTLE.get()) return 0xEAF6FF;
        if (b == ModBlocks.CHILLED_VODKA.get()) return 0x9FE8FF;
        if (b == ModBlocks.PREMIUM_VODKA.get()) return 0xFFE28A;
        if (b == ModBlocks.RECTIFIED_VODKA.get()) return 0xD6F5FF;
        if (b instanceof SpecialAlcoholItem s) {
            return switch (s.getDrinkId()) {
                case "wheat_beer" -> 0xF2C14E;
                case "honey_mead" -> 0xF7B733;
                case "berry_wine" -> 0x9B2D5B;
                case "apple_cider" -> 0xE0A030;
                case "mint_liqueur" -> 0x7FE0C4;
                case "coffee_liqueur" -> 0x6B4226;
                case "spiced_rum" -> 0xD9532B;
                case "glacier_gin" -> 0x7FD4F0;
                case "smoky_whisky" -> 0x8A6A52;
                case "aurora_champagne" -> 0xFFD36E;
                case "snow_plum_wine" -> 0xC44A6E;
                case "ember_brandy" -> 0xB5481E;
                default -> 0xE8C37A;
            };
        }
        if (b instanceof WinterDrinkItem w && w.getMode() == WinterDrinkItem.COCKTAIL) {
            int[] c = {0x7FD8FF, 0xFF9AB8, 0xC94C6E, 0x8FDFFF, 0xFF6A3D, 0xFFC84A, 0x7FE0C4, 0x5A3A2E, 0xD64E7A, 0xF2B24A, 0x6FD0E8, 0xFFE08A, 0xB36A3E};
            return c[Math.max(0, Math.min(c.length - 1, w.getKind()))];
        }
        if (b instanceof WinterDrinkItem w && w.getMode() == WinterDrinkItem.TEA) return 0xD6E8A8;
        if (b == ModBlocks.MIXED_COCKTAIL.get()) return a.hasTag() ? a.getTag().getInt("MixColor") : 0xFFD27A;
        return 0xE8F4FF;
    }

    public static Spec alcoholSpec(ItemStack a) {
        if (a.isEmpty()) return null;
        Item b = a.getItem();
        if (b == ModBlocks.RECTIFIED_VODKA.get()) return spec(0xD6F5FF, 0, 0, 1, 0, 0, 0, 0, 0, 0, 1, 3, "alcohol");
        if (b instanceof VodkaBottleItem v) {
            int g = Math.min(3, v.getGrade());
            return spec(baseColor(a), 0, 0, b == ModBlocks.CHILLED_VODKA.get() ? 1 : 0, 0, 0, 0, 0, 0, 0, 1, g, "alcohol");
        }
        if (b instanceof SpecialAlcoholItem s) return spec(baseColor(a), 1, 0, s.getDrinkId().contains("glacier") || s.getDrinkId().contains("mint") ? 1 : 0, s.getDrinkId().contains("spiced") || s.getDrinkId().contains("ember") || s.getDrinkId().contains("whisky") ? 1 : 0, 0, 0, 1, s.getDrinkId().contains("coffee") || s.getDrinkId().contains("smoky") ? 1 : 0, s.getDrinkId().contains("smoky") ? 1 : 0, 1, SpecialAlcoholItem.getAged(a), "alcohol");
        if (b instanceof WinterDrinkItem w && (w.getMode() == WinterDrinkItem.COCKTAIL || w.getMode() == WinterDrinkItem.TEA)) return spec(baseColor(a), 1, 0, w.getKind() == 3 || w.getKind() == 6 || w.getKind() == 10 ? 1 : 0, w.getKind() == 4 || w.getKind() == 12 ? 1 : 0, 0, w.getKind() == 1 ? 1 : 0, w.getKind() == 2 || w.getKind() == 8 || w.getKind() == 9 ? 1 : 0, 0, 0, 1, 1, "alcohol");
        return null;
    }

    public static Spec spec(ItemStack a) {
        if (a.isEmpty()) return null;
        Spec al = alcoholSpec(a);
        if (al != null) return al;
        Item b = a.getItem();
        if (b == Items.SUGAR) return spec(0xFFF6E0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "sweet");
        if (b == Items.SWEET_BERRIES) return spec(0xC2185B, 1, 1, 0, 0, 0, 0, 2, 0, 0, 0, 0, "fruit");
        if (b == Items.APPLE) return spec(0xE6C34A, 1, 1, 0, 0, 0, 0, 2, 0, 0, 0, 0, "fruit");
        if (b == Items.HONEYCOMB) return spec(0xF5B93B, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "sweet");
        if (b == Items.HONEY_BOTTLE) return spec(0xFFC444, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "sweet");
        if (b == ModBlocks.NECTAR.get()) return spec(0xFFD86B, 2, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, "flower");
        if (b == Items.ICE) return spec(0xA8E8FF, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, "cold");
        if (b == Items.PACKED_ICE) return spec(0x8AD8F5, 0, 0, 3, 0, 0, 0, 0, 0, 0, 0, 0, "cold");
        if (b == Items.BLUE_ICE) return spec(0x5BB8F0, 0, 0, 4, 0, 0, 0, 0, 0, 0, 0, 0, "cold");
        if (b == Items.SNOWBALL) return spec(0xD8F4FF, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, "cold");
        if (b == ModBlocks.FROST_MINT.get()) return spec(0x7DE8D0, 1, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, "cold");
        if (b == ModBlocks.FROST_PETAL.get()) return spec(0xB8ECFF, 0, 0, 1, 0, 0, 1, 0, 0, 0, 0, 0, "flower");
        if (b == ModBlocks.FROST_CRYSTAL.get()) return spec(0x6FD8FF, 0, 0, 3, 0, 0, 0, 0, 0, 0, 0, 0, "cold");
        if (b == ModBlocks.FLAME_PETAL.get()) return spec(0xFF7A3D, 0, 0, 0, 2, 0, 1, 0, 0, 0, 0, 0, "heat");
        if (b == Items.MAGMA_CREAM) return spec(0xFF5A1E, 0, 0, 0, 3, 0, 0, 0, 0, 0, 0, 0, "heat");
        if (b == Items.BLAZE_POWDER) return spec(0xFFB03A, 0, 0, 0, 2, 1, 0, 0, 0, 0, 0, 0, "heat");
        if (b == ModBlocks.SMOKED_SPICE.get()) return spec(0xA65B3A, 0, 0, 0, 2, 0, 0, 0, 0, 1, 0, 0, "smoke");
        if (b == Items.GLOWSTONE_DUST) return spec(0xFFE27A, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, "fizz");
        if (b == Items.GUNPOWDER) return spec(0xB8C4AA, 0, 1, 0, 0, 2, 0, 0, 0, 0, 0, 0, "fizz");
        if (b == ModBlocks.COCOA_SOLID.get()) return spec(0x6B4226, 1, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, "bitter");
        if (b == Items.COCOA_BEANS) return spec(0x7A4B2A, 1, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, "bitter");
        if (b == ModBlocks.MALT_GRAIN.get()) return spec(0xC69A52, 1, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, "malt");
        if (b == ModBlocks.GRAIN_GRIST.get()) return spec(0xE0C48E, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "malt");
        if (b == ModBlocks.STARCH.get()) return spec(0xF2EEE4, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "sweet");
        if (b == ModBlocks.SUGAR_SYRUP.get()) return spec(0xF4D58A, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "sweet");
        if (b == ModBlocks.FLAVOR_EXTRACT.get()) return spec(0xFFC6E0, 1, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, "flower");
        if (b == Items.SLIME_BALL) return spec(0x8FE08A, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, "sour");
        if (b == Items.GLISTERING_MELON_SLICE) return spec(0xFF7A6E, 2, 1, 0, 0, 0, 0, 2, 0, 0, 0, 0, "fruit");
        for (int i = 0; i < ModBlocks.PETALS.length; i++) {
            if (ModBlocks.PETALS[i].get() == b) return spec(PetalColors.RGB[i], 1, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, "flower");
        }
        return null;
    }

    public static boolean isAddable(ItemStack a) {
        return !a.isEmpty() && spec(a) != null;
    }

    public static List<Entry> catalog() {
        List<Entry> a = new ArrayList<>();
        Item[] b = {Items.SUGAR, Items.SWEET_BERRIES, Items.APPLE, Items.HONEYCOMB, Items.HONEY_BOTTLE, ModBlocks.NECTAR.get(), Items.ICE, Items.PACKED_ICE, Items.BLUE_ICE, Items.SNOWBALL, ModBlocks.FROST_MINT.get(), ModBlocks.FROST_PETAL.get(), ModBlocks.FROST_CRYSTAL.get(), ModBlocks.FLAME_PETAL.get(), Items.MAGMA_CREAM, Items.BLAZE_POWDER, ModBlocks.SMOKED_SPICE.get(), Items.GLOWSTONE_DUST, Items.GUNPOWDER, ModBlocks.COCOA_SOLID.get(), ModBlocks.MALT_GRAIN.get(), ModBlocks.SUGAR_SYRUP.get(), ModBlocks.FLAVOR_EXTRACT.get(), Items.SLIME_BALL, Items.GLISTERING_MELON_SLICE};
        for (Item c : b) {
            ItemStack d = new ItemStack(c);
            a.add(new Entry(d, spec(d)));
        }
        for (int i = 0; i < ModBlocks.PETALS.length; i++) {
            ItemStack d = new ItemStack(ModBlocks.PETALS[i].get());
            a.add(new Entry(d, spec(d)));
        }
        a.add(new Entry(new ItemStack(ModBlocks.VODKA_BOTTLE.get()), alcoholSpec(new ItemStack(ModBlocks.VODKA_BOTTLE.get()))));
        a.add(new Entry(new ItemStack(ModBlocks.RECTIFIED_VODKA.get()), alcoholSpec(new ItemStack(ModBlocks.RECTIFIED_VODKA.get()))));
        return a;
    }

    public static int blend(int a, int b, int c, int d) {
        int e = Math.max(0, Math.min(255, (a >> 16) & 255));
        int f = Math.max(0, Math.min(255, (a >> 8) & 255));
        int g = Math.max(0, Math.min(255, a & 255));
        int h = Math.max(0, Math.min(255, (b >> 16) & 255));
        int i = Math.max(0, Math.min(255, (b >> 8) & 255));
        int j = Math.max(0, Math.min(255, b & 255));
        int k = Math.max(1, c + d);
        int l = (e * c + h * d) / k;
        int m = (f * c + i * d) / k;
        int n = (g * c + j * d) / k;
        return (l << 16) | (m << 8) | n;
    }
}
