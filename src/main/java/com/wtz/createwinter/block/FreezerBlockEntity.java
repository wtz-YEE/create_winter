package com.wtz.createwinter.block;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.wtz.createwinter.recipe.FreezingRecipe;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import com.wtz.createwinter.registry.ModRecipes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

public class FreezerBlockEntity extends KineticBlockEntity {
    public static final float REQUIRED = 10240f;
    public static final int COLD_COST = 100;
    private float progress;
    private boolean running;
    private int syncTick;
    private final Handler inv = new Handler();
    private final Tank tank = new Tank();
    private LazyOptional<ItemStackHandler> itemCap = LazyOptional.of(() -> inv);
    private LazyOptional<IFluidHandler> fluidCap = LazyOptional.of(() -> tank);

    public FreezerBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.FREEZER_ENTITY.get(), a, b);
    }

    public class Handler extends ItemStackHandler {
        public Handler() {
            super(2);
        }

        @Override
        protected void onContentsChanged(int a) {
            setChanged();
            if (level != null && !level.isClientSide) sendData();
        }

        @Override
        public boolean isItemValid(int a, ItemStack b) {
            return a == 0;
        }
    }

    public class Tank extends FluidTank {
        public Tank() {
            super(1000);
        }

        @Override
        public boolean isFluidValid(FluidStack a) {
            return a.getFluid() == ModFluids.COLD_AIR.get();
        }

        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide) sendData();
        }
    }

    public ItemStackHandler getInventory() {
        return inv;
    }

    public FluidTank getTank() {
        return tank;
    }

    public float getProgress() {
        return progress;
    }

    public boolean isRunning() {
        return running;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;
        float a = Math.abs(getSpeed());
        boolean b = a > 0 && !isOverStressed() && tank.getFluidAmount() >= COLD_COST && tank.getFluid().getFluid() == ModFluids.COLD_AIR.get();
        FreezingRecipe c = null;
        if (b) {
            c = level.getRecipeManager().getRecipeFor(ModRecipes.FREEZING_TYPE.get(), new SimpleContainer(inv.getStackInSlot(0)), level).orElse(null);
        }
        boolean d = false;
        if (c != null) {
            ItemStack e = c.assemble(new SimpleContainer(inv.getStackInSlot(0)), level.registryAccess());
            ItemStack f = inv.getStackInSlot(1);
            if (f.isEmpty() || (ItemStack.isSameItemSameTags(f, e) && f.getCount() + e.getCount() <= f.getMaxStackSize())) {
                d = true;
                progress += a;
                if (progress >= REQUIRED) {
                    progress = 0;
                    ItemStack g = inv.getStackInSlot(0).copy();
                    g.shrink(1);
                    inv.setStackInSlot(0, g.isEmpty() ? ItemStack.EMPTY : g);
                    if (f.isEmpty()) inv.setStackInSlot(1, e.copy());
                    else inv.getStackInSlot(1).grow(e.getCount());
                    tank.drain(COLD_COST, IFluidHandler.FluidAction.EXECUTE);
                    if (level instanceof ServerLevel h) {
                        h.sendParticles(ParticleTypes.SNOWFLAKE, worldPosition.getX() + 0.5, worldPosition.getY() + 0.8, worldPosition.getZ() + 0.5, 12, 0.25, 0.2, 0.25, 0.02);
                    }
                }
            }
        }
        if (!d) progress = Math.max(0, progress - Math.max(1f, a * 0.5f));
        if (d != running) {
            running = d;
            sendData();
        }
        if (++syncTick >= 5) {
            syncTick = 0;
            if (running || progress > 0) sendData();
        }
    }

    @Override
    public float calculateStressApplied() {
        lastStressApplied = 4.0f;
        return lastStressApplied;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        super.addToGoggleTooltip(a, b);
        a.add(Component.translatable("create_winter.goggles.cold_air", tank.getFluidAmount(), 1000).withStyle(ChatFormatting.AQUA));
        a.add(Component.translatable("create_winter.goggles.progress", (int) (progress / REQUIRED * 100)).withStyle(ChatFormatting.YELLOW));
        a.add(Component.translatable(running ? "create_winter.goggles.working" : "create_winter.goggles.idle").withStyle(running ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag a, boolean b) {
        super.write(a, b);
        a.put("Inv", inv.serializeNBT());
        CompoundTag c = new CompoundTag();
        tank.writeToNBT(c);
        a.put("Tank", c);
        a.putFloat("Progress", progress);
        a.putBoolean("Running", running);
    }

    @Override
    protected void read(CompoundTag a, boolean b) {
        super.read(a, b);
        if (a.contains("Inv")) inv.deserializeNBT(a.getCompound("Inv"));
        if (a.contains("Tank")) tank.readFromNBT(a.getCompound("Tank"));
        progress = a.getFloat("Progress");
        running = a.getBoolean("Running");
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> a, @Nullable Direction b) {
        if (a == ForgeCapabilities.ITEM_HANDLER) return itemCap.cast();
        if (a == ForgeCapabilities.FLUID_HANDLER) return fluidCap.cast();
        return super.getCapability(a, b);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemCap.invalidate();
        fluidCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        itemCap = LazyOptional.of(() -> inv);
        fluidCap = LazyOptional.of(() -> tank);
    }
}