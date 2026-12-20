package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;

import javax.annotation.Nullable;
import java.util.List;

public class ColdAirChargerBlockEntity extends BlockEntity implements IHaveGoggleInformation, ColdEmitter {
    @Override
    public int getColdRange() {
        return 4;
    }

    @Override
    public float getColdStrength() {
        return getColdAir() > 0 ? 0.3f : 0f;
    }
    public static final int CAPACITY = 1000;
    private final Tank tank = new Tank();
    private LazyOptional<IFluidHandler> cap = LazyOptional.of(() -> tank);

    public ColdAirChargerBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.COLD_AIR_CHARGER_ENTITY.get(), a, b);
    }

    public class Tank extends FluidTank {
        public Tank() {
            super(CAPACITY);
        }

        @Override
        public boolean isFluidValid(FluidStack a) {
            return a.getFluid() == ModFluids.COLD_AIR.get();
        }

        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public FluidTank getTank() {
        return tank;
    }

    public int getColdAir() {
        return tank.getFluidAmount();
    }

    public int addColdAir(int a) {
        if (a <= 0) return 0;
        int b = Math.min(CAPACITY, getColdAir() + a);
        int c = b - getColdAir();
        if (c > 0) {
            int d = getColdAir() + c;
            setCold(d);
        }
        return c;
    }

    public int drainColdAir(int a) {
        if (a <= 0) return 0;
        int b = Math.min(getColdAir(), a);
        if (b > 0) setCold(getColdAir() - b);
        return b;
    }

    private void setCold(int a) {
        tank.setFluid(a <= 0 ? FluidStack.EMPTY : new FluidStack(ModFluids.COLD_AIR.get(), a));
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        a.add(Component.translatable("create_winter.goggles.cold_air", tank.getFluidAmount(), CAPACITY).withStyle(ChatFormatting.AQUA));
        return true;
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        if (a.contains("Tank")) tank.readFromNBT(a.getCompound("Tank"));
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        CompoundTag b = new CompoundTag();
        tank.writeToNBT(b);
        a.put("Tank", b);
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
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> a, @Nullable Direction b) {
        if (a == ForgeCapabilities.FLUID_HANDLER) return cap.cast();
        return super.getCapability(a, b);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        cap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        cap = LazyOptional.of(() -> tank);
    }
}