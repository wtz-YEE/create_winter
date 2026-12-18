package com.wtz.createwinter.block;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BouquetBlockEntity extends BlockEntity {
    private int[] colors = new int[]{0xF38BAA};

    public BouquetBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.BOUQUET_ENTITY.get(), a, b);
    }

    public int getColor() {
        return colors.length == 0 ? 0xFFFFFF : colors[0];
    }

    public int[] getColors() {
        return colors;
    }

    public void setColors(int[] a) {
        colors = a == null || a.length == 0 ? new int[]{0xF38BAA} : a;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.putIntArray("Colors", colors);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        int[] b = a.getIntArray("Colors");
        if (b.length > 0) colors = b;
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