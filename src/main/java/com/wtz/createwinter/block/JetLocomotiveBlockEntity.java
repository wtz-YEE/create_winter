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

public class JetLocomotiveBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    public static final int BASE_CAPACITY = 4000;
    public static final int TANK_CAPACITY = 8000;
    public static final int MAX_TANKS = 8;
    private int coldAir;
    private int nozzle;
    private int tanks;

    public JetLocomotiveBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.JET_LOCOMOTIVE_ENTITY.get(), a, b);
    }

    public int getColdAir() {
        return coldAir;
    }

    public int getNozzle() {
        return nozzle;
    }

    public int getTanks() {
        return tanks;
    }

    public int getCapacity() {
        return BASE_CAPACITY + tanks * TANK_CAPACITY;
    }

    public void setColdAir(int a) {
        coldAir = Math.max(0, Math.min(getCapacity(), a));
        sync();
    }

    public void setNozzle(int a) {
        nozzle = Math.max(0, Math.min(3, a));
        sync();
    }

    public void setTanks(int a) {
        tanks = Math.max(0, Math.min(MAX_TANKS, a));
        sync();
    }

    public int addColdAir(int a) {
        int b = Math.min(getCapacity(), coldAir + Math.max(0, a));
        int c = b - coldAir;
        if (c > 0) setColdAir(b);
        return c;
    }

    public int drainColdAir(int a) {
        int b = Math.min(coldAir, Math.max(0, a));
        if (b > 0) setColdAir(coldAir - b);
        return b;
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public static String nozzleKey(int a) {
        return a == 1 ? "frost" : (a == 2 ? "tempered" : (a == 3 ? "cryo" : "none"));
    }

    public static int nozzleSpeed(int a) {
        return a == 1 ? 32 : (a == 2 ? 40 : (a == 3 ? 50 : 0));
    }

    public static int nozzleUse(int a) {
        return a == 1 ? 20 : (a == 2 ? 40 : (a == 3 ? 80 : 0));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        a.add(Component.translatable("create_winter.goggles.jet_air", coldAir, getCapacity()).withStyle(ChatFormatting.AQUA));
        a.add(Component.translatable("create_winter.goggles.jet_nozzle", Component.translatable("tooltip.create_winter.nozzle." + nozzleKey(nozzle))).withStyle(ChatFormatting.WHITE));
        if (nozzle > 0) {
            a.add(Component.translatable("create_winter.goggles.jet_thrust", nozzleSpeed(nozzle), nozzleUse(nozzle)).withStyle(ChatFormatting.YELLOW));
        }
        a.add(Component.translatable("create_winter.goggles.jet_tanks", tanks, MAX_TANKS).withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.putInt("ColdAir", coldAir);
        a.putInt("Nozzle", nozzle);
        a.putInt("Tanks", tanks);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        coldAir = a.getInt("ColdAir");
        nozzle = a.getInt("Nozzle");
        tanks = a.getInt("Tanks");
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