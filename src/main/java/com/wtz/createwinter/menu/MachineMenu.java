package com.wtz.createwinter.menu;

import com.wtz.createwinter.block.CocktailStationBlockEntity;
import com.wtz.createwinter.block.ColdAirChargerBlockEntity;
import com.wtz.createwinter.block.ColdAirMakerBlockEntity;
import com.wtz.createwinter.block.ColdAirTurbineBlockEntity;
import com.wtz.createwinter.block.DiningCounterBlockEntity;
import com.wtz.createwinter.block.FermentingBarrelBlockEntity;
import com.wtz.createwinter.block.FireStillBlockEntity;
import com.wtz.createwinter.block.FireworkRackBlockEntity;
import com.wtz.createwinter.block.FlowerBedBlockEntity;
import com.wtz.createwinter.block.FlowerStandBlockEntity;
import com.wtz.createwinter.block.FreezerBlockEntity;
import com.wtz.createwinter.block.FrostCrystalGrowerBlockEntity;
import com.wtz.createwinter.block.GrainMillBlockEntity;
import com.wtz.createwinter.block.InfusionJarBlockEntity;
import com.wtz.createwinter.block.IcePlacerBlockEntity;
import com.wtz.createwinter.block.PickleBarrelBlockEntity;
import com.wtz.createwinter.block.RefrigeratedContainerBlockEntity;
import com.wtz.createwinter.block.SnowMakerBlockEntity;
import com.wtz.createwinter.block.StationColdAirPortBlockEntity;
import com.wtz.createwinter.block.VodkaBarrelBlockEntity;
import com.wtz.createwinter.block.AuroraBeaconBlockEntity;
import com.wtz.createwinter.item.VodkaBottleItem;
import com.wtz.createwinter.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.network.NetworkHooks;

public class MachineMenu extends AbstractContainerMenu {
    public final MachineKind kind;
    public final BlockPos pos;
    private final BlockEntity be;
    private final SimpleContainerData data = new SimpleContainerData(12);

    public MachineMenu(int a, Inventory b, FriendlyByteBuf c) {
        this(a, b, c.readBlockPos(), MachineKind.values()[c.readVarInt()]);
    }

    public MachineMenu(int a, Inventory b, BlockPos c, MachineKind d) {
        super(ModMenus.MACHINE.get(), a);
        kind = d;
        pos = c;
        BlockEntity e = b.player.level().getBlockEntity(c);
        be = e;
        IItemHandler found = handlerOf(e, d);
        IItemHandler handler = found != null ? found : new ItemStackHandler(d.slots);
        for (int i = 0; i < kind.slots; i++) {
            final int idx = i;
            addSlot(new SlotItemHandler(handler, idx, MachineLayout.slotX(kind, idx), MachineLayout.slotY(kind, idx)) {
                @Override
                public boolean mayPlace(ItemStack s) {
                    return !MachineLayout.isOutput(kind, idx) && super.mayPlace(s);
                }
            });
        }
        int iy = MachineLayout.invY(kind);
        for (int m = 0; m < 3; m++) {
            for (int n = 0; n < 9; n++) {
                addSlot(new Slot(b, 9 + m * 9 + n, 8 + n * 18, iy + m * 18));
            }
        }
        for (int m = 0; m < 9; m++) {
            addSlot(new Slot(b, m, 8 + m * 18, iy + 58));
        }
        addDataSlots(data);
    }

    private static IItemHandler handlerOf(BlockEntity a, MachineKind b) {
        if (a == null) return null;
        return switch (b) {
            case FERMENTING_BARREL -> a instanceof FermentingBarrelBlockEntity e ? e.getInventory() : null;
            case FROST_CRYSTAL_GROWER -> a instanceof FrostCrystalGrowerBlockEntity e ? e.getInventory() : null;
            case FIRE_STILL -> a instanceof FireStillBlockEntity e ? e.getInventory() : null;
            case PICKLE_BARREL -> a instanceof PickleBarrelBlockEntity e ? e.getInventory() : null;
            case VODKA_BARREL -> a instanceof VodkaBarrelBlockEntity e ? e.getInventory() : null;
            case COCKTAIL_STATION -> a instanceof CocktailStationBlockEntity e ? e.getInventory() : null;
            case REFRIGERATED_CONTAINER -> a instanceof RefrigeratedContainerBlockEntity e ? e.inventory : null;
            case FLOWER_STAND -> a instanceof FlowerStandBlockEntity e ? e.getInventory() : null;
            case COLD_AIR_TURBINE -> a instanceof ColdAirTurbineBlockEntity e ? e.getInventory() : null;
            case FIREWORK_RACK -> a instanceof FireworkRackBlockEntity e ? e.getInventory() : null;
            case FLOWER_BED -> a instanceof FlowerBedBlockEntity e ? e.getOut() : null;
            case GRAIN_MILL -> a instanceof GrainMillBlockEntity e ? e.getInventory() : null;
            case INFUSION_JAR -> a instanceof InfusionJarBlockEntity e ? e.getInventory() : null;
            default -> null;
        };
    }

