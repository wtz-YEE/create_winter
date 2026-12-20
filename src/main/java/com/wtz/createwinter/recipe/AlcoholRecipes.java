package com.wtz.createwinter.recipe;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class AlcoholRecipes {
    public record Req(Predicate<ItemStack> test, List<ItemStack> display) {
    }

    public record Cocktail(Supplier<Item> out, List<Req> reqs) {
    }

    public record Infusion(Item base, Item a, Item b, Supplier<Item> out, int time) {
    }

    private static Req any(ItemLike... a) {
        List<ItemStack> b = new ArrayList<>();
        for (ItemLike c : a) b.add(new ItemStack(c));
        Predicate<ItemStack> d = s -> {
            for (ItemLike c : a) if (s.is(c.asItem())) return true;
            return false;
        };
        return new Req(d, b);
    }

    private static Req petals() {
        List<ItemLike> a = new ArrayList<>();
        a.add(ModBlocks.FROST_PETAL.get());
        a.add(ModBlocks.FLAME_PETAL.get());
        for (var b : ModBlocks.PETALS) a.add(b.get());
        return any(a.toArray(new ItemLike[0]));
    }

    public static List<Cocktail> cocktails() {
        List<Cocktail> a = new ArrayList<>();
        a.add(new Cocktail(() -> ModBlocks.ICED_TEA.get(), List.of(any(Items.GLASS_BOTTLE), any(ModBlocks.NECTAR.get()), petals(), any(Items.ICE))));
        a.add(new Cocktail(() -> ModBlocks.COCKTAIL_AURORA.get(), List.of(any(ModBlocks.CHILLED_VODKA.get(), ModBlocks.PREMIUM_VODKA.get()), any(ModBlocks.NECTAR.get()), any(Items.ICE))));
        a.add(new Cocktail(() -> ModBlocks.COCKTAIL_FLOWER.get(), List.of(any(ModBlocks.VODKA_BOTTLE.get(), ModBlocks.RECTIFIED_VODKA.get()), any(ModBlocks.NECTAR.get()), petals())));
        a.add(new Cocktail(() -> ModBlocks.COCKTAIL_BERRY.get(), List.of(any(ModBlocks.VODKA_BOTTLE.get()), any(Items.SWEET_BERRIES), any(Items.SUGAR))));
        a.add(new Cocktail(() -> ModBlocks.COCKTAIL_POLAR.get(), List.of(any(ModBlocks.CHILLED_VODKA.get(), ModBlocks.PREMIUM_VODKA.get()), any(ModBlocks.MINT_LIQUEUR.get()), any(Items.ICE), any(ModBlocks.FROST_PETAL.get()))));
        a.add(new Cocktail(() -> ModBlocks.COCKTAIL_EMBER.get(), List.of(any(ModBlocks.SPICED_RUM.get()), any(ModBlocks.FLAME_PETAL.get()), any(Items.HONEYCOMB), any(Items.SUGAR))));
        a.add(new Cocktail(() -> ModBlocks.COCKTAIL_HONEYDEW.get(), List.of(any(ModBlocks.HONEY_MEAD.get()), any(ModBlocks.NECTAR.get()), any(Items.APPLE), any(Items.SUGAR))));
        a.add(new Cocktail(() -> ModBlocks.COCKTAIL_MINT.get(), List.of(any(ModBlocks.MINT_LIQUEUR.get()), any(Items.ICE), any(Items.SUGAR), any(ModBlocks.FROST_MINT.get()))));
        a.add(new Cocktail(() -> ModBlocks.COCKTAIL_MIDNIGHT.get(), List.of(any(ModBlocks.COFFEE_LIQUEUR.get()), any(Items.ICE), any(ModBlocks.COCOA_SOLID.get()))));
        a.add(new Cocktail(() -> ModBlocks.COCKTAIL_BERRY_FIZZ.get(), List.of(any(ModBlocks.BERRY_WINE.get()), any(Items.SWEET_BERRIES), any(ModBlocks.FLAVOR_EXTRACT.get()), any(Items.ICE))));
        a.add(new Cocktail(() -> ModBlocks.COCKTAIL_ORCHARD.get(), List.of(any(ModBlocks.APPLE_CIDER.get()), any(Items.APPLE), any(Items.HONEYCOMB), any(Items.SUGAR))));
        a.add(new Cocktail(() -> ModBlocks.COCKTAIL_GLACIER.get(), List.of(any(ModBlocks.GLACIER_GIN.get()), any(Items.ICE), any(ModBlocks.FROST_CRYSTAL.get()), any(ModBlocks.FLAVOR_EXTRACT.get()))));
        a.add(new Cocktail(() -> ModBlocks.COCKTAIL_ROYAL.get(), List.of(any(ModBlocks.AURORA_CHAMPAGNE.get()), any(ModBlocks.FROST_PETAL.get()), any(ModBlocks.NECTAR.get()), any(ModBlocks.FLAVOR_EXTRACT.get()))));
        a.add(new Cocktail(() -> ModBlocks.COCKTAIL_SMOKE.get(), List.of(any(ModBlocks.SMOKY_WHISKY.get()), any(ModBlocks.SMOKED_SPICE.get()), any(Items.SUGAR))));
        return a;
    }

    public static List<Infusion> infusions() {
        List<Infusion> a = new ArrayList<>();
        a.add(new Infusion(ModBlocks.VODKA_BOTTLE.get(), ModBlocks.MALT_GRAIN.get(), Items.AIR, () -> ModBlocks.WHEAT_BEER.get(), 160));
        a.add(new Infusion(ModBlocks.VODKA_BOTTLE.get(), Items.HONEYCOMB, Items.SUGAR, () -> ModBlocks.HONEY_MEAD.get(), 180));
        a.add(new Infusion(ModBlocks.VODKA_BOTTLE.get(), Items.SWEET_BERRIES, Items.SUGAR, () -> ModBlocks.BERRY_WINE.get(), 180));
        a.add(new Infusion(ModBlocks.VODKA_BOTTLE.get(), Items.APPLE, Items.SUGAR, () -> ModBlocks.APPLE_CIDER.get(), 180));
        a.add(new Infusion(ModBlocks.VODKA_BOTTLE.get(), ModBlocks.FROST_MINT.get(), Items.SUGAR, () -> ModBlocks.MINT_LIQUEUR.get(), 160));
        a.add(new Infusion(ModBlocks.VODKA_BOTTLE.get(), Items.COCOA_BEANS, Items.SUGAR, () -> ModBlocks.COFFEE_LIQUEUR.get(), 180));
        a.add(new Infusion(ModBlocks.RECTIFIED_VODKA.get(), ModBlocks.FLAME_PETAL.get(), Items.SUGAR, () -> ModBlocks.SPICED_RUM.get(), 200));
        a.add(new Infusion(ModBlocks.CHILLED_VODKA.get(), ModBlocks.FROST_PETAL.get(), ModBlocks.FROST_CRYSTAL.get(), () -> ModBlocks.GLACIER_GIN.get(), 220));
        a.add(new Infusion(ModBlocks.RECTIFIED_VODKA.get(), ModBlocks.SMOKED_SPICE.get(), ModBlocks.MALT_GRAIN.get(), () -> ModBlocks.SMOKY_WHISKY.get(), 220));
        a.add(new Infusion(ModBlocks.PREMIUM_VODKA.get(), ModBlocks.FROST_PETAL.get(), ModBlocks.NECTAR.get(), () -> ModBlocks.AURORA_CHAMPAGNE.get(), 240));
        a.add(new Infusion(ModBlocks.VODKA_BOTTLE.get(), Items.SWEET_BERRIES, ModBlocks.FROST_MINT.get(), () -> ModBlocks.SNOW_PLUM_WINE.get(), 180));
        a.add(new Infusion(ModBlocks.RECTIFIED_VODKA.get(), Items.HONEYCOMB, ModBlocks.FLAME_PETAL.get(), () -> ModBlocks.EMBER_BRANDY.get(), 220));
        return a;
    }

    public static Infusion findInfusion(ItemStack base, ItemStack a, ItemStack b) {
        if (base.isEmpty()) return null;
        boolean aEmpty = a.isEmpty(), bEmpty = b.isEmpty();
        if (aEmpty && bEmpty) return null;
        for (Infusion e : infusions()) {
            if (!base.is(e.base())) continue;
            if (e.b() == Items.AIR) {
                if (aEmpty != bEmpty) {
                    ItemStack one = aEmpty ? b : a;
                    if (one.is(e.a())) return e;
                }
            } else {
                if (!aEmpty && !bEmpty) {
                    if ((a.is(e.a()) && b.is(e.b())) || (a.is(e.b()) && b.is(e.a()))) return e;
                }
            }
        }
        return null;
    }

    private static boolean match(Cocktail a, ItemStackHandler b, int c, int d, boolean[] e, List<Integer> f) {
        if (c == a.reqs().size()) return true;
        Req g = a.reqs().get(c);
        for (int i = 0; i < d; i++) {
            if (e[i]) continue;
            ItemStack h = b.getStackInSlot(i);
            if (h.isEmpty() || !g.test().test(h)) continue;
            e[i] = true;
            f.add(i);
            if (match(a, b, c + 1, d, e, f)) return true;
            f.remove(f.size() - 1);
            e[i] = false;
        }
        return false;
    }

    public static ItemStack tryCraft(ItemStackHandler a, int b) {
        for (Cocktail c : cocktails()) {
            boolean[] d = new boolean[b];
            List<Integer> e = new ArrayList<>();
            if (match(c, a, 0, b, d, e)) {
                for (int i : e) {
                    ItemStack f = a.getStackInSlot(i);
                    f.shrink(1);
                    if (f.isEmpty()) a.setStackInSlot(i, ItemStack.EMPTY);
                }
                return new ItemStack(c.out().get());
            }
        }
        return ItemStack.EMPTY;
    }
}
