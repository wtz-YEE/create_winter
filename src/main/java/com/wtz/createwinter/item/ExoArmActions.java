package com.wtz.createwinter.item;

import com.wtz.createwinter.block.ColdAirChargerBlock;
import com.wtz.createwinter.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import java.util.ArrayList;
import java.util.List;

public class ExoArmActions {
    public static final int MINE = 1;
    public static final int PLACE = 2;
    public static final int PUMP = 4;
    public static final int GUN = 8;
    public static final int WRENCH = 16;
    public static final int GARDEN = 32;
    public static final int TOOL = 64;

    public static boolean canMine(ItemStack a, BlockState b) {
        if (a.isEmpty()) return false;
        return a.isCorrectToolForDrops(b) || (!b.requiresCorrectToolForDrops() && a.getDestroySpeed(b) > 1f);
    }

    public static int flags(Player a, ItemStack b, int c, BlockPos d, BlockState e, boolean f) {
        if (!ExoData.isPowered(b) || !ExoData.isArmsEnabled(b)) return 0;
        ItemStack g = ExoData.getArm(b, c);
        if (g.isEmpty()) return 0;
        int h = 0;
        if (!f) {
            if (canMine(g, e)) h |= MINE;
            if (g.getItem() instanceof BlockItem && !ExoData.isSpout(g) && !ExoData.isSticker(g)) h |= PLACE;
            if (ExoData.isSpout(g) && ExoData.hasModule(b, ExoModuleItem.ModuleType.PUMP)) h |= PUMP;
            if (ExoData.isColdAirGun(g)) h |= GUN;
            if (PortableToolArm.canUse(b, c) && a.level().getBlockEntity(d) instanceof com.simibubi.create.content.logistics.depot.DepotBlockEntity) h |= TOOL;
        }
        if (ExoData.isWrench(g)) h |= WRENCH;
        if (ExoData.isGardener(g) && e.getBlock() instanceof com.wtz.createwinter.block.FlowerBedBlock) h |= GARDEN;
        return h;
    }

    public static List<Integer> candidates(Player a, ItemStack b, BlockPos c, BlockState d, boolean e) {
        List<Integer> f = new ArrayList<>();
        for (int i = 0; i < ExoData.getArmCount(b); i++) {
            if (flags(a, b, i, c, d, e) != 0) f.add(i);
        }
        return f;
    }

    public static List<Integer> hudCandidates(Player a, ItemStack b, BlockPos c, BlockState d, boolean e) {
        List<Integer> f = new ArrayList<>();
        for (int i = 0; i < ExoData.getArmCount(b); i++) {
            int g = flags(a, b, i, c, d, e);
            if (g == 0) continue;
            if ((g & PUMP) != 0 && (d.getBlock() instanceof ColdAirChargerBlock || !canUseFluidBlock(a, b, i, c))) {
                g &= ~PUMP;
                if (g == 0) continue;
            }
            f.add(i);
        }
        return f;
    }

    public static boolean canUseFluidBlock(Player a, ItemStack b, int c, BlockPos d) {
        if (a.level() == null) return false;
        BlockEntity e = a.level().getBlockEntity(d);
        if (e == null) return false;
        IFluidHandler f = null;
        f = e.getCapability(ForgeCapabilities.FLUID_HANDLER, null).orElse(null);
        if (f == null) {
            for (Direction g : Direction.values()) {
                f = e.getCapability(ForgeCapabilities.FLUID_HANDLER, g).orElse(null);
                if (f != null) break;
            }
        }
        if (f == null) return false;
        FluidStack h = ExoData.getArmFluid(b, c);
        if (!h.isEmpty() && f.fill(h, IFluidHandler.FluidAction.SIMULATE) > 0) return true;
        if (f.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.SIMULATE) > 0) return true;
        if (f.fill(new FluidStack(ModFluids.COLD_AIR.get(), 1000), IFluidHandler.FluidAction.SIMULATE) > 0) return true;
        int i = ExoData.getArmFluidCapacity(b) - h.getAmount();
        if (i > 0) {
            FluidStack j = f.drain(Math.min(1000, i), IFluidHandler.FluidAction.SIMULATE);
            if (!j.isEmpty() && (h.isEmpty() || h.getFluid() == j.getFluid())) return true;
        }
        return false;
    }
}