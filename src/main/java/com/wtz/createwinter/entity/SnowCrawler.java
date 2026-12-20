package com.wtz.createwinter.entity;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SnowCrawler extends IceSled {
    public SnowCrawler(EntityType<?> a, Level b) {
        super(a, b);
        setMaxUpStep(1.25f);
        setChest(true);
    }

    public SnowCrawler(Level a, double b, double c, double d) {
        this(ModEntities.SNOW_CRAWLER.get(), a);
        setPos(b, c, d);
    }

    @Override
    public boolean hasChest() {
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag a) {
        super.readAdditionalSaveData(a);
        setChest(true);
    }

    private boolean onSnow() {
        BlockState a = level().getBlockState(blockPosition().below());
        return a.is(Blocks.SNOW) || a.is(Blocks.SNOW_BLOCK) || a.is(Blocks.POWDER_SNOW) || a.is(Blocks.ICE) || a.is(Blocks.PACKED_ICE) || a.is(Blocks.BLUE_ICE) || a.is(Blocks.FROSTED_ICE);
    }

    @Override
    protected double topSpeed(boolean a) {
        if (onSnow()) return a ? 0.72 : 0.22;
        if (onGround()) return a ? 0.58 : 0.18;
        return a ? 0.30 : 0.12;
    }

    @Override
    protected double accelStep(boolean a) {
        if (onSnow()) return a ? 0.11 : 0.045;
        return a ? 0.09 : 0.035;
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.44;
    }

    @Override
    protected ItemStack dropStack() {
        return new ItemStack(ModBlocks.SNOW_CRAWLER.get());
    }
}
