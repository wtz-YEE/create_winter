package com.wtz.createwinter.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ColdAirGunItem extends Item {
    public static final int CAPACITY = 1000;
    public static final int COLD_COST = 10;
    public static final int COOLDOWN = 10;
    public static final double RANGE = 6.0;

    public ColdAirGunItem(Properties a) {
        super(a);
    }

    public static int getColdAir(ItemStack a) {
        return a.getOrCreateTag().getInt("ColdAir");
    }

    public static void setColdAir(ItemStack a, int b) {
        a.getOrCreateTag().putInt("ColdAir", Mth.clamp(b, 0, CAPACITY));
    }

    public static int addColdAir(ItemStack a, int b) {
        int c = Math.max(0, Math.min(CAPACITY - getColdAir(a), b));
        if (c > 0) setColdAir(a, getColdAir(a) + c);
        return c;
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("tooltip.create_winter.cold_air_gun.tank", getColdAir(a), CAPACITY).withStyle(ChatFormatting.AQUA));
        c.add(Component.translatable("item.create_winter.cold_air_gun.desc", COLD_COST).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        if (!canSpray(b, d)) return InteractionResultHolder.fail(d);
        if (a.isClientSide) return InteractionResultHolder.success(d);
        if (!spray(b, d)) return InteractionResultHolder.fail(d);
        b.getCooldowns().addCooldown(this, COOLDOWN);
        return InteractionResultHolder.success(d);
    }

    public static boolean canSpray(Player a) {
        return canSpray(a, a.getMainHandItem());
    }

    public static boolean canSpray(Player a, ItemStack b) {
        if (b.getItem() instanceof ColdAirGunItem && getColdAir(b) >= COLD_COST) return true;
        ItemStack c = a.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        return ExoData.isPowered(c) && ExoData.getColdAir(c) >= COLD_COST;
    }

    public static boolean spray(Player a) {
        return spray(a, a.getMainHandItem());
    }

    public static boolean spray(Player a, ItemStack b) {
        return spray(a, b, 0);
    }

    public static boolean spray(Player a, ItemStack b, int extra) {
        if (!a.level().isClientSide) {
            if (b.getItem() instanceof ColdAirGunItem && getColdAir(b) >= COLD_COST) {
                setColdAir(b, getColdAir(b) - COLD_COST);
            } else {
                ItemStack c = a.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
                if (!ExoData.isPowered(c) || ExoData.getColdAir(c) < COLD_COST) return false;
                ExoData.setColdAir(c, ExoData.getColdAir(c) - COLD_COST);
                a.getInventory().setChanged();
            }
        }
        Level c = a.level();
        if (!(c instanceof ServerLevel d)) return true;
        a.getInventory().setChanged();
        Vec3 e = a.getEyePosition();
        Vec3 f = a.getViewVector(1f);
        double range = RANGE * (1.0 + 0.2 * Math.max(0, extra));
        BlockPos g = BlockPos.containing(e.add(f.scale(range)));
        Set<BlockPos> h = new HashSet<>();
        for (double i = 0.5; i <= range; i += 0.25) {
            Vec3 j = e.add(f.scale(i));
            BlockPos k = BlockPos.containing(j);
            if (!h.add(k) || !d.hasChunkAt(k)) continue;
            if (k.equals(g)) continue;
            BlockState l = d.getBlockState(k);
            if (l.is(Blocks.WATER)) {
                d.setBlockAndUpdate(k, Blocks.ICE.defaultBlockState());
            } else if (l.is(Blocks.LAVA)) {
                d.setBlockAndUpdate(k, l.getFluidState().isSource() ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.MAGMA_BLOCK.defaultBlockState());
            } else if (l.is(Blocks.FIRE) || l.is(Blocks.SOUL_FIRE)) {
                d.setBlockAndUpdate(k, Blocks.AIR.defaultBlockState());
            } else if (l.getBlock() instanceof com.wtz.createwinter.block.BrazierBlock && l.getValue(com.wtz.createwinter.block.BrazierBlock.LIT)) {
                d.setBlockAndUpdate(k, l.setValue(com.wtz.createwinter.block.BrazierBlock.LIT, false));
            } else if (l.getBlock() instanceof net.minecraft.world.level.block.CampfireBlock && l.getValue(net.minecraft.world.level.block.CampfireBlock.LIT)) {
                d.setBlockAndUpdate(k, l.setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false));
            } else if (l.isSolidRender(d, k) && d.getBlockState(k.above()).isAir() && d.random.nextFloat() < 0.35f) {
                d.setBlockAndUpdate(k.above(), Blocks.SNOW.defaultBlockState());
            }
        }
        if (d.hasChunkAt(g)) {
            BlockState l = d.getBlockState(g);
            if (l.is(Blocks.WATER)) d.setBlockAndUpdate(g, Blocks.ICE.defaultBlockState());
            else if (l.is(Blocks.LAVA)) d.setBlockAndUpdate(g, l.getFluidState().isSource() ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.MAGMA_BLOCK.defaultBlockState());
            else if (l.is(Blocks.FIRE) || l.is(Blocks.SOUL_FIRE)) d.setBlockAndUpdate(g, Blocks.AIR.defaultBlockState());
            else if (l.getBlock() instanceof com.wtz.createwinter.block.BrazierBlock && l.getValue(com.wtz.createwinter.block.BrazierBlock.LIT)) d.setBlockAndUpdate(g, l.setValue(com.wtz.createwinter.block.BrazierBlock.LIT, false));
            else if (l.getBlock() instanceof net.minecraft.world.level.block.CampfireBlock && l.getValue(net.minecraft.world.level.block.CampfireBlock.LIT)) d.setBlockAndUpdate(g, l.setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false));
            else if (l.isSolidRender(d, g) && d.getBlockState(g.above()).isAir()) d.setBlockAndUpdate(g.above(), Blocks.SNOW.defaultBlockState());
        }
        List<Entity> m = d.getEntities(a, a.getBoundingBox().inflate(range), x -> x instanceof LivingEntity && x != a);
        for (Entity n : m) {
            Vec3 o = n.position().add(0, n.getBbHeight() * 0.5, 0).subtract(e);
            double p = o.length();
            if (p > range || p < 0.01) continue;
            if (o.normalize().dot(f) < 0.82) continue;
            LivingEntity q = (LivingEntity) n;
            q.setTicksFrozen(Math.min(600, q.getTicksFrozen() + 200));
            q.setRemainingFireTicks(0);
        }
        List<Entity> u = d.getEntities(a, a.getBoundingBox().inflate(range), x -> x instanceof com.wtz.createwinter.entity.MolotovEntity);
        for (Entity n : u) {
            Vec3 o = n.position().subtract(e);
            double p = o.length();
            if (p > range || p < 0.01) continue;
            if (o.normalize().dot(f) < 0.6) continue;
            d.sendParticles(ParticleTypes.SNOWFLAKE, n.getX(), n.getY(), n.getZ(), 12, 0.3, 0.3, 0.3, 0.03);
            d.playSound(null, n.getX(), n.getY(), n.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.9f, 1.4f);
            n.discard();
        }
        for (double r = 0.6; r <= range; r += 0.4) {
            Vec3 s = e.add(f.scale(r));
            d.sendParticles(ParticleTypes.SNOWFLAKE, s.x, s.y, s.z, 3, 0.12, 0.12, 0.12, 0.02);
            d.sendParticles(ParticleTypes.CLOUD, s.x, s.y, s.z, 1, 0.05, 0.05, 0.05, 0.01);
        }
        d.playSound(null, a.getX(), a.getY(), a.getZ(), SoundEvents.POWDER_SNOW_PLACE, SoundSource.PLAYERS, 1.0f, 1.6f);
        return true;
    }
}