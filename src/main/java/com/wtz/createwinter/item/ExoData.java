package com.wtz.createwinter.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class ExoData {
    public static final int BASE_CAPACITY = 1000;
    public static final int ARM_FLUID_CAPACITY = 1000;

    public static boolean isExo(ItemStack a) {
        return a.getItem() instanceof ExoskeletonItem;
    }

    public static ExoskeletonItem getExo(ItemStack a) {
        return a.getItem() instanceof ExoskeletonItem b ? b : null;
    }

    private static void ensure(ItemStack a, String b, int c) {
        CompoundTag d = a.getOrCreateTag();
        if (!d.contains(b, 9)) {
            d.put(b, new net.minecraft.nbt.ListTag());
        }
        net.minecraft.nbt.ListTag e = d.getList(b, 10);
        while (e.size() < c) e.add(new CompoundTag());
    }

    public static ItemStack getSlot(ItemStack a, String b, int c, int d) {
        ensure(a, b, d + 1);
        net.minecraft.nbt.ListTag e = a.getOrCreateTag().getList(b, 10);
        CompoundTag f = e.getCompound(c);
        return f.isEmpty() ? ItemStack.EMPTY : ItemStack.of(f);
    }

    public static void setSlot(ItemStack a, String b, int c, int d, ItemStack e) {
        ensure(a, b, d + 1);
        net.minecraft.nbt.ListTag f = a.getOrCreateTag().getList(b, 10);
        f.set(c, e.isEmpty() ? new CompoundTag() : e.save(new CompoundTag()));
        a.getOrCreateTag().put(b, f);
    }

    public static int getArmCount(ItemStack a) {
        ExoskeletonItem b = getExo(a);
        return b == null ? 0 : b.getTier().getArms();
    }

    public static int getModuleCount(ItemStack a) {
        ExoskeletonItem b = getExo(a);
        return b == null ? 0 : b.getTier().getModules();
    }

    public static ItemStack getArm(ItemStack a, int b) {
        return getSlot(a, "Arms", b, getArmCount(a));
    }

    public static void setArm(ItemStack a, int b, ItemStack c) {
        setSlot(a, "Arms", b, getArmCount(a), c);
    }

    public static ItemStack getModule(ItemStack a, int b) {
        return getSlot(a, "Modules", b, getModuleCount(a));
    }

    public static void setModule(ItemStack a, int b, ItemStack c) {
        setSlot(a, "Modules", b, getModuleCount(a), c);
    }

    public static int countModules(ItemStack a, ExoModuleItem.ModuleType b) {
        int c = 0;
        for (int i = 0; i < getModuleCount(a); i++) {
            ItemStack d = getModule(a, i);
            if (d.getItem() instanceof ExoModuleItem e && e.getType() == b) c++;
        }
        return c;
    }

    public static int storageSize(ItemStack a) {
        return countModules(a, ExoModuleItem.ModuleType.STORAGE) * 9 + countModules(a, ExoModuleItem.ModuleType.COLD_CHAIN) * 6;
    }

    public static ItemStack getStorage(ItemStack a, int b) {
        return getSlot(a, "Storage", b, storageSize(a));
    }

    public static void setStorageList(ItemStack a, java.util.List<ItemStack> b) {
        net.minecraft.nbt.ListTag c = new net.minecraft.nbt.ListTag();
        for (ItemStack d : b) {
            c.add(d.isEmpty() ? new CompoundTag() : d.save(new CompoundTag()));
        }
        a.getOrCreateTag().put("Storage", c);
    }

    public static void setStorage(ItemStack a, int b, ItemStack c) {
        setSlot(a, "Storage", b, storageSize(a), c);
    }

    public static int getColdAir(ItemStack a) {
        return a.getOrCreateTag().getInt("ColdAir");
    }

    public static void setColdAir(ItemStack a, int b) {
        int c = Math.max(0, Math.min(getCapacity(a), b));
        a.getOrCreateTag().putInt("ColdAir", c);
    }

    public static int getCapacity(ItemStack a) {
        return BASE_CAPACITY + countModules(a, ExoModuleItem.ModuleType.CAPACITY) * 500;
    }

    public static int getConsumption(ItemStack a) {
        ExoskeletonItem b = getExo(a);
        if (b == null) return 0;
        int c = b.getTier().getConsumption();
        int d = 0;
        int e = 0;
        int f = 0;
        for (int i = 0; i < getModuleCount(a); i++) {
            ItemStack g = getModule(a, i);
            if (g.getItem() instanceof ExoModuleItem h) {
                if (h.getType() == ExoModuleItem.ModuleType.EFFICIENCY) e++;
                else if (h.getType() == ExoModuleItem.ModuleType.INSULATION) f++;
                else d++;
            }
        }
        double h = (c + d) * Math.max(0.2, 1.0 - 0.2 * e - 0.15 * f);
        return Math.max(1, (int) Math.round(h));
    }

    public static boolean hasFreezeImmunity(ItemStack a) {
        return isExo(a) && countModules(a, ExoModuleItem.ModuleType.INSULATION) > 0;
    }

    public static int getFlaskPremium(ItemStack a) {
        return isExo(a) ? a.getOrCreateTag().getInt("FlaskPremium") : 0;
    }

    public static void setFlaskPremium(ItemStack a, int b) {
        if (isExo(a)) a.getOrCreateTag().putInt("FlaskPremium", Math.max(0, b));
    }

    public static int getFlaskVodka(ItemStack a) {
        return isExo(a) ? a.getOrCreateTag().getInt("FlaskVodka") : 0;
    }

    public static int getFlaskChilled(ItemStack a) {
        return isExo(a) ? a.getOrCreateTag().getInt("FlaskChilled") : 0;
    }

    public static void setFlaskVodka(ItemStack a, int b) {
        if (isExo(a)) a.getOrCreateTag().putInt("FlaskVodka", Math.max(0, b));
    }

    public static void setFlaskChilled(ItemStack a, int b) {
        if (isExo(a)) a.getOrCreateTag().putInt("FlaskChilled", Math.max(0, b));
    }

    public static boolean isGardener(ItemStack a) {
        return !a.isEmpty() && a.getItem() == com.wtz.createwinter.registry.ModBlocks.GARDENER_PART.get();
    }

    public static boolean isPowered(ItemStack a) {
        return isExo(a) && getColdAir(a) > 0;
    }

    public static boolean isArmsEnabled(ItemStack a) {
        return isExo(a) && !a.getOrCreateTag().getBoolean("ArmsOff");
    }

    public static void setArmsEnabled(ItemStack a, boolean b) {
        if (isExo(a)) a.getOrCreateTag().putBoolean("ArmsOff", !b);
    }

    public static boolean hasModule(ItemStack a, ExoModuleItem.ModuleType b) {
        return countModules(a, b) > 0;
    }

    private static net.minecraft.nbt.ListTag armFluidList(ItemStack a) {
        CompoundTag b = a.getOrCreateTag();
        if (!b.contains("ArmFluids", 9)) b.put("ArmFluids", new net.minecraft.nbt.ListTag());
        net.minecraft.nbt.ListTag c = b.getList("ArmFluids", 10);
        int d = getArmCount(a);
        while (c.size() < d) c.add(new CompoundTag());
        return c;
    }

    public static int getArmFluidCapacity(ItemStack a) {
        return ARM_FLUID_CAPACITY + countModules(a, ExoModuleItem.ModuleType.FLUID_TANK) * 1000;
    }

    public static net.minecraftforge.fluids.FluidStack getArmFluid(ItemStack a, int b) {
        if (b < 0 || b >= getArmCount(a)) return net.minecraftforge.fluids.FluidStack.EMPTY;
        net.minecraft.nbt.ListTag c = armFluidList(a);
        CompoundTag d = c.getCompound(b);
        return d.isEmpty() ? net.minecraftforge.fluids.FluidStack.EMPTY : net.minecraftforge.fluids.FluidStack.loadFluidStackFromNBT(d);
    }

    public static void setArmFluid(ItemStack a, int b, net.minecraftforge.fluids.FluidStack c) {
        if (b < 0 || b >= getArmCount(a)) return;
        net.minecraft.nbt.ListTag d = armFluidList(a);
        CompoundTag e = new CompoundTag();
        if (c != null && !c.isEmpty()) {
            int g = getArmFluidCapacity(a);
            net.minecraftforge.fluids.FluidStack f = c.getAmount() > g ? new net.minecraftforge.fluids.FluidStack(c, g) : c;
            f.writeToNBT(e);
        }
        d.set(b, e);
        a.getOrCreateTag().put("ArmFluids", d);
    }

    public static boolean hasWallContact(net.minecraft.world.entity.player.Player a) {
        net.minecraft.world.phys.AABB b = a.getBoundingBox();
        net.minecraft.world.phys.AABB c = new net.minecraft.world.phys.AABB(b.minX - 0.18, b.minY + 0.1, b.minZ - 0.18, b.maxX + 0.18, b.maxY - 0.05, b.maxZ + 0.18);
        return a.level().getBlockCollisions(a, c).iterator().hasNext();
    }

    public static boolean hasCeilingContact(net.minecraft.world.entity.player.Player a) {
        net.minecraft.world.phys.AABB b = a.getBoundingBox();
        net.minecraft.world.phys.AABB c = new net.minecraft.world.phys.AABB(b.minX + 0.05, b.maxY + 0.02, b.minZ + 0.05, b.maxX - 0.05, b.maxY + 0.14, b.maxZ - 0.05);
        return a.level().getBlockCollisions(a, c).iterator().hasNext();
    }

    public static boolean isSpout(ItemStack a) {
        net.minecraft.world.item.Item b = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("create", "spout"));
        return b != null && a.is(b);
    }

    public static boolean isSticker(ItemStack a) {
        net.minecraft.world.item.Item b = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("create", "sticker"));
        return b != null && a.is(b);
    }

    public static boolean isWrench(ItemStack a) {
        net.minecraft.world.item.Item b = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("create", "wrench"));
        return b != null && a.is(b);
    }

    public static boolean isColdAirGun(ItemStack a) {
        return a.getItem() instanceof ColdAirGunItem;
    }

    public static boolean isDigger(ItemStack a) {
        return !a.isEmpty() && (a.getItem() instanceof net.minecraft.world.item.DiggerItem || a.getItem() instanceof net.minecraft.world.item.ShearsItem);
    }

    public static boolean isMeleeWeapon(ItemStack a) {
        return !a.isEmpty() && (a.getItem() instanceof net.minecraft.world.item.SwordItem || a.getItem() instanceof net.minecraft.world.item.AxeItem || a.getItem() instanceof net.minecraft.world.item.TridentItem);
    }

    public static boolean isWeapon(ItemStack a) {
        return isMeleeWeapon(a) || (!a.isEmpty() && (a.getItem() instanceof net.minecraft.world.item.BowItem || a.getItem() instanceof net.minecraft.world.item.CrossbowItem || a.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem));
    }

    public static int countSameArms(ItemStack a, int b) {
        if (!isExo(a) || b < 0 || b >= getArmCount(a)) return 0;
        ItemStack c = getArm(a, b);
        if (c.isEmpty() || isSpout(c)) return 0;
        int d = 0;
        for (int i = 0; i < getArmCount(a); i++) {
            ItemStack e = getArm(a, i);
            if (!e.isEmpty() && !isSpout(e) && e.getItem() == c.getItem()) d++;
        }
        return d;
    }

    public static int extraSameArms(ItemStack a, int b) {
        return Math.max(0, countSameArms(a, b) - 1);
    }

    public static int countMatchingArms(ItemStack a, java.util.function.Predicate<ItemStack> b) {
        if (!isExo(a)) return 0;
        int c = 0;
        for (int i = 0; i < getArmCount(a); i++) {
            ItemStack d = getArm(a, i);
            if (!d.isEmpty() && !isSpout(d) && b.test(d)) c++;
        }
        return c;
    }

    public static int maxSameWeaponArms(ItemStack a) {
        int b = 0;
        for (int i = 0; i < getArmCount(a); i++) {
            ItemStack c = getArm(a, i);
            if (isWeapon(c)) b = Math.max(b, countSameArms(a, i));
        }
        return b;
    }

    public static double cooldownFactor(ItemStack a, int b) {
        return 1.0 + 0.2 * extraSameArms(a, b);
    }

    public static int findArmWith(ItemStack a, java.util.function.Predicate<ItemStack> b) {
        for (int i = 0; i < getArmCount(a); i++) {
            ItemStack c = getArm(a, i);
            if (!c.isEmpty() && b.test(c)) return i;
        }
        return -1;
    }

    public static boolean canInject(ItemStack a, int b) {
        if (!isPowered(a) || !isArmsEnabled(a) || !hasModule(a, ExoModuleItem.ModuleType.INJECTION)) return false;
        if (b < 0 || b >= getArmCount(a) || !isSpout(getArm(a, b))) return false;
        net.minecraftforge.fluids.FluidStack c = getArmFluid(a, b);
        if (c.getAmount() < 100 || !c.getFluid().isSame(com.simibubi.create.AllFluids.POTION.get())) return false;
        return !potionEffects(c).isEmpty();
    }

    public static java.util.List<net.minecraft.world.effect.MobEffectInstance> potionEffects(net.minecraftforge.fluids.FluidStack a) {
        net.minecraft.nbt.CompoundTag b = a.getTag();
        if (b == null || !b.contains("Potion", 8)) return java.util.List.of();
        net.minecraft.resources.ResourceLocation c = net.minecraft.resources.ResourceLocation.tryParse(b.getString("Potion"));
        if (c == null) return java.util.List.of();
        net.minecraft.world.item.alchemy.Potion d = net.minecraft.core.registries.BuiltInRegistries.POTION.get(c);
        if (d == null || d == net.minecraft.world.item.alchemy.Potions.EMPTY) return java.util.List.of();
        ItemStack e = new ItemStack(net.minecraft.world.item.Items.POTION);
        net.minecraft.world.item.alchemy.PotionUtils.setPotion(e, d);
        if (b.contains("CustomPotionEffects", 9)) {
            e.getOrCreateTag().put("CustomPotionEffects", b.getList("CustomPotionEffects", 10).copy());
        }
        return net.minecraft.world.item.alchemy.PotionUtils.getMobEffects(e);
    }
}