package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;
import java.util.function.Predicate;

public class CocktailStationBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    private final ItemStackHandler inventory = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int a) {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    };

    public CocktailStationBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.COCKTAIL_STATION_ENTITY.get(), a, b);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    private int find(Predicate<ItemStack> a) {
        for (int b = 0; b < inventory.getSlots(); b++) {
            if (a.test(inventory.getStackInSlot(b))) return b;
        }
        return -1;
    }

    private static boolean isPetal(ItemStack a) {
        if (a.is(ModBlocks.FROST_PETAL.get()) || a.is(ModBlocks.FLAME_PETAL.get())) return true;
        for (var b : ModBlocks.PETALS) if (a.is(b.get())) return true;
        return false;
    }

    private void consume(int a) {
        ItemStack b = inventory.getStackInSlot(a);
        b.shrink(1);
        if (b.isEmpty()) inventory.setStackInSlot(a, ItemStack.EMPTY);
    }

    public ItemStack tryCraft() {
        int a = find(s -> s.is(Items.GLASS_BOTTLE));
        int b = find(s -> s.is(ModBlocks.NECTAR.get()));
        int c = find(CocktailStationBlockEntity::isPetal);
        int d = find(s -> s.is(Items.ICE));
        if (a >= 0 && b >= 0 && c >= 0 && d >= 0) {
            consume(a);
            consume(b);
            consume(c);
            consume(d);
            return new ItemStack(ModBlocks.ICED_TEA.get());
        }
        int e = find(s -> s.getItem() == ModBlocks.CHILLED_VODKA.get() || s.getItem() == ModBlocks.PREMIUM_VODKA.get());
        int f = find(s -> s.is(ModBlocks.NECTAR.get()));
        int g = find(s -> s.is(Items.ICE));
        if (e >= 0 && f >= 0 && g >= 0) {
            consume(e);
            consume(f);
            consume(g);
            return new ItemStack(ModBlocks.COCKTAIL_AURORA.get());
        }
        int h = find(s -> s.getItem() == ModBlocks.VODKA_BOTTLE.get() || s.getItem() == ModBlocks.RECTIFIED_VODKA.get());
        int i = find(s -> s.is(ModBlocks.NECTAR.get()));
        int j = find(CocktailStationBlockEntity::isPetal);
        if (h >= 0 && i >= 0 && j >= 0) {
            consume(h);
            consume(i);
            consume(j);
            return new ItemStack(ModBlocks.COCKTAIL_FLOWER.get());
        }
        int k = find(s -> s.is(ModBlocks.VODKA_BOTTLE.get()));
        int l = find(s -> s.is(Items.SWEET_BERRIES));
        int m = find(s -> s.is(Items.SUGAR));
        if (k >= 0 && l >= 0 && m >= 0) {
            consume(k);
            consume(l);
            consume(m);
            return new ItemStack(ModBlocks.COCKTAIL_BERRY.get());
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        int c = 0;
        for (int d = 0; d < inventory.getSlots(); d++) if (!inventory.getStackInSlot(d).isEmpty()) c++;
        a.add(Component.translatable("create_winter.goggles.cocktail", c).withStyle(ChatFormatting.AQUA));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.put("Inventory", inventory.serializeNBT());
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
    }
}