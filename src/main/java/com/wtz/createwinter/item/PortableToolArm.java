package com.wtz.createwinter.item;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PortableToolArm {
    public static final int COST = 40;
    private static final Set<String> MACHINES = Set.of(
            "mechanical_press", "encased_fan", "mechanical_mixer", "mechanical_saw",
            "millstone", "crushing_wheel", "deployer", "mechanical_crafter");

    public static boolean isMachine(ItemStack a) {
        if (a.isEmpty()) return false;
        ResourceLocation b = BuiltInRegistries.ITEM.getKey(a.getItem());
        return "create".equals(b.getNamespace()) && MACHINES.contains(b.getPath());
    }

    public static boolean canUse(ItemStack a, int b) {
        return ExoData.hasModule(a, ExoModuleItem.ModuleType.PORTABLE_TOOL) && isMachine(ExoData.getArm(a, b));
    }

    public static boolean use(Player a, ItemStack b, int c, BlockPos d) {
        if (a.level().isClientSide) return false;
        if (!canUse(b, c)) return false;
        if (!(a.level().getBlockEntity(d) instanceof DepotBlockEntity e)) return false;
        ItemStack f = e.getHeldItem();
        if (f.isEmpty()) return false;
        ItemStack g = ExoData.getArm(b, c);
        ResourceLocation h = BuiltInRegistries.ITEM.getKey(g.getItem());
        String i = h.getPath();
        ItemStack j = a.getOffhandItem();
        RecipeWrapper k = wrap(f);
        List<ItemStack> l = null;
        boolean m = false;
        boolean n = false;
        if ("mechanical_press".equals(i)) {
            ProcessingRecipe<?> o = find(a.level(), AllRecipeTypes.PRESSING, k);
            if (o != null) l = out(o);
            else if (!j.isEmpty()) {
                ProcessingRecipe<?> p = find(a.level(), AllRecipeTypes.COMPACTING, wrap(f, j));
                if (p != null) {
                    l = out(p);
                    m = p.getIngredients().size() >= 2;
                }
            }
        } else if ("mechanical_mixer".equals(i)) {
            ProcessingRecipe<?> o = null;
            boolean p = false;
            if (!j.isEmpty()) {
                o = find(a.level(), AllRecipeTypes.MIXING, wrap(f, j));
                if (o == null) o = find(a.level(), AllRecipeTypes.COMPACTING, wrap(f, j));
                if (o != null) p = o.getIngredients().size() >= 2;
            }
            if (o == null) o = find(a.level(), AllRecipeTypes.MIXING, k);
            if (o == null) o = find(a.level(), AllRecipeTypes.COMPACTING, k);
            if (o != null) {
                if (!heat(a.level(), d, o.getRequiredHeat())) {
                    a.displayClientMessage(Component.translatable("create_winter.msg.portable_tool.need_heat"), true);
                    return true;
                }
                l = out(o);
                m = p;
            }
        } else if ("encased_fan".equals(i)) {
            int o = fanMode(a, d);
            if (o < 0) {
                a.displayClientMessage(Component.translatable("create_winter.msg.portable_tool.need_catalyst"), true);
                return true;
            }
            l = fanOut(a.level(), f, o);
        } else if ("mechanical_saw".equals(i)) {
            ProcessingRecipe<?> o = find(a.level(), AllRecipeTypes.CUTTING, k);
            if (o != null) l = out(o);
            else l = vanilla(a.level(), RecipeType.STONECUTTING, f);
        } else if ("millstone".equals(i)) {
            ProcessingRecipe<?> o = find(a.level(), AllRecipeTypes.MILLING, k);
            if (o != null) l = out(o);
        } else if ("crushing_wheel".equals(i)) {
            ProcessingRecipe<?> o = find(a.level(), AllRecipeTypes.CRUSHING, k);
            if (o != null) l = out(o);
        } else if ("deployer".equals(i)) {
            if (j.isEmpty()) {
                a.displayClientMessage(Component.translatable("create_winter.msg.portable_tool.need_offhand"), true);
                return true;
            }
            ItemApplicationRecipe o = findApp(a.level(), wrap(f, j));
            if (o != null) {
                l = out(o);
                m = true;
                n = o.shouldKeepHeldItem();
            }
        } else if ("mechanical_crafter".equals(i)) {
            ProcessingRecipe<?> o = find(a.level(), AllRecipeTypes.MECHANICAL_CRAFTING, k);
            if (o != null) l = out(o);
        }
        if (l == null || l.isEmpty()) {
            a.displayClientMessage(Component.translatable("create_winter.msg.portable_tool.no_recipe"), true);
            return true;
        }
        return finish(a, b, d, l, m, n);
    }

    private static boolean finish(Player a, ItemStack b, BlockPos c, List<ItemStack> d, boolean e, boolean f) {
        int g = ExoData.getColdAir(b);
        if (g < COST) {
            a.displayClientMessage(Component.translatable("create_winter.msg.portable_tool.no_air", COST), true);
            return true;
        }
        if (!(a.level().getBlockEntity(c) instanceof DepotBlockEntity h)) return false;
        ItemStack i = h.getHeldItem();
        if (i.isEmpty()) return false;
        List<ItemStack> j = new ArrayList<>();
        for (ItemStack k : d) if (!k.isEmpty()) j.add(k.copy());
        if (j.isEmpty()) return false;
        Component l = j.get(0).getHoverName();
        i.shrink(1);
        if (i.isEmpty()) h.setHeldItem(j.remove(0));
        else h.setHeldItem(i);
        for (ItemStack k : j) drop(a.level(), c, k);
        if (e && !f && !a.getAbilities().instabuild) {
            ItemStack k = a.getOffhandItem();
            if (!k.isEmpty()) k.shrink(1);
        }
        ExoData.setColdAir(b, g - COST);
        a.getInventory().setChanged();
        if (a instanceof ServerPlayer m) m.containerMenu.broadcastChanges();
        a.level().playSound(null, c, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.PLAYERS, 0.7f, 1.25f);
        if (a.level() instanceof ServerLevel m) {
            m.sendParticles(ParticleTypes.SNOWFLAKE, c.getX() + 0.5, c.getY() + 0.85, c.getZ() + 0.5, 8, 0.25, 0.2, 0.25, 0.01);
        }
        a.displayClientMessage(Component.translatable("create_winter.msg.portable_tool.done", l, COST), true);
        return true;
    }

    private static RecipeWrapper wrap(ItemStack... a) {
        ItemStackHandler b = new ItemStackHandler(a.length);
        for (int c = 0; c < a.length; c++) b.setStackInSlot(c, a[c].copy());
        return new RecipeWrapper(b);
    }

    private static ProcessingRecipe<?> find(Level a, AllRecipeTypes b, RecipeWrapper c) {
        RecipeType d = b.getType();
        Recipe e = (Recipe) a.getRecipeManager().getRecipeFor(d, c, a).orElse(null);
        return e instanceof ProcessingRecipe<?> f ? f : null;
    }

    private static List<ItemStack> out(ProcessingRecipe<?> a) {
        List<ItemStack> b = new ArrayList<>();
        for (ItemStack c : a.rollResults()) if (!c.isEmpty()) b.add(c.copy());
        return b.isEmpty() ? null : b;
    }

    private static ItemApplicationRecipe findApp(Level a, RecipeWrapper b) {
        RecipeType c = AllRecipeTypes.ITEM_APPLICATION.getType();
        Recipe d = (Recipe) a.getRecipeManager().getRecipeFor(c, b, a).orElse(null);
        return d instanceof ItemApplicationRecipe e ? e : null;
    }

    private static List<ItemStack> vanilla(Level a, RecipeType b, ItemStack c) {
        SimpleContainer d = new SimpleContainer(c.copy());
        Recipe e = (Recipe) a.getRecipeManager().getRecipeFor(b, d, a).orElse(null);
        if (e == null) return null;
        ItemStack f = e.assemble(d, a.registryAccess());
        return f.isEmpty() ? null : new ArrayList<>(List.of(f.copy()));
    }

    private static int fanMode(Player a, BlockPos b) {
        ItemStack c = a.getOffhandItem();
        if (c.is(Items.WATER_BUCKET)) return 0;
        if (c.is(Items.LAVA_BUCKET)) return 1;
        if (c.is(Items.FLINT_AND_STEEL) || c.is(Items.FIRE_CHARGE)) return 2;
        if (c.is(Items.SOUL_LANTERN) || c.is(Items.SOUL_TORCH)) return 3;
        int d = -1;
        double e = Double.MAX_VALUE;
        for (BlockPos f : BlockPos.betweenClosed(b.offset(-3, -2, -3), b.offset(3, 3, 3))) {
            BlockState g = a.level().getBlockState(f);
            Block h = g.getBlock();
            int i = -1;
            if (h == Blocks.SOUL_FIRE || h == Blocks.SOUL_CAMPFIRE || h == Blocks.SOUL_LANTERN) i = 3;
            else if (g.getFluidState().is(FluidTags.WATER)) i = 0;
            else if (g.getFluidState().is(FluidTags.LAVA)) i = 1;
            else if (h == Blocks.FIRE || h == Blocks.CAMPFIRE || h == Blocks.LANTERN || h == Blocks.MAGMA_BLOCK) i = 2;
            if (i >= 0) {
                double j = f.distSqr(b);
                if (j < e) {
                    e = j;
                    d = i;
                }
            }
        }
        return d;
    }

    private static List<ItemStack> fanOut(Level a, ItemStack b, int c) {
        RecipeWrapper d = wrap(b);
        ProcessingRecipe<?> e = null;
        List<ItemStack> f = null;
        if (c == 0) {
            e = find(a, AllRecipeTypes.SPLASHING, d);
        } else if (c == 1) {
            f = vanilla(a, RecipeType.BLASTING, b);
            if (f == null) f = vanilla(a, RecipeType.SMELTING, b);
        } else if (c == 2) {
            f = vanilla(a, RecipeType.SMOKING, b);
            if (f == null) f = vanilla(a, RecipeType.CAMPFIRE_COOKING, b);
        } else {
            e = find(a, AllRecipeTypes.HAUNTING, d);
        }
        return e != null ? out(e) : f;
    }

    private static boolean heat(Level a, BlockPos b, HeatCondition c) {
        if (c == HeatCondition.NONE) return true;
        for (BlockPos d : BlockPos.betweenClosed(b.offset(-4, -3, -4), b.offset(4, 4, 4))) {
            BlockState e = a.getBlockState(d);
            Block f = e.getBlock();
            boolean g = e.getFluidState().is(FluidTags.LAVA);
            boolean h = f == Blocks.FIRE || f == Blocks.CAMPFIRE || f == Blocks.LANTERN || f == Blocks.MAGMA_BLOCK || g;
            boolean i = f == Blocks.SOUL_FIRE || f == Blocks.SOUL_CAMPFIRE || f == Blocks.SOUL_LANTERN;
            if (c == HeatCondition.HEATED && (h || i)) return true;
            if (c == HeatCondition.SUPERHEATED && (i || g)) return true;
        }
        return false;
    }

    private static void drop(Level a, BlockPos b, ItemStack c) {
        ItemEntity d = new ItemEntity(a, b.getX() + 0.5, b.getY() + 1.0, b.getZ() + 0.5, c);
        d.setDefaultPickUpDelay();
        a.addFreshEntity(d);
    }
}