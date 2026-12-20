package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.item.MixedCocktailItem;
import com.wtz.createwinter.recipe.CocktailMixer;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;

public class CocktailStationBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    private final ItemStackHandler inventory = new ItemStackHandler(7) {
        @Override
        public int getSlotLimit(int a) {
            return a == 0 ? 1 : 64;
        }

        @Override
        public boolean isItemValid(int a, ItemStack b) {
            return a == 0 ? CocktailMixer.isBase(b) : CocktailMixer.isAddable(b);
        }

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

    private void initMix(ItemStack a) {
        CompoundTag b = a.getOrCreateTag();
        if (!b.contains("MixAdded")) {
            b.putInt("MixColor", CocktailMixer.baseColor(a));
            b.putInt("MixGrade", CocktailMixer.baseGrade(a));
            b.putInt("MixSweet", 0);
            b.putInt("MixSour", 0);
            b.putInt("MixCold", 0);
            b.putInt("MixHeat", 0);
            b.putInt("MixFizz", 0);
            b.putInt("MixFlower", 0);
            b.putInt("MixFruit", 0);
            b.putInt("MixBitter", 0);
            b.putInt("MixSmoke", 0);
            b.putInt("MixAlcohol", 0);
            b.putInt("MixAdded", 0);
        }
    }

    public boolean addIngredient(int a) {
        if (a < 1 || a >= inventory.getSlots()) return false;
        ItemStack b = inventory.getStackInSlot(0);
        ItemStack c = inventory.getStackInSlot(a);
        if (b.isEmpty() || !CocktailMixer.isBase(b) || c.isEmpty()) return false;
        if (b.is(ModBlocks.MIXED_COCKTAIL.get())) return false;
        CocktailMixer.Spec d = CocktailMixer.spec(c);
        if (d == null) return false;
        initMix(b);
        CompoundTag e = b.getTag();
        int f = e.getInt("MixAdded");
        e.putInt("MixColor", CocktailMixer.blend(e.getInt("MixColor"), d.color(), 2 + f, 2));
        e.putInt("MixSweet", e.getInt("MixSweet") + d.sweet());
        e.putInt("MixSour", e.getInt("MixSour") + d.sour());
        e.putInt("MixCold", e.getInt("MixCold") + d.cold());
        e.putInt("MixHeat", e.getInt("MixHeat") + d.heat());
        e.putInt("MixFizz", e.getInt("MixFizz") + d.fizz());
        e.putInt("MixFlower", e.getInt("MixFlower") + d.flower());
        e.putInt("MixFruit", e.getInt("MixFruit") + d.fruit());
        e.putInt("MixBitter", e.getInt("MixBitter") + d.bitter());
        e.putInt("MixSmoke", e.getInt("MixSmoke") + d.smoke());
        e.putInt("MixAdded", f + 1);
        if (d.alcohol() > 0) {
            e.putInt("MixAlcohol", e.getInt("MixAlcohol") + d.alcohol());
            e.putInt("MixGrade", Math.min(3, Math.max(1, Math.max(e.getInt("MixGrade"), d.grade()) + 1)));
        }
        inventory.setStackInSlot(0, b);
        ItemStack g = c.copy();
        g.shrink(1);
        inventory.setStackInSlot(a, g.isEmpty() ? ItemStack.EMPTY : g);
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        return true;
    }

    public boolean stir() {
        ItemStack a = inventory.getStackInSlot(0);
        if (a.isEmpty() || !CocktailMixer.isBase(a) || a.is(ModBlocks.MIXED_COCKTAIL.get())) return false;
        if (!a.hasTag() || a.getTag().getInt("MixAdded") <= 0) return false;
        CompoundTag b = a.getTag();
        ItemStack c = MixedCocktailItem.create(b.getInt("MixColor"), b.getInt("MixSweet"), b.getInt("MixSour"), b.getInt("MixCold"), b.getInt("MixHeat"), b.getInt("MixFizz"), b.getInt("MixFlower"), b.getInt("MixFruit"), b.getInt("MixBitter"), b.getInt("MixSmoke"), b.getInt("MixAlcohol"), b.getInt("MixGrade"));
        inventory.setStackInSlot(0, c);
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        return true;
    }

    public int color() {
        ItemStack a = inventory.getStackInSlot(0);
        if (a.hasTag() && a.getTag().contains("MixColor")) return a.getTag().getInt("MixColor");
        return CocktailMixer.baseColor(a);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        ItemStack c = inventory.getStackInSlot(0);
        a.add(Component.translatable("create_winter.goggles.cocktail_station", c.isEmpty() ? 0 : (c.hasTag() ? c.getTag().getInt("MixAdded") : 0)).withStyle(ChatFormatting.AQUA));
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
