package com.wtz.createwinter.block;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class IncenseBlockEntity extends BlockEntity {
    public static final int BURN_TIME = 600;

    public IncenseBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.INCENSE_ENTITY.get(), a, b);
    }

    public int getTimer() {
        return timer;
    }

    public void setTimer(int a) {
        timer = Math.max(0, a);
        setChanged();
    }

    private int timer;
    private int tint = 0xE8A6CF;
    private String tone = "";

    public int getTint() {
        return tint;
    }

    public String getTone() {
        return tone;
    }

    public void setScent(int a, String b) {
        tint = a;
        tone = b == null ? "" : b;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    public static void tick(Level a, BlockPos b, BlockState c, IncenseBlockEntity d) {
        if (!c.getValue(IncenseBlock.LIT)) {
            if (d.timer != 0) {
                d.timer = 0;
                d.setChanged();
            }
            return;
        }
        d.timer++;
        if (a.getGameTime() % 20 == 0) {
            var e = a.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class, new net.minecraft.world.phys.AABB(b).inflate(4.0));
            for (var f : e) {
                f.addEffect(new net.minecraft.world.effect.MobEffectInstance(com.wtz.createwinter.registry.ModEffects.FRAGRANCE.get(), 100, 0, true, false));
                if ("frost".equals(d.tone)) {
                    f.addEffect(new net.minecraft.world.effect.MobEffectInstance(com.wtz.createwinter.registry.ModEffects.COLD_RESIST.get(), 100, 0, true, false));
                } else if ("flame".equals(d.tone)) {
                    f.addEffect(new net.minecraft.world.effect.MobEffectInstance(com.wtz.createwinter.registry.ModEffects.WARMTH.get(), 100, 0, true, false));
                } else if ("pink".equals(d.tone)) {
                    f.addEffect(new net.minecraft.world.effect.MobEffectInstance(com.wtz.createwinter.registry.ModEffects.SOBER.get(), 80, 0, true, false));
                } else if ("gold".equals(d.tone)) {
                    f.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 80, 0, true, false));
                } else if ("blue".equals(d.tone)) {
                    f.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DIG_SPEED, 80, 0, true, false));
                }
            }
            d.setChanged();
        }
        if (d.timer >= BURN_TIME) {
            d.timer = 0;
            a.setBlockAndUpdate(b, c.setValue(IncenseBlock.LIT, false));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.putInt("Timer", timer);
        a.putInt("Tint", tint);
        a.putString("Tone", tone);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        timer = a.getInt("Timer");
        tint = a.contains("Tint") ? a.getInt("Tint") : 0xE8A6CF;
        tone = a.getString("Tone");
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}