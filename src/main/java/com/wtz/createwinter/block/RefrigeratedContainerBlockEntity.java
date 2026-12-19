package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.item.Perishables;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import java.util.List;

public class RefrigeratedContainerBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    public static final int CAPACITY = 4000;
    public static final int SLOTS = 27;
    private int cold;
    public final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int a, ItemStack b) {
            return Perishables.is(b);
        }

        @Override
        protected void onContentsChanged(int a) {
            setChanged();
        }
    };
    private LazyOptional<IItemHandler> cap = LazyOptional.of(() -> inventory);
    private final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        public boolean isFluidValid(FluidStack a) {
            return a.getFluid() == ModFluids.COLD_AIR.get();
        }

        @Override
        protected void onContentsChanged() {
            cold = Math.max(0, Math.min(CAPACITY, tank.getFluidAmount()));
            setChanged();
            if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    };
    private LazyOptional<IFluidHandler> fluidCap = LazyOptional.of(() -> tank);

    public RefrigeratedContainerBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.REFRIGERATED_CONTAINER_ENTITY.get(), a, b);
    }

    public int getCold() {
        return cold;
    }

    public void setCold(int a) {
        cold = Math.max(0, Math.min(CAPACITY, a));
        FluidStack f = cold <= 0 ? FluidStack.EMPTY : new FluidStack(ModFluids.COLD_AIR.get(), cold);
        if (tank.getFluidAmount() != cold || tank.getFluid().getFluid() != f.getFluid()) tank.setFluid(f);
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public int addCold(int a) {
        int b = Math.min(CAPACITY, cold + Math.max(0, a));
        int c = b - cold;
        if (c > 0) setCold(b);
        return c;
    }

    public int drainCold(int a) {
        int b = Math.min(cold, Math.max(0, a));
        if (b > 0) setCold(cold - b);
        return b;
    }

    public static void tick(net.minecraft.world.level.Level a, BlockPos b, BlockState c, RefrigeratedContainerBlockEntity d) {
        if (a == null || a.isClientSide || a.getGameTime() % 20 != 0 || d.cold <= 0) return;
        d.setCold(d.cold - 1);
        for (int i = 0; i < d.inventory.getSlots(); i++) {
            ItemStack e = d.inventory.getStackInSlot(i);
            if (!e.isEmpty()) Perishables.preserve(e);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        a.add(Component.translatable("create_winter.goggles.container_cold", cold, CAPACITY).withStyle(ChatFormatting.AQUA));
        a.add(Component.translatable("create_winter.goggles.container_state", cold > 0 ? Component.translatable("create_winter.goggles.container_fresh") : Component.translatable("create_winter.goggles.container_stale")).withStyle(cold > 0 ? ChatFormatting.YELLOW : ChatFormatting.RED));
        int c = 0;
        for (int i = 0; i < inventory.getSlots(); i++) if (!inventory.getStackInSlot(i).isEmpty()) c += inventory.getStackInSlot(i).getCount();
        a.add(Component.translatable("create_winter.goggles.container_items", c).withStyle(ChatFormatting.WHITE));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.putInt("ColdAir", cold);
        a.put("Inventory", inventory.serializeNBT());
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        cold = a.getInt("ColdAir");
        inventory.deserializeNBT(a.getCompound("Inventory"));
        tank.setFluid(cold <= 0 ? FluidStack.EMPTY : new FluidStack(ModFluids.COLD_AIR.get(), cold));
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

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> a, @Nullable Direction b) {
        if (a == ForgeCapabilities.ITEM_HANDLER) return cap.cast();
        if (a == ForgeCapabilities.FLUID_HANDLER) return fluidCap.cast();
        return super.getCapability(a, b);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        cap.invalidate();
        fluidCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        cap = LazyOptional.of(() -> inventory);
        fluidCap = LazyOptional.of(() -> tank);
    }
}