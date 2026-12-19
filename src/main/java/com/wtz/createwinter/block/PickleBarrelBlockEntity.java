package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;

public class PickleBarrelBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    public static final int TIME = 200;
    private final ItemStackHandler inventory = new ItemStackHandler(3) {
        @Override
        public boolean isItemValid(int a, ItemStack b) {
            if (a == 0) return PickleBarrelBlockEntity.validVeg(b);
            if (a == 1) return b.is(ModBlocks.NECTAR.get());
            return false;
        }

        @Override
        protected void onContentsChanged(int a) {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    };
    private int progress;

    public PickleBarrelBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.PICKLE_BARREL_ENTITY.get(), a, b);
    }

    private static java.util.Set<net.minecraft.world.item.Item> vegSet;

    private static java.util.Set<net.minecraft.world.item.Item> vegSet() {
        if (vegSet == null) {
            java.util.Set<net.minecraft.world.item.Item> a = new java.util.HashSet<>();
            a.add(Items.APPLE);
            a.add(Items.CARROT);
            a.add(Items.POTATO);
            a.add(Items.SWEET_BERRIES);
            a.add(Items.BEETROOT);
            a.add(Items.MELON_SLICE);
            a.add(ModBlocks.FROST_PETAL.get());
            a.add(ModBlocks.FLAME_PETAL.get());
            for (var b : ModBlocks.PETALS) a.add(b.get());
            vegSet = a;
        }
        return vegSet;
    }

    public static boolean validVeg(ItemStack a) {
        return !a.isEmpty() && vegSet().contains(a.getItem());
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public int getProgress() {
        return progress;
    }

    public static void tick(Level a, BlockPos b, BlockState c, PickleBarrelBlockEntity d) {
        ItemStack e = d.inventory.getStackInSlot(0);
        ItemStack f = d.inventory.getStackInSlot(1);
        ItemStack g = d.inventory.getStackInSlot(2);
        boolean h = validVeg(e) && !f.isEmpty() && f.is(ModBlocks.NECTAR.get()) && (g.isEmpty() || (g.is(ModBlocks.PICKLED_SNACK.get()) && g.getCount() < 64));
        if (!h) {
            if (d.progress != 0) { d.progress = 0; d.setChanged(); }
            return;
        }
        d.progress++;
        if (d.progress >= TIME) {
            d.progress = 0;
            e.shrink(1);
            f.shrink(1);
            if (e.isEmpty()) d.inventory.setStackInSlot(0, ItemStack.EMPTY);
            if (f.isEmpty()) d.inventory.setStackInSlot(1, ItemStack.EMPTY);
            ItemStack i = new ItemStack(ModBlocks.PICKLED_SNACK.get());
            d.inventory.setStackInSlot(2, g.isEmpty() ? i : new ItemStack(ModBlocks.PICKLED_SNACK.get(), g.getCount() + 1));
            d.setChanged();
        } else if (d.progress % 20 == 0) d.setChanged();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        a.add(Component.translatable("create_winter.goggles.pickle", (int) (progress * 100f / TIME)).withStyle(ChatFormatting.AQUA));
        a.add(Component.translatable("create_winter.goggles.output", inventory.getStackInSlot(2).getCount()).withStyle(ChatFormatting.WHITE));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.put("Inventory", inventory.serializeNBT());
        a.putInt("Progress", progress);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        inventory.deserializeNBT(a.getCompound("Inventory"));
        progress = a.getInt("Progress");
    }
}