    public int value(int a) {
        return data.get(a);
    }

    @Override
    public void broadcastChanges() {
        if (be != null && !be.isRemoved()) sync();
        super.broadcastChanges();
    }

    private void sync() {
        switch (kind) {
            case FERMENTING_BARREL -> {
                if (be instanceof FermentingBarrelBlockEntity e) {
                    data.set(0, e.getProgress());
                    ItemStack in = e.getInventory().getStackInSlot(0);
                    data.set(1, in.isEmpty() ? FermentingBarrelBlockEntity.TIME : FermentingBarrelBlockEntity.timeFor(in));
                    data.set(2, FermentingBarrelBlockEntity.countFor(in));
                }
            }
            case FROST_CRYSTAL_GROWER -> {
                if (be instanceof FrostCrystalGrowerBlockEntity e) {
                    data.set(0, e.getTanks().getCold());
                    data.set(1, e.getTanks().getWater());
                    data.set(2, e.getSnowCharge());
                    data.set(3, e.getProgress());
                    data.set(4, e.isActive() ? 1 : 0);
                    data.set(5, FrostCrystalGrowerBlockEntity.CAPACITY);
                    data.set(6, FrostCrystalGrowerBlockEntity.PROGRESS_MAX);
                }
            }
            case FIRE_STILL -> {
                if (be instanceof FireStillBlockEntity e) {
                    data.set(0, e.getProgress());
                    data.set(1, e.getTime());
                    data.set(2, e.isHeated() ? 1 : 0);
                    data.set(3, e.isFast() ? 1 : 0);
                    data.set(4, e.hasCoil() ? 1 : 0);
                    data.set(5, e.isRectifying() ? 1 : 0);
                    data.set(6, e.hasContainer() ? 1 : 0);
                }
            }
            case PICKLE_BARREL -> {
                if (be instanceof PickleBarrelBlockEntity e) {
                    data.set(0, e.getProgress());
                    data.set(1, PickleBarrelBlockEntity.TIME);
                }
            }
            case VODKA_BARREL -> {
                if (be instanceof VodkaBarrelBlockEntity e) {
                    data.set(0, e.getTimer());
                    data.set(1, VodkaBarrelBlockEntity.AGE_TIME);
                    data.set(2, e.countBottles());
                    int g = 0;
                    for (int i = 0; i < e.getInventory().getSlots(); i++) {
                        ItemStack s = e.getInventory().getStackInSlot(i);
                        if (s.getItem() instanceof VodkaBottleItem v) g = Math.max(g, v.getGrade());
                    }
                    data.set(3, g);
                }
            }
            case REFRIGERATED_CONTAINER -> {
                if (be instanceof RefrigeratedContainerBlockEntity e) {
                    data.set(0, e.getCold());
                    data.set(1, RefrigeratedContainerBlockEntity.CAPACITY);
                }
            }
            case FLOWER_STAND -> {
                if (be instanceof FlowerStandBlockEntity e) {
                    data.set(0, e.getCold().getFluidAmount());
                    data.set(1, e.getRot());
                    data.set(2, FlowerStandBlockEntity.ROT_TIME);
                    data.set(3, e.getPreserve());
                    data.set(4, FlowerStandBlockEntity.PRESERVE_TIME);
                    data.set(5, e.isPreserved() ? 1 : 0);
                    data.set(6, e.getCold().getCapacity());
                }
            }
            case COLD_AIR_TURBINE -> {
                if (be instanceof ColdAirTurbineBlockEntity e) {
                    data.set(0, e.getTank().getFluidAmount());
                    data.set(1, e.getTank().getCapacity());
                    data.set(2, e.getHeat());
                    data.set(3, e.getTier());
                    data.set(4, Math.round(e.getGeneratedSpeed() * 100f));
                    data.set(5, e.getColdUsePerSecond());
                }
            }
            case COLD_AIR_CHARGER -> {
                if (be instanceof ColdAirChargerBlockEntity e) {
                    data.set(0, e.getColdAir());
                    data.set(1, ColdAirChargerBlockEntity.CAPACITY);
                }
            }
            case COLD_AIR_MAKER -> {
                if (be instanceof ColdAirMakerBlockEntity e) {
                    data.set(0, e.getColdAir());
                    data.set(1, ColdAirMakerBlockEntity.CAPACITY);
                }
            }
            case STATION_COLD_AIR_PORT -> {
                if (be instanceof StationColdAirPortBlockEntity e) {
                    data.set(0, e.getColdAir());
                    data.set(1, StationColdAirPortBlockEntity.CAPACITY);
                }
            }
            case ICE_PLACER -> {
                if (be instanceof IcePlacerBlockEntity e) {
                    data.set(0, e.getTanks().getCold());
                    data.set(1, e.getTanks().getWater());
                    data.set(2, IcePlacerBlockEntity.CAPACITY);
                    data.set(3, e.getWidth());
                    data.set(4, e.isActive() ? 1 : 0);
                }
            }
            case SNOW_MAKER -> {
                if (be instanceof SnowMakerBlockEntity e) {
                    data.set(0, e.getTanks().getCold());
                    data.set(1, e.getTanks().getWater());
                    data.set(2, SnowMakerBlockEntity.CAPACITY);
                    data.set(3, e.getWidth());
                    data.set(4, e.isPowder() ? 1 : 0);
                    data.set(5, e.isActive() ? 1 : 0);
                }
            }
            case FREEZER -> {
                if (be instanceof FreezerBlockEntity e) {
                    data.set(0, e.getTank().getFluidAmount());
                    data.set(1, e.getTank().getCapacity());
                    data.set(2, Math.round(e.getProgress()));
                    data.set(3, Math.round(FreezerBlockEntity.REQUIRED));
                    data.set(4, e.isRunning() ? 1 : 0);
                    data.set(5, FreezerBlockEntity.COLD_COST);
                }
            }
            case COLD_CRISPER -> {
                if (be instanceof com.wtz.createwinter.block.ColdCrisperBlockEntity e) {
                    data.set(0, e.getTank().getFluidAmount());
                    data.set(1, e.getTank().getCapacity());
                    data.set(2, Math.round(e.getProgress()));
                    data.set(3, Math.round(com.wtz.createwinter.block.ColdCrisperBlockEntity.REQUIRED));
                    data.set(4, e.isRunning() ? 1 : 0);
                    data.set(5, com.wtz.createwinter.block.ColdCrisperBlockEntity.COLD_COST);
                }
            }
            case FIREWORK_RACK -> {
                if (be instanceof FireworkRackBlockEntity e) data.set(0, e.count());
            }
            case DINING_COUNTER -> {
                if (be instanceof DiningCounterBlockEntity e) {
                    data.set(0, e.getCold());
                    data.set(1, DiningCounterBlockEntity.CAPACITY);
                    data.set(2, DiningCounterBlockEntity.COST);
                }
            }
            case AURORA_BEACON -> {
                if (be instanceof AuroraBeaconBlockEntity e) {
                    data.set(0, e.getCold());
                    data.set(1, AuroraBeaconBlockEntity.CAPACITY);
                }
            }
            case FLOWER_BED -> {
                if (be instanceof FlowerBedBlockEntity e) {
                    data.set(0, e.getPlanted());
                    data.set(1, e.getGrowth());
                    data.set(2, e.getBlockState().hasProperty(com.wtz.createwinter.block.FlowerBedBlock.AGE) ? e.getBlockState().getValue(com.wtz.createwinter.block.FlowerBedBlock.AGE) : 0);
                }
            }
            case GRAIN_MILL -> {
                if (be instanceof GrainMillBlockEntity e) {
                    data.set(0, e.getProgress());
                    data.set(1, e.getTotal());
                }
            }
            case INFUSION_JAR -> {
                if (be instanceof InfusionJarBlockEntity e) {
                    data.set(0, e.getProgress());
                    data.set(1, e.getTotal());
                }
            }
            default -> {
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player a, int b) {
        Slot c = slots.get(b);
        if (c == null || !c.hasItem()) return ItemStack.EMPTY;
        ItemStack d = c.getItem();
        ItemStack e = d.copy();
        int f = kind.slots;
        if (b < f) {
            if (!moveItemStackTo(d, f, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            boolean g = false;
            for (int i = 0; i < f && !d.isEmpty(); i++) {
                Slot h = slots.get(i);
                if (h.mayPlace(d) && moveItemStackTo(d, i, i + 1, false)) g = true;
            }
            if (!g) return ItemStack.EMPTY;
        }
        if (d.isEmpty()) c.set(ItemStack.EMPTY);
        else c.setChanged();
        return e;
    }

    @Override
    public boolean stillValid(Player a) {
        if (a.level().getBlockEntity(pos) == null) return false;
        if (MachineKind.of(a.level().getBlockState(pos).getBlock()) != kind) return false;
        return a.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    public static void open(ServerPlayer a, MachineKind b, BlockPos c) {
        NetworkHooks.openScreen(a, new SimpleMenuProvider((id, inv, p) -> new MachineMenu(id, inv, c, b), b.title()), buf -> {
            buf.writeBlockPos(c);
            buf.writeVarInt(b.ordinal());
        });
    }
}