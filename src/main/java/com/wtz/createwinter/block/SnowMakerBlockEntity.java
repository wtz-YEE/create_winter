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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;

import javax.annotation.Nullable;
import java.util.List;

public class SnowMakerBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    public static final int CAPACITY = 2000;
    public static final int COLD_COST = 5;
    public static final int WATER_COST = 5;
    public static final int RANGE = 4;
    public static final int INTERVAL = 10;
    private final ColdWaterTanks tanks = new ColdWaterTanks(CAPACITY, this::changed);
    private LazyOptional<IFluidHandler> cap = LazyOptional.of(() -> tanks);
    private int width = 3;
    private boolean powder;
    private int cursor;
    private int timer;
    private boolean active;

    public SnowMakerBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.SNOW_MAKER_ENTITY.get(), a, b);
    }

    public ColdWaterTanks getTanks() {
        return tanks;
    }

    public int getWidth() {
        return width;
    }

    public boolean isPowder() {
        return powder;
    }

    public boolean isActive() {
        return active;
    }

    public void cycleWidth() {
        width = switch (width) {
            case 3 -> 5;
            case 5 -> 7;
            case 7 -> 1;
            default -> 3;
        };
        changed();
    }

    public void togglePowder() {
        powder = !powder;
        changed();
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public static void tick(Level a, BlockPos b, BlockState c, SnowMakerBlockEntity d) {
        d.tick();
    }

    private void tick() {
        if (level == null || level.isClientSide) return;
        if (--timer > 0) return;
        timer = INTERVAL;
        if (tanks.getCold() < COLD_COST || tanks.getWater() < WATER_COST) {
            setActive(false);
            return;
        }
        boolean a = placeOne();
        if (a) {
            tanks.drainCold(COLD_COST);
            tanks.drainWater(WATER_COST);
        }
        setActive(a);
    }

    private void setActive(boolean a) {
        if (active == a) return;
        active = a;
        changed();
    }

    private boolean placeOne() {
        int a = cursor++;
        int b = width * RANGE;
        if (cursor >= b) cursor = 0;
        int c = a / width + 1;
        int d = a % width - width / 2;
        Direction e = getBlockState().getValue(SnowMakerBlock.FACING);
        Direction f = e.getClockWise();
        BlockPos g = worldPosition.relative(e, c).relative(f, d);
        if (!level.hasChunkAt(g)) return false;
        BlockState h = level.getBlockState(g);
        BlockPos i = g.below();
        BlockState j = level.getBlockState(i);
        if (!j.isSolidRender(level, i)) return false;
        if (powder) {
            if (!h.isAir()) return false;
            level.setBlockAndUpdate(g, Blocks.POWDER_SNOW.defaultBlockState());
            play(g);
            return true;
        }
        if (h.is(Blocks.SNOW)) {
            int k = h.getValue(SnowLayerBlock.LAYERS);
            if (k >= 8) return false;
            level.setBlockAndUpdate(g, h.setValue(SnowLayerBlock.LAYERS, k + 1));
            play(g);
            return true;
        }
        if (!h.isAir()) return false;
        level.setBlockAndUpdate(g, Blocks.SNOW.defaultBlockState());
        play(g);
        return true;
    }

    private void play(BlockPos a) {
        level.playSound(null, a, SoundEvents.SNOW_PLACE, SoundSource.BLOCKS, 0.4f, 1.2f);
        if (level instanceof ServerLevel b) {
            b.sendParticles(ParticleTypes.SNOWFLAKE, a.getX() + 0.5, a.getY() + 0.5, a.getZ() + 0.5, 2, 0.2, 0.2, 0.2, 0.01);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        a.add(Component.translatable("create_winter.goggles.cold_air", tanks.getCold(), CAPACITY).withStyle(ChatFormatting.AQUA));
        a.add(Component.translatable("create_winter.goggles.water", tanks.getWater(), CAPACITY).withStyle(ChatFormatting.BLUE));
        a.add(Component.translatable("create_winter.goggles.snow_maker_width", width, Component.translatable(powder ? "message.create_winter.snow_maker.powder" : "message.create_winter.snow_maker.layer")).withStyle(ChatFormatting.GRAY));
        a.add(Component.translatable(active ? "create_winter.goggles.working" : "create_winter.goggles.idle").withStyle(active ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        return true;
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        if (a.contains("Cold")) tanks.cold.readFromNBT(a.getCompound("Cold"));
        if (a.contains("Water")) tanks.water.readFromNBT(a.getCompound("Water"));
        width = a.contains("Width") ? a.getInt("Width") : 3;
        powder = a.getBoolean("Powder");
        cursor = a.getInt("Cursor");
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
        a.putInt("Width", width);
        a.putBoolean("Powder", powder);
        a.putInt("Cursor", cursor);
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
        cap = LazyOptional.of(() -> tanks);
    }
}