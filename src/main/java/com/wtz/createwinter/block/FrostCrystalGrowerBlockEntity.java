package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import java.util.List;

public class FrostCrystalGrowerBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    public static final int CAPACITY = 2000;
    public static final int PROGRESS_MAX = 200;
    public static final int COLD_PER_TICK = 2;
    public static final int WATER_PER_TICK = 1;
    private final ColdWaterTanks tanks = new ColdWaterTanks(CAPACITY, this::changed);
    private final Handler inv = new Handler();
    private LazyOptional<IFluidHandler> fluidCap = LazyOptional.of(() -> tanks);
    private LazyOptional<ItemStackHandler> itemCap = LazyOptional.of(() -> inv);
    private int snowCharge;
    private int progress;
    private boolean active;
    private int syncTick;

    public FrostCrystalGrowerBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.FROST_CRYSTAL_GROWER_ENTITY.get(), a, b);
    }

    public class Handler extends ItemStackHandler {
        public Handler() {
            super(2);
        }

        @Override
        public boolean isItemValid(int a, ItemStack b) {
            if (a != 0) return false;
            return b.is(Items.SNOWBALL) || b.is(Items.SNOW) || b.is(Items.SNOW_BLOCK);
        }

        @Override
        protected void onContentsChanged(int a) {
            changed();
        }
    }

    public ColdWaterTanks getTanks() {
        return tanks;
    }

    public ItemStackHandler getInventory() {
        return inv;
    }

    public int getSnowCharge() {
        return snowCharge;
    }

    public int getProgress() {
        return progress;
    }

    public boolean isActive() {
        return active;
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public static void tick(Level a, BlockPos b, BlockState c, FrostCrystalGrowerBlockEntity d) {
        d.tick();
    }

    private boolean canOutput() {
        ItemStack a = inv.getStackInSlot(1);
        return a.isEmpty() || (a.is(ModBlocks.FROST_CRYSTAL.get()) && a.getCount() < a.getMaxStackSize());
    }

    private boolean hasWaterSource() {
        return tanks.getWater() >= WATER_PER_TICK || snowCharge > 0 || inv.getStackInSlot(0).getCount() > 0;
    }

    private void tick() {
        if (level == null || level.isClientSide) return;
        boolean a = tanks.getCold() >= COLD_PER_TICK && canOutput() && hasWaterSource();
        if (a) {
            tanks.drainCold(COLD_PER_TICK);
            if (tanks.getWater() >= WATER_PER_TICK) {
                tanks.drainWater(WATER_PER_TICK);
            } else {
                if (snowCharge <= 0) consumeSnow();
                if (snowCharge > 0) snowCharge--;
            }
            progress++;
            if (progress >= PROGRESS_MAX) {
                progress = 0;
                ItemStack b = inv.getStackInSlot(1);
                if (b.isEmpty()) inv.setStackInSlot(1, new ItemStack(ModBlocks.FROST_CRYSTAL.get()));
                else b.grow(1);
                if (level instanceof ServerLevel c) {
                    c.sendParticles(ParticleTypes.SNOWFLAKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, 10, 0.25, 0.2, 0.25, 0.02);
                }
                level.playSound(null, worldPosition, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.5f, 1.5f);
            }
        }
        if (a != active) {
            active = a;
            changed();
        } else if (a && ++syncTick >= 5) {
            syncTick = 0;
            changed();
        }
    }

    private void consumeSnow() {
        ItemStack a = inv.getStackInSlot(0);
        if (a.isEmpty()) return;
        if (a.is(Items.SNOW_BLOCK)) snowCharge += 400;
        else snowCharge += 100;
        a.shrink(1);
        if (a.isEmpty()) inv.setStackInSlot(0, ItemStack.EMPTY);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        a.add(Component.translatable("create_winter.goggles.cold_air", tanks.getCold(), CAPACITY).withStyle(ChatFormatting.AQUA));
        a.add(Component.translatable("create_winter.goggles.water", tanks.getWater(), CAPACITY).withStyle(ChatFormatting.BLUE));
        a.add(Component.translatable("create_winter.goggles.snow_charge", snowCharge).withStyle(ChatFormatting.GRAY));
        a.add(Component.translatable("create_winter.goggles.progress", (int) (progress * 100f / PROGRESS_MAX)).withStyle(ChatFormatting.YELLOW));
        a.add(Component.translatable(active ? "create_winter.goggles.working" : "create_winter.goggles.idle").withStyle(active ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        return true;
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        if (a.contains("Cold")) tanks.cold.readFromNBT(a.getCompound("Cold"));
        if (a.contains("Water")) tanks.water.readFromNBT(a.getCompound("Water"));
        if (a.contains("Inv")) inv.deserializeNBT(a.getCompound("Inv"));
        snowCharge = a.getInt("SnowCharge");
        progress = a.getInt("Progress");
        active = a.getBoolean("Active");
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        CompoundTag b = new CompoundTag();
        tanks.cold.writeToNBT(b);
        a.put("Cold", b);
        CompoundTag c = new CompoundTag();
        tanks.water.writeToNBT(c);
        a.put("Water", c);
        a.put("Inv", inv.serializeNBT());
        a.putInt("SnowCharge", snowCharge);
        a.putInt("Progress", progress);
        a.putBoolean("Active", active);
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
        if (a == ForgeCapabilities.FLUID_HANDLER) return fluidCap.cast();
        if (a == ForgeCapabilities.ITEM_HANDLER) return itemCap.cast();
        return super.getCapability(a, b);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidCap.invalidate();
        itemCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        fluidCap = LazyOptional.of(() -> tanks);
        itemCap = LazyOptional.of(() -> inv);
    }
}