package com.wtz.createwinter.block;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class BrazierBlockEntity extends BlockEntity {
    public BrazierBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.BRAZIER_ENTITY.get(), a, b);
    }

    public static void tick(Level a, BlockPos b, BlockState c, BrazierBlockEntity d) {
        if (!c.getValue(BrazierBlock.LIT)) return;
        if (a.getGameTime() % 20 != 0) return;
        for (Player e : a.getEntitiesOfClass(Player.class, new AABB(b).inflate(7.0))) {
            e.addEffect(new MobEffectInstance(ModEffects.WARMTH.get(), 100, 0, true, false));
            if (e.getTicksFrozen() > 0) e.setTicksFrozen(Math.max(0, e.getTicksFrozen() - 40));
        }
    }
}