package com.wtz.createwinter.menu;

import com.wtz.createwinter.item.ExoData;
import com.wtz.createwinter.item.ExoModuleItem;
import com.wtz.createwinter.item.ExoskeletonItem;
import com.wtz.createwinter.item.ExoTier;
import com.wtz.createwinter.registry.ModMenus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import java.util.ArrayList;
import java.util.List;

public class ExoskeletonMenu extends AbstractContainerMenu {
    public final int tierIndex;
    public final int armCount;
    public final int moduleCount;
    public final int storageCount;
    public final SimpleContainer container;
    private final ItemStack armorRef;
    private final SimpleContainerData data;

    public ExoskeletonMenu(int a, Inventory b, int c, int d, int e, int f, SimpleContainer g, ItemStack h) {
        super(ModMenus.EXO.get(), a);
        tierIndex = c;
        armCount = d;
        moduleCount = e;
        storageCount = f;
        container = g;
        armorRef = h;
        data = new SimpleContainerData(4 + d * 2);
        int i = d + e + f;
        for (int j = 0; j < d; j++) {
            addSlot(new Slot(g, j, ExoLayout.armX(j), ExoLayout.armYPos(j)) {
                @Override
                public boolean mayPlace(ItemStack s) {
                    return isArmItem(s);
                }
            });
        }
        for (int j = 0; j < e; j++) {
            int k = d + j;
            addSlot(new Slot(g, k, ExoLayout.moduleX(j), ExoLayout.moduleYPos(d, j)) {
                @Override
                public boolean mayPlace(ItemStack s) {
                    return s.getItem() instanceof ExoModuleItem;
                }
            });
        }
        for (int j = 0; j < f; j++) {
            addSlot(new Slot(g, d + e + j, ExoLayout.storageX(j), ExoLayout.storageYPos(d, e, j)));
        }
        int l = ExoLayout.invY(d, e, f);
        for (int m = 0; m < 3; m++) {
            for (int n = 0; n < 9; n++) {
                addSlot(new Slot(b, 9 + m * 9 + n, 8 + n * 18, l + m * 18));
            }
        }
        for (int m = 0; m < 9; m++) {
            addSlot(new Slot(b, m, 8 + m * 18, l + 3 * 18 + 4));
        }
        addDataSlots(data);
    }

    public static boolean isArmItem(ItemStack a) {
        if (a.isEmpty()) return false;
        if (a.getItem() instanceof DiggerItem || a.getItem() instanceof SwordItem) return true;
        if (a.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem) return true;
        if (a.getItem() instanceof net.minecraft.world.item.TridentItem) return true;
        if (a.getItem() instanceof net.minecraft.world.item.ShearsItem) return true;
        if (a.getItem() instanceof BlockItem) return true;
        if (a.getItem() instanceof com.wtz.createwinter.item.ColdAirGunItem) return true;
        if (ExoData.isWrench(a)) return true;
        return ExoData.isGardener(a);
    }

    public int getColdAir() {
        return data.get(0);
    }

    public int getCapacity() {
        return data.get(1);
    }

    public int getConsumption() {
        return data.get(2);
    }

    public int getArmFluidCapacity() {
        return data.get(3);
    }

    public int getArmFluidAmount(int a) {
        return data.get(4 + a);
    }

    public int getArmFluidId(int a) {
        return data.get(4 + armCount + a);
    }

    @Override
    public void broadcastChanges() {
        if (!armorRef.isEmpty() && ExoData.isExo(armorRef)) {
            data.set(0, ExoData.getColdAir(armorRef));
            data.set(1, ExoData.getCapacity(armorRef));
            data.set(2, ExoData.getConsumption(armorRef));
            data.set(3, ExoData.getArmFluidCapacity(armorRef));
            for (int i = 0; i < armCount; i++) {
                net.minecraftforge.fluids.FluidStack s = ExoData.getArmFluid(armorRef, i);
                data.set(4 + i, s.getAmount());
                data.set(4 + armCount + i, s.isEmpty() ? -1 : net.minecraft.core.registries.BuiltInRegistries.FLUID.getId(s.getFluid()));
            }
        }
        super.broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player a, int b) {
        ItemStack c = ItemStack.EMPTY;
        Slot d = slots.get(b);
        if (d != null && d.hasItem()) {
            ItemStack e = d.getItem();
            c = e.copy();
            int f = armCount + moduleCount + storageCount;
            if (b < f) {
                if (!moveItemStackTo(e, f, slots.size(), true)) return ItemStack.EMPTY;
            } else {
                boolean g = false;
                for (int i = 0; i < f && !e.isEmpty(); i++) {
                    if (slots.get(i).mayPlace(e) && moveItemStackTo(e, i, i + 1, false)) g = true;
                }
                if (e.isEmpty()) {
                    d.set(ItemStack.EMPTY);
                    d.setChanged();
                    return c;
                }
                if (!g) return ItemStack.EMPTY;
            }
            if (e.isEmpty()) d.set(ItemStack.EMPTY);
            else d.setChanged();
        }
        return c;
    }

    @Override
    public void removed(Player a) {
        super.removed(a);
        if (a.level().isClientSide) return;
        if (armorRef.isEmpty() || !ExoData.isExo(armorRef)) {
            dropAll(a);
            return;
        }
        for (int i = 0; i < armCount; i++) {
            ExoData.setArm(armorRef, i, container.getItem(i));
        }
        for (int i = 0; i < moduleCount; i++) {
            ExoData.setModule(armorRef, i, container.getItem(armCount + i));
        }
        int newStorage = ExoData.storageSize(armorRef);
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < newStorage; i++) {
            int idx = armCount + moduleCount + i;
            items.add(idx < container.getContainerSize() ? container.getItem(idx) : ItemStack.EMPTY);
        }
        ExoData.setStorageList(armorRef, items);
        for (int i = newStorage; i < storageCount; i++) {
            ItemStack s = container.getItem(armCount + moduleCount + i);
            if (!s.isEmpty() && !a.getInventory().add(s)) a.drop(s, false);
        }
        armorRef.getOrCreateTag().putInt("ColdAir", ExoData.getColdAir(armorRef));
        a.getInventory().setChanged();
    }

    private void dropAll(Player a) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack b = container.getItem(i);
            if (!b.isEmpty() && !a.getInventory().add(b)) a.drop(b, false);
        }
    }

    @Override
    public boolean stillValid(Player a) {
        return ExoData.isExo(a.getInventory().armor.get(EquipmentSlot.CHEST.getIndex()));
    }

    public static void open(ServerPlayer a) {
        ItemStack b = a.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!(b.getItem() instanceof ExoskeletonItem c)) return;
        ExoTier d = c.getTier();
        int e = d.getArms();
        int f = d.getModules();
        int g = ExoData.storageSize(b);
        SimpleContainer h = new SimpleContainer(e + f + g);
        for (int i = 0; i < e; i++) h.setItem(i, ExoData.getArm(b, i));
        for (int i = 0; i < f; i++) h.setItem(e + i, ExoData.getModule(b, i));
        for (int i = 0; i < g; i++) h.setItem(e + f + i, ExoData.getStorage(b, i));
        net.minecraftforge.network.NetworkHooks.openScreen(a, new SimpleMenuProvider((id, inv, p) -> new ExoskeletonMenu(id, inv, d.ordinal(), e, f, g, h, b),
                Component.translatable("gui.create_winter.exoskeleton")), buf -> {
            buf.writeVarInt(d.ordinal());
            buf.writeVarInt(e);
            buf.writeVarInt(f);
            buf.writeVarInt(g);
        });
    }
}