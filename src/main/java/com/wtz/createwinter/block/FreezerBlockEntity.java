package com.wtz.createwinter.block;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.wtz.createwinter.recipe.FreezingRecipe;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import com.wtz.createwinter.registry.ModRecipes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class FreezerBlockEntity extends KineticBlockEntity implements ColdEmitter {
    public static final float REQUIRED = 10240f;
    public static final int COLD_COST = 100;

    @Override
    public int getColdRange() {
        return 6;
    }

    @Override
    public float getColdStrength() {
        if (running) return 0.5f;
        return tank.getFluidAmount() > 0 ? 0.2f : 0f;
    }
    private float progress;
    private boolean running;
    private int syncTick;
    private final List<ItemStack> legacy = new ArrayList<>();
    private ItemStack lastIn = ItemStack.EMPTY;
    private FreezingRecipe cachedRecipe;
    private final SimpleContainer recipeContainer = new SimpleContainer(1);
    private int recipeRetry;
    private final Tank tank = new Tank();
    private LazyOptional<IFluidHandler> fluidCap = LazyOptional.of(() -> tank);

    public FreezerBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.FREEZER_ENTITY.get(), a, b);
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
        if (!legacy.isEmpty()) {
            for (ItemStack s : legacy) Block.popResource(level, worldPosition.above(), s);
            legacy.clear();
        }
        float a = Math.abs(getSpeed());
        boolean b = a > 0 && !isOverStressed() && tank.getFluidAmount() >= COLD_COST && tank.getFluid().getFluid() == ModFluids.COLD_AIR.get();
        DepotBlockEntity d = null;
        ItemStack in = ItemStack.EMPTY;
        FreezingRecipe c = null;
        if (b) {
            BlockEntity e = level.getBlockEntity(worldPosition.below(2));
            if (e instanceof DepotBlockEntity f) {
                d = f;
                in = f.getHeldItem();
                if (!in.isEmpty()) {
                    boolean changed = lastIn.isEmpty() || !ItemStack.isSameItemSameTags(lastIn, in);
                    if (changed) {
                        lastIn = in.copyWithCount(1);
                        recipeContainer.setItem(0, lastIn);
                        cachedRecipe = level.getRecipeManager().getRecipeFor(ModRecipes.FREEZING_TYPE.get(), recipeContainer, level).orElse(null);
                        recipeRetry = 0;
                    } else if (cachedRecipe == null ? ++recipeRetry >= 40 : ++recipeRetry >= 200) {
                        recipeRetry = 0;
                        recipeContainer.setItem(0, lastIn);
                        cachedRecipe = level.getRecipeManager().getRecipeFor(ModRecipes.FREEZING_TYPE.get(), recipeContainer, level).orElse(null);
                    }
                    c = cachedRecipe;
                } else {
                    lastIn = ItemStack.EMPTY;
                    cachedRecipe = null;
                }
            } else {
                lastIn = ItemStack.EMPTY;
                cachedRecipe = null;
            }
        }
        boolean run = c != null && d != null;
        if (run) {
            progress += a;
            if (progress >= REQUIRED) {
                progress = 0;
                ItemStack e = c.assemble(recipeContainer, level.registryAccess());
                tank.drain(COLD_COST, IFluidHandler.FluidAction.EXECUTE);
                ItemStack f = in.copy();
                f.shrink(1);
                if (f.isEmpty()) d.setHeldItem(e);
                else Block.popResource(level, worldPosition.below(2).above(), e);
                if (level instanceof ServerLevel h) {
                    h.sendParticles(ParticleTypes.SNOWFLAKE, worldPosition.getX() + 0.5, worldPosition.getY() - 1.2, worldPosition.getZ() + 0.5, 12, 0.3, 0.2, 0.3, 0.02);
                    h.playSound(null, worldPosition.below(), SoundEvents.POWDER_SNOW_PLACE, SoundSource.BLOCKS, 0.7f, 1.2f);
                }
            }
        }
        if (!run) progress = Math.max(0f, progress - Math.max(1f, a * 0.5f));
        if (run != running) {
            running = run;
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
        if (!running && progress <= 0) {
            a.add(Component.translatable("create_winter.goggles.freezer_hint").withStyle(ChatFormatting.DARK_GRAY));
        }
        return true;
    }

    @Override
    protected void write(CompoundTag a, boolean b) {
        super.write(a, b);
        CompoundTag c = new CompoundTag();
        tank.writeToNBT(c);
        a.put("Tank", c);
        a.putFloat("Progress", progress);
        a.putBoolean("Running", running);
    }

    @Override
    protected void read(CompoundTag a, boolean b) {
        super.read(a, b);
        if (a.contains("Inv")) {
            ListTag l = a.getCompound("Inv").getList("Items", 10);
            for (int i = 0; i < l.size(); i++) {
                ItemStack s = ItemStack.of(l.getCompound(i));
                if (!s.isEmpty()) legacy.add(s);
            }
        }
        if (a.contains("Tank")) tank.readFromNBT(a.getCompound("Tank"));
        progress = a.getFloat("Progress");
        running = a.getBoolean("Running");
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> a, @Nullable Direction b) {
        if (a == ForgeCapabilities.FLUID_HANDLER) return fluidCap.cast();
        return super.getCapability(a, b);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        fluidCap = LazyOptional.of(() -> tank);
    }
}