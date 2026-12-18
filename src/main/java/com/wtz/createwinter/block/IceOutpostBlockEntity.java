package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class IceOutpostBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    private long nextSupply;

    public IceOutpostBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.ICE_OUTPOST_ENTITY.get(), a, b);
    }

    public long getNextSupply() {
        return nextSupply;
    }

    public void setNextSupply(long a) {
        nextSupply = a;
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public boolean canClaim(long a) {
        return a >= nextSupply;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        long c = level == null ? 0 : Math.max(0, nextSupply - level.getGameTime()) / 20;
        a.add(Component.translatable("create_winter.goggles.outpost", c).withStyle(ChatFormatting.AQUA));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.putLong("NextSupply", nextSupply);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        nextSupply = a.getLong("NextSupply");
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public void handleUpdateTag(CompoundTag a) {
        load(a);
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}