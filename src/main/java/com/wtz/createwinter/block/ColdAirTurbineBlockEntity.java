package com.wtz.createwinter.block;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.wtz.createwinter.WinterConfig;
import com.wtz.createwinter.item.FrostTurbineBladeItem;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import java.util.List;

public class ColdAirTurbineBlockEntity extends GeneratingKineticBlockEntity implements ColdEmitter {
    private final Tank tank = new Tank();
    private final Handler inv = new Handler();
    private LazyOptional<IFluidHandler> fluidCap = LazyOptional.of(() -> tank);
    private LazyOptional<ItemStackHandler> itemCap = LazyOptional.of(() -> inv);
    private int heat;
    private float env = 1f;
    private int scanTick;
    private int coldTick;
    private int cooldown;
    private float lastSpeed = -1f;
    private float lastCap = -1f;

    public ColdAirTurbineBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.COLD_AIR_TURBINE_ENTITY.get(), a, b);
    }

    public class Tank extends FluidTank {
        public Tank() {
            super(WinterConfig.TURBINE_TANK_CAPACITY.get());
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

    public class Handler extends ItemStackHandler {
        public Handler() {
            super(1);
        }

        @Override
        public boolean isItemValid(int a, ItemStack b) {
            return b.getItem() instanceof FrostTurbineBladeItem;
        }

        @Override
        protected void onContentsChanged(int a) {
            setChanged();
            if (level != null && !level.isClientSide) {
                sendData();
                updateGeneratedRotation();
            }
        }
    }

    public ItemStackHandler getInventory() {
        return inv;
    }

    public FluidTank getTank() {
        return tank;
    }

    public ItemStack getBlade() {
        return inv.getStackInSlot(0);
    }

    public void setBlade(ItemStack a) {
        inv.setStackInSlot(0, a);
    }

    public int getTier() {
        ItemStack a = getBlade();
        return a.getItem() instanceof FrostTurbineBladeItem b ? b.getTier() : 0;
    }

    public int getHeat() {
        return heat;
    }

    @Override
    public int getColdRange() {
        return 5;
    }

    @Override
    public float getColdStrength() {
        return getGeneratedSpeed() > 0 ? 0.5f : 0f;
    }

    public float getEnvironmentEfficiency() {
        return env;
    }

    private float nominalSpeed() {
        int a = getTier();
        return a <= 0 ? 0f : 16f + 8f * (a - 1);
    }

    private float baseCapacity() {
        return switch (getTier()) {
            case 1 -> 100f;
            case 2 -> 220f;
            case 3 -> 480f;
            default -> 0f;
        };
    }

    private float heatMultiplier() {
        return heat >= 2 ? 1.35f : 1.0f;
    }

    private float ratedCapacity() {
        return baseCapacity() * heatMultiplier() * env * WinterConfig.TURBINE_EFFICIENCY.get().floatValue();
    }

    public int getColdUsePerSecond() {
        int a = getTier();
        if (a <= 0 || heat <= 0) return 0;
        float b = nominalSpeed();
        float c = ratedCapacity() * b / WinterConfig.TURBINE_STRESS_PER_COLD.get().floatValue();
        int d = Math.max(WinterConfig.TURBINE_MIN_COLD_USE.get(), Math.round(c));
        return Math.max(1, d);
    }

    @Override
    public float getGeneratedSpeed() {
        int a = getTier();
        if (a <= 0 || heat <= 0 || cooldown > 0) return 0f;
        if (tank.getFluid().getFluid() != ModFluids.COLD_AIR.get()) return 0f;
        if (tank.getFluidAmount() < Math.max(1, WinterConfig.TURBINE_STARTUP_COLD.get())) return 0f;
        return nominalSpeed();
    }

    @Override
    public float calculateAddedStressCapacity() {
        if (getGeneratedSpeed() == 0) {
            lastCapacityProvided = 0;
            return 0;
        }
        float a = ratedCapacity();
        lastCapacityProvided = a;
        return a;
    }

    @Override
    public float calculateStressApplied() {
        lastStressApplied = 0;
        return 0;
    }

    private void scan() {
        int a = 0;
        BlockPos b = worldPosition.below();
        a = Math.max(a, heatAt(b));
        for (Direction c : Direction.Plane.HORIZONTAL) {
            a = Math.max(a, heatAt(worldPosition.relative(c)));
        }
        heat = a;
        float d = level.getBiome(worldPosition).value().getBaseTemperature();
        float e = 0.7f + 0.3f * Mth.clamp(d / 0.8f, 0f, 1f);
        if (level.isRaining() && level.canSeeSky(worldPosition.above())) e = Math.max(0.7f, e - 0.05f);
        env = Mth.clamp(e, 0.7f, 1f);
    }

    private int heatAt(BlockPos a) {
        if (level == null || !level.hasChunkAt(a)) return 0;
        BlockState b = level.getBlockState(a);
        if (b.getBlock() instanceof FrostBurnerBlock) return 0;
        if (b.getBlock() instanceof BlazeBurnerBlock) {
            BlazeBurnerBlock.HeatLevel c = b.getValue(BlazeBurnerBlock.HEAT_LEVEL);
            if (c == BlazeBurnerBlock.HeatLevel.SEETHING) return 2;
            if (c != BlazeBurnerBlock.HeatLevel.NONE) return 1;
            return 0;
        }
        if (b.getFluidState().is(Fluids.LAVA)) return 2;
        if (b.is(Blocks.MAGMA_BLOCK) || b.is(Blocks.LAVA)) return 2;
        if (b.is(Blocks.FIRE) || b.is(Blocks.SOUL_FIRE)) return 1;
        if (b.getBlock() instanceof CampfireBlock && b.getValue(CampfireBlock.LIT)) return 1;
        return 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;
        if (--scanTick <= 0) {
            scanTick = 20;
            scan();
        }
        if (cooldown > 0) cooldown--;
        float a = getGeneratedSpeed();
        if (a == 0 && lastSpeed > 0 && cooldown <= 0) cooldown = WinterConfig.TURBINE_COOLDOWN_TICKS.get();
        float b = calculateAddedStressCapacity();
        if (a != lastSpeed || b != lastCap) {
            lastSpeed = a;
            lastCap = b;
            updateGeneratedRotation();
            sendData();
        }
        if (a > 0) {
            coldTick++;
            if (coldTick >= 20) {
                coldTick = 0;
                int c = getColdUsePerSecond();
                if (c > 0) {
                    if (tank.getFluidAmount() < c) {
                        tank.drain(tank.getFluidAmount(), IFluidHandler.FluidAction.EXECUTE);
                        cooldown = WinterConfig.TURBINE_COOLDOWN_TICKS.get();
                    } else {
                        int d = tank.drain(c, IFluidHandler.FluidAction.EXECUTE).getAmount();
                        if (d > 0 && level instanceof ServerLevel e && e.random.nextFloat() < 0.5f) {
                            Direction f = getBlockState().getValue(ColdAirTurbineBlock.FACING);
                            BlockPos g = worldPosition.relative(f.getOpposite());
                            e.sendParticles(ParticleTypes.SNOWFLAKE, g.getX() + 0.5, g.getY() + 0.6, g.getZ() + 0.5, 3, 0.25, 0.25, 0.25, 0.01);
                        }
                        if (tank.getFluidAmount() < WinterConfig.TURBINE_STARTUP_COLD.get()) {
                            cooldown = WinterConfig.TURBINE_COOLDOWN_TICKS.get();
                        }
                    }
                }
            }
        } else {
            coldTick = 0;
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        super.addToGoggleTooltip(a, b);
        a.add(Component.translatable("create_winter.goggles.cold_air", tank.getFluidAmount(), tank.getCapacity()).withStyle(ChatFormatting.AQUA));
        a.add(Component.translatable("create_winter.goggles.turbine_use", getColdUsePerSecond()).withStyle(ChatFormatting.GRAY));
        int c = Math.round(Math.abs(calculateAddedStressCapacity() * getGeneratedSpeed()));
        a.add(Component.translatable("create_winter.goggles.turbine_output", c, (int) Math.abs(getGeneratedSpeed())).withStyle(ChatFormatting.AQUA));
        a.add(Component.translatable("create_winter.goggles.turbine_heat", Component.translatable("create_winter.turbine.heat." + heat)).withStyle(heat > 0 ? ChatFormatting.GREEN : ChatFormatting.RED));
        a.add(Component.translatable("create_winter.goggles.turbine_env", (int) Math.round(env * 100)).withStyle(ChatFormatting.BLUE));
        a.add(Component.translatable("create_winter.goggles.turbine_blade", getTier()).withStyle(getTier() > 0 ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag a, boolean b) {
        super.write(a, b);
        CompoundTag c = new CompoundTag();
        tank.writeToNBT(c);
        a.put("Tank", c);
        a.put("Inv", inv.serializeNBT());
        a.putInt("Heat", heat);
        a.putFloat("Env", env);
        a.putInt("TurbineCooldown", cooldown);
    }

    @Override
    protected void read(CompoundTag a, boolean b) {
        super.read(a, b);
        if (a.contains("Tank")) tank.readFromNBT(a.getCompound("Tank"));
        if (a.contains("Inv")) inv.deserializeNBT(a.getCompound("Inv"));
        heat = a.getInt("Heat");
        env = a.contains("Env") ? a.getFloat("Env") : 1f;
        cooldown = a.getInt("TurbineCooldown");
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
        fluidCap = LazyOptional.of(() -> tank);
        itemCap = LazyOptional.of(() -> inv);
    }
}