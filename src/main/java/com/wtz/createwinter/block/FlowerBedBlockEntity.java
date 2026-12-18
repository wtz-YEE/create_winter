package com.wtz.createwinter.block;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

public class FlowerBedBlockEntity extends BlockEntity {
    private int planted;
    private int growth;
    private String flower = "";

    public FlowerBedBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.FLOWER_BED_ENTITY.get(), a, b);
    }

    public int getPlanted() {
        return planted;
    }

    public String getFlower() {
        return flower;
    }

    public ItemStack getFlowerStack() {
        if (flower.isEmpty()) return ItemStack.EMPTY;
        var a = ForgeRegistries.ITEMS.getValue(new ResourceLocation(flower));
        return a == null ? ItemStack.EMPTY : new ItemStack(a);
    }

    public void setFlower(String a) {
        flower = a == null ? "" : a;
        setChanged();
    }

    public void setPlanted(int a) {
        planted = Math.max(0, Math.min(4, a));
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    public int getGrowth() {
        return growth;
    }

    public void setGrowth(int a) {
        growth = a;
        setChanged();
    }

    public static void tick(Level a, BlockPos b, BlockState c, FlowerBedBlockEntity d) {
        if (d.planted <= 0) return;
        if (c.getValue(FlowerBedBlock.AGE) >= 2) return;
        d.growth++;
        if (d.growth >= 200) {
            d.growth = 0;
            a.setBlockAndUpdate(b, c.setValue(FlowerBedBlock.AGE, 2));
            d.setChanged();
        } else if (d.growth % 40 == 0) {
            d.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.putInt("Planted", planted);
        a.putInt("Growth", growth);
        a.putString("Flower", flower);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        planted = a.getInt("Planted");
        growth = a.getInt("Growth");
        flower = a.getString("Flower");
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