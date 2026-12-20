package com.wtz.createwinter.entity;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class GlacierDrill extends ColdAirHovercraft {
    public GlacierDrill(EntityType<?> a, Level b) {
        super(a, b);
        setMaxUpStep(1.0f);
    }

    public GlacierDrill(Level a, double b, double c, double d) {
        this(ModEntities.GLACIER_DRILL.get(), a);
        setPos(b, c, d);
    }

    private static boolean breakable(BlockState a) {
        Block b = a.getBlock();
        return a.is(Blocks.ICE) || a.is(Blocks.PACKED_ICE) || a.is(Blocks.BLUE_ICE) || a.is(Blocks.FROSTED_ICE) || a.is(Blocks.SNOW) || a.is(Blocks.SNOW_BLOCK) || a.is(Blocks.POWDER_SNOW) || a.is(Blocks.STONE) || a.is(Blocks.COBBLESTONE) || a.is(Blocks.DEEPSLATE) || a.is(Blocks.ANDESITE) || a.is(Blocks.DIORITE) || a.is(Blocks.GRANITE) || a.is(Blocks.TUFF) || b == ModBlocks.ICE_BRICKS.get() || b == ModBlocks.FROST_BRICKS.get();
    }

    @Override
    protected double topSpeed(boolean a) {
        return a ? 0.44 : 0.13;
    }

    @Override
    protected double accelStep(boolean a) {
        return a ? 0.08 : 0.03;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (tickCount % 6 != 0) return;
        Player p = getControllingPassenger() instanceof Player q ? q : null;
        if (p == null) return;
        boolean moving = Math.abs(p.zza) > 0.05f || Math.abs(p.xxa) > 0.05f;
        if (!moving) return;
        if (getColdAir() <= 0) return;
        Direction d = Direction.fromYRot(getYRot());
        BlockPos base = blockPosition().relative(d, 2);
        int broken = 0;
        for (int x = -1; x <= 1; x++) {
            for (int y = 0; y <= 1; y++) {
                BlockPos t = switch (d) {
                    case NORTH, SOUTH -> base.offset(x, y, 0);
                    case EAST, WEST -> base.offset(0, y, x);
                    default -> base.offset(0, y, 0);
                };
                if (!level().hasChunkAt(t)) continue;
                BlockState s = level().getBlockState(t);
                if (breakable(s)) {
                    level().destroyBlock(t, true, this);
                    broken++;
                }
            }
        }
        if (broken > 0) {
            setColdAir(Math.max(0, getColdAir() - Math.max(1, broken / 3)));
            level().playSound(null, getX(), getY(), getZ(), net.minecraft.sounds.SoundEvents.GRINDSTONE_USE, net.minecraft.sounds.SoundSource.NEUTRAL, 0.7f, 0.8f);
        }
    }

    @Override
    public boolean hurt(DamageSource a, float b) {
        if (level().isClientSide || isInvulnerableTo(a)) return false;
        if (b <= 0 || !getPassengers().isEmpty()) return false;
        if (!(a.getEntity() instanceof Player)) return false;
        discard();
        Block.popResource(level(), blockPosition(), new ItemStack(ModBlocks.GLACIER_DRILL.get()));
        return true;
    }
}
