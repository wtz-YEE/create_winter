package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;

public class FermentingBarrelBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    public static final int TIME = 200;
    public static final int PETAL_TIME = 120;
    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int a, ItemStack b) {
            if (a == 0) return FermentingBarrelBlock.isFermentable(b);
            return a == 1 && b.is(ModBlocks.MASH.get());
        }

        @Override
        protected void onContentsChanged(int a) {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    };
    private int progress;

    public FermentingBarrelBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.FERMENTING_BARREL_ENTITY.get(), a, b);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public int getProgress() {
        return progress;
    }

    public static int timeFor(ItemStack a) {
        return FermentingBarrelBlock.isPetal(a) ? PETAL_TIME : TIME;
    }

    public static int countFor(ItemStack a) {
        return a.is(Items.SUGAR) ? 2 : 1;
    }

    public static String flavorFor(ItemStack a) {
        if (a.is(ModBlocks.NECTAR.get()) || FermentingBarrelBlock.isPetal(a)) return "flower";
        if (a.is(Items.SWEET_BERRIES)) return "berry";
        if (a.is(Items.APPLE)) return "apple";
        if (a.is(ModBlocks.FROST_MINT.get())) return "mint";
        if (a.is(Items.COCOA_BEANS)) return "coffee";
        if (a.is(ModBlocks.SMOKED_SPICE.get())) return "smoke";
        if (a.is(Items.HONEYCOMB)) return "honey";
        if (a.is(ModBlocks.BARLEY_EAR.get())) return "malt";
        return "plain";
    }

    public static void tick(Level a, BlockPos b, BlockState c, FermentingBarrelBlockEntity d) {
        ItemStack e = d.inventory.getStackInSlot(0);
        if (e.isEmpty() || !FermentingBarrelBlock.isFermentable(e)) {
            if (d.progress != 0) {
                d.progress = 0;
                d.setChanged();
            }
            return;
        }
        int f = countFor(e);
        if (e.getCount() < f) {
            if (d.progress != 0) {
                d.progress = 0;
                d.setChanged();
            }
            return;
        }
        ItemStack g = new ItemStack(ModBlocks.MASH.get());
        g.getOrCreateTag().putString("Flavor", flavorFor(e));
        if (!d.inventory.insertItem(1, g.copy(), true).isEmpty()) return;
        d.progress++;
        if (d.progress >= timeFor(e)) {
            d.progress = 0;
            e.shrink(f);
            d.inventory.insertItem(1, g, false);
            d.setChanged();
            if (a.getGameTime() % 40 == 0) a.playSound(null, b, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.5f, 0.9f);
        } else if (d.progress % 20 == 0) d.setChanged();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        ItemStack c = inventory.getStackInSlot(0);
        a.add(Component.translatable("create_winter.goggles.ferment_input", c.getCount()).withStyle(ChatFormatting.WHITE));
        if (!c.isEmpty() && FermentingBarrelBlock.isFermentable(c)) {
            a.add(Component.translatable("create_winter.goggles.ferment_need", countFor(c)).withStyle(ChatFormatting.GRAY));
            a.add(Component.translatable("create_winter.goggles.ferment_progress", (int) (progress * 100f / timeFor(c))).withStyle(ChatFormatting.YELLOW));
            a.add(Component.translatable("create_winter.goggles.ferment_flavor", Component.translatable("tooltip.create_winter.vodka.flavor." + flavorFor(c))).withStyle(ChatFormatting.LIGHT_PURPLE));
            a.add(Component.translatable("create_winter.goggles.ferment_speed", timeFor(c)).withStyle(ChatFormatting.AQUA));
        }
        a.add(Component.translatable("create_winter.goggles.ferment_output", inventory.getStackInSlot(1).getCount()).withStyle(ChatFormatting.WHITE));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.put("Inventory", inventory.serializeNBT());
        a.putInt("Progress", progress);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        inventory.deserializeNBT(a.getCompound("Inventory"));
        progress = a.getInt("Progress");
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}