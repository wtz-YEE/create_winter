package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class AuroraBeaconBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    public static final int CAPACITY = 2000;
    private int cold;

    public AuroraBeaconBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.AURORA_BEACON_ENTITY.get(), a, b);
    }

    public int getCold() {
        return cold;
    }

    public int addCold(int a) {
        int b = Math.min(CAPACITY, cold + Math.max(0, a));
        int c = b - cold;
        if (c > 0) {
            cold = b;
            sync();
        }
        return c;
    }

    public int drainCold(int a) {
        int b = Math.min(cold, Math.max(0, a));
        if (b > 0) {
            cold -= b;
            sync();
        }
        return b;
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public static void tick(Level a, BlockPos b, BlockState c, AuroraBeaconBlockEntity d) {
        if (a == null || a.getGameTime() % 20 != 0) return;
        if (!c.getValue(AuroraBeaconBlock.LIT) || d.cold <= 0) return;
        d.cold--;
        d.sync();
        int e = 5 + c.getValue(AuroraBeaconBlock.TIER) * 3;
        for (Player f : a.getEntitiesOfClass(Player.class, new AABB(b).inflate(e))) {
            if (!f.isSpectator()) f.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 80, 0, true, false));
        }
        if (a instanceof ServerLevel g) g.sendParticles(ParticleTypes.SNOWFLAKE, b.getX() + 0.5, b.getY() + 0.9, b.getZ() + 0.5, 4, 0.4, 0.3, 0.4, 0.01);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        int c = 5 + (level != null && level.getBlockState(worldPosition).getBlock() instanceof AuroraBeaconBlock ? level.getBlockState(worldPosition).getValue(AuroraBeaconBlock.TIER) * 3 : 0);
        a.add(Component.translatable("create_winter.goggles.aurora", cold, CAPACITY, c).withStyle(ChatFormatting.AQUA));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.putInt("Cold", cold);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        cold = a.getInt("Cold");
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