package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class ColdChainCarBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    public static final int CAPACITY = 6000;
    private int coldAir;

    public ColdChainCarBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.COLD_CHAIN_CAR_ENTITY.get(), a, b);
    }

    public int getColdAir() {
        return coldAir;
    }

    public void setColdAir(int a) {
        coldAir = Math.max(0, Math.min(CAPACITY, a));
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public int addColdAir(int a) {
        int b = Math.min(CAPACITY, coldAir + Math.max(0, a));
        int c = b - coldAir;
        if (c > 0) setColdAir(b);
        return c;
    }

    public int drainColdAir(int a) {
        int b = Math.min(coldAir, Math.max(0, a));
        if (b > 0) setColdAir(coldAir - b);
        return b;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        a.add(Component.translatable("create_winter.goggles.cold_chain_car", coldAir, CAPACITY).withStyle(ChatFormatting.AQUA));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.putInt("ColdAir", coldAir);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        coldAir = a.getInt("ColdAir");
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
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}