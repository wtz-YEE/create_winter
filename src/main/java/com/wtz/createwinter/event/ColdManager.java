package com.wtz.createwinter.event;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.WinterConfig;
import com.wtz.createwinter.block.BrazierBlock;
import com.wtz.createwinter.block.ColdEmitter;
import com.wtz.createwinter.item.ExoData;
import com.wtz.createwinter.network.ModNetwork;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = CreateWinter.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ColdManager {
    public static final ResourceKey<DamageType> COLD_KEY = ResourceKey.create(Registries.DAMAGE_TYPE, CreateWinter.asResource("cold"));
    private static final UUID SLOW_UUID = UUID.fromString("9d3e6c2a-6f50-4d2b-a6f2-71b9f0c2a301");
    private static final Map<UUID, Data> DATA = new HashMap<>();

    private static class Data {
        float cold;
        boolean insulated;
        boolean coldBiome;
        float emitterCold;
        float heatWarmth;
        int scanTick;
        int insulTick;
        int extTick;
        int dmg75;
        int dmg100;
        int syncTick;
        int saveTick;
        float lastSync = -1f;
        boolean lastInsulated;
        boolean lastBiome;
        BlockPos lastInsulPos;
    }

    private static Data get(ServerPlayer a) {
        Data b = DATA.computeIfAbsent(a.getUUID(), c -> {
            Data d = new Data();
            CompoundTag e = a.getPersistentData();
            d.cold = e.contains("WinterCold") ? e.getFloat("WinterCold") : 0f;
            return d;
        });
        return b;
    }

    public static float getCold(Player a) {
        if (a.level().isClientSide) return ColdClientData.cold;
        if (a instanceof ServerPlayer b) return get(b).cold;
        return 0f;
    }

    public static float cold(Player a) {
        return getCold(a);
    }

    public static void addCold(Player a, float b) {
        if (a.level().isClientSide || !(a instanceof ServerPlayer c)) return;
        Data d = get(c);
        if (d.insulated) return;
        d.cold = Mth.clamp(d.cold + b, 0f, 100f);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent a) {
        if (a.phase != TickEvent.Phase.END) return;
        Player b = a.player;
        if (b.level().isClientSide) return;
        if (!(b instanceof ServerPlayer c)) return;
        Data d = get(c);
        if (c.isCreative() || c.isSpectator()) {
            d.cold = Math.max(0f, d.cold - 2f);
            applySlow(c, 0f);
            d.dmg75 = 0;
            d.dmg100 = 0;
            sync(c, d);
            return;
        }
        if (--d.scanTick <= 0) {
            d.scanTick = 10;
            scan(c, d);
        }
        if (--d.insulTick <= 0 || d.lastInsulPos == null || d.lastInsulPos.distSqr(c.blockPosition()) > 4) {
            d.insulTick = WinterConfig.INSULATION_CHECK_INTERVAL.get();
            d.lastInsulPos = c.blockPosition();
            boolean e = checkInsulated(c);
            if (e != d.insulated) {
                d.insulated = e;
                d.syncTick = 99;
            }
        }
        float e = WinterConfig.COLD_BASE_RATE.get().floatValue();
        float f = WinterConfig.COLD_DECAY_RATE.get().floatValue();
        float g = d.insulated ? 0f : (d.coldBiome ? e : 0f);
        float h = d.insulated ? 0f : d.emitterCold;
        float i = d.heatWarmth;
        float j = g + h - i - f;
        d.cold = Mth.clamp(d.cold + j, 0f, 100f);
        float k = d.cold;
        float l = WinterConfig.COLD_SLOWDOWN_THRESHOLD.get().floatValue();
        float m = WinterConfig.COLD_DAMAGE_THRESHOLD.get().floatValue();
        float n = WinterConfig.COLD_FREEZE_THRESHOLD.get().floatValue();
        if (k >= m) applySlow(c, -0.5f);
        else if (k >= l) applySlow(c, -0.3f);
        else applySlow(c, 0f);
        ItemStack o = c.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        boolean p = ExoData.hasFreezeImmunity(o);
        if (k >= m && k < n) {
            d.dmg75++;
            if (d.dmg75 >= WinterConfig.COLD_DAMAGE_INTERVAL_75.get()) {
                d.dmg75 = 0;
                if (!p && WinterConfig.COLD_DAMAGE_AT_75.get() > 0) hurt(c, WinterConfig.COLD_DAMAGE_AT_75.get().floatValue());
            }
        } else d.dmg75 = 0;
        if (k >= n) {
            d.dmg100++;
            if (d.dmg100 >= WinterConfig.COLD_DAMAGE_INTERVAL_100.get()) {
                d.dmg100 = 0;
                if (!p && WinterConfig.COLD_DAMAGE_AT_100.get() > 0) hurt(c, WinterConfig.COLD_DAMAGE_AT_100.get().floatValue());
            }
            c.setSprinting(false);
            Vec3 q = c.getDeltaMovement();
            c.setDeltaMovement(0, Math.min(0, q.y), 0);
            c.hasImpulse = true;
        } else d.dmg100 = 0;
        if (++d.saveTick >= 20) {
            d.saveTick = 0;
            CompoundTag r = c.getPersistentData();
            r.putFloat("WinterCold", d.cold);
        }
        sync(c, d);
    }

    private static void hurt(ServerPlayer a, float b) {
        Holder<DamageType> c = a.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(COLD_KEY);
        DamageSource d = new DamageSource(c);
        a.invulnerableTime = 0;
        a.hurt(d, b);
    }

    private static void applySlow(Player a, float b) {
        AttributeInstance c = a.getAttribute(Attributes.MOVEMENT_SPEED);
        if (c == null) return;
        AttributeModifier d = c.getModifier(SLOW_UUID);
        if (b == 0f) {
            if (d != null) c.removeModifier(SLOW_UUID);
            return;
        }
        if (d != null) {
            if (d.getAmount() == b) return;
            c.removeModifier(SLOW_UUID);
        }
        c.addTransientModifier(new AttributeModifier(SLOW_UUID, "cold_slow", b, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    private static void sync(ServerPlayer a, Data b) {
        if (++b.syncTick < 5 && Math.abs(b.cold - b.lastSync) < 1f && b.insulated == b.lastInsulated && b.coldBiome == b.lastBiome) return;
        b.syncTick = 0;
        b.lastSync = b.cold;
        b.lastInsulated = b.insulated;
        b.lastBiome = b.coldBiome;
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> a), new ModNetwork.ColdSync(b.cold, b.insulated, b.coldBiome));
    }

    private static boolean isColdBiome(Level a, BlockPos b) {
        return a.getBiome(b).value().getBaseTemperature() < 0.15f;
    }

    private static void scan(ServerPlayer a, Data b) {
        Level c = a.level();
        BlockPos d = a.blockPosition();
        b.coldBiome = isColdBiome(c, d);
        if (b.insulated) {
            b.emitterCold = 0f;
        }
        int h = WinterConfig.COLD_FLUID_EVAPORATE_RADIUS.get();
        int e = Math.max(Math.max(WinterConfig.HEAT_SOURCE_RADIUS.get(), WinterConfig.COLD_EMITTER_RADIUS.get()), h);
        int f = WinterConfig.HEAT_SOURCE_RADIUS.get();
        int g = WinterConfig.COLD_EMITTER_RADIUS.get();
        float i = 0f;
        float j = 0f;
        float k = 0f;
        List<BlockPos> l = new ArrayList<>();
        List<Integer> m = new ArrayList<>();
        List<BlockPos> n = new ArrayList<>();
        List<BlockPos> o = new ArrayList<>();
        int p = e * e;
        int q = f * f;
        int r = h * h;
        for (BlockPos s : BlockPos.betweenClosed(d.offset(-e, -e, -e), d.offset(e, e, e))) {
            BlockPos t = s.immutable();
            if (t.distSqr(d) > p) continue;
            BlockState u = c.getBlockState(t);
            if (u.is(ModBlocks.COLD_AIR_BLOCK.get())) {
                if (!b.insulated && t.distSqr(d) <= r) {
                    k += WinterConfig.COLD_FLUID_AMBIENT_COLD.get().floatValue();
                    o.add(t);
                }
            }
            if (u.hasBlockEntity()) {
                if (!b.insulated && t.distSqr(d) <= g * g && c.getBlockEntity(t) instanceof ColdEmitter v) {
                    float w = v.getColdStrength();
                    if (w > 0f && t.distSqr(d) <= v.getColdRange() * v.getColdRange()) {
                        i += w;
                        l.add(t);
                        m.add(v.getColdRange());
                    }
                }
            }
            if (isHeatSource(u) && t.distSqr(d) <= q) {
                j += heatWarmth(u);
                n.add(t);
            }
        }
        b.emitterCold = Mth.clamp(i + k, 0f, WinterConfig.COLD_EMITTER_CAP.get().floatValue());
        b.heatWarmth = Mth.clamp(j, 0f, WinterConfig.HEAT_WARMTH_CAP.get().floatValue());
        if (--b.extTick <= 0) {
            b.extTick = WinterConfig.HEAT_EXTINGUISH_INTERVAL.get();
            if (!b.insulated) {
                for (BlockPos s : n) {
                    BlockState t = c.getBlockState(s);
                    if (!isHeatSource(t)) continue;
                    boolean u = b.coldBiome;
                    if (!u) {
                        for (int v = 0; v < l.size(); v++) {
                            int w = m.get(v);
                            if (s.distSqr(l.get(v)) <= w * w) {
                                u = true;
                                break;
                            }
                        }
                    }
                    if (!u) {
                        for (BlockPos v : o) {
                            if (s.distSqr(v) <= r) {
                                u = true;
                                break;
                            }
                        }
                    }
                    if (u) {
                        if (checkInsulated(c, s)) continue;
                        extinguishHeat(c, s, t);
                    }
                }
            }
        }
    }

    private static boolean isHeatSource(BlockState a) {
        if (!a.is(ModTags.HEAT_SOURCES)) return false;
        if (a.getBlock() instanceof CampfireBlock) return a.getValue(CampfireBlock.LIT);
        if (a.getBlock() instanceof BrazierBlock) return a.getValue(BrazierBlock.LIT);
        if (a.getBlock() instanceof BlazeBurnerBlock) {
            BlazeBurnerBlock.HeatLevel b = a.getValue(BlazeBurnerBlock.HEAT_LEVEL);
            return b.isAtLeast(BlazeBurnerBlock.HeatLevel.FADING);
        }
        return true;
    }

    private static float heatWarmth(BlockState a) {
        if (a.getBlock() instanceof CampfireBlock) return a.is(Blocks.SOUL_CAMPFIRE) ? 0.6f : 0.8f;
        if (a.getBlock() instanceof BrazierBlock) return 0.9f;
        if (a.getBlock() instanceof BlazeBurnerBlock) {
            return switch (a.getValue(BlazeBurnerBlock.HEAT_LEVEL)) {
                case SEETHING -> 1.5f;
                case KINDLED -> 1.0f;
                case FADING -> 0.5f;
                default -> 0f;
            };
        }
        if (a.is(Blocks.FIRE) || a.is(Blocks.SOUL_FIRE)) return a.is(Blocks.SOUL_FIRE) ? 0.5f : 0.7f;
        if (a.is(Blocks.MAGMA_BLOCK)) return 0.4f;
        if (a.getFluidState().is(FluidTags.LAVA)) return 1.2f;
        return 0f;
    }

    public static void extinguishNearbyHeat(Level a, BlockPos b, int c) {
        int d = c * c;
        for (BlockPos e : BlockPos.betweenClosed(b.offset(-c, -c, -c), b.offset(c, c, c))) {
            if (e.distSqr(b) > d) continue;
            BlockPos f = e.immutable();
            BlockState g = a.getBlockState(f);
            if (isHeatSource(g) && !checkInsulated(a, f)) extinguishHeat(a, f, g);
        }
    }

    private static void extinguishHeat(Level a, BlockPos b, BlockState c) {
        if (a.isClientSide) return;
        if (c.getBlock() instanceof CampfireBlock) {
            a.setBlock(b, c.setValue(CampfireBlock.LIT, false), 3);
            return;
        }
        if (c.getBlock() instanceof BrazierBlock) {
            a.setBlock(b, c.setValue(BrazierBlock.LIT, false), 3);
            return;
        }
        if (c.is(Blocks.FIRE) || c.is(Blocks.SOUL_FIRE)) {
            a.removeBlock(b, false);
            return;
        }
        if (c.is(Blocks.MAGMA_BLOCK)) {
            a.setBlock(b, Blocks.STONE.defaultBlockState(), 3);
            return;
        }
        if (c.getFluidState().is(FluidTags.LAVA)) {
            if (WinterConfig.HEAT_EXTINGUISH_LAVA.get() && c.getFluidState().isSource()) {
                a.setBlock(b, Blocks.OBSIDIAN.defaultBlockState(), 3);
            }
            return;
        }
        if (c.getBlock() instanceof BlazeBurnerBlock && a.getBlockEntity(b) instanceof BlazeBurnerBlockEntity d) {
            if (d.isCreative()) return;
            try {
                Field e = BlazeBurnerBlockEntity.class.getDeclaredField("remainingBurnTime");
                e.setAccessible(true);
                e.setInt(d, 0);
                Field f = BlazeBurnerBlockEntity.class.getDeclaredField("activeFuel");
                f.setAccessible(true);
                f.set(d, BlazeBurnerBlockEntity.FuelType.NONE);
                d.updateBlockState();
            } catch (Exception ignored) {
            }
        }
    }

    public static boolean checkInsulated(ServerPlayer a) {
        return checkInsulated(a.level(), a.blockPosition());
    }

    public static boolean checkInsulated(Level a, BlockPos b) {
        if (a.canSeeSky(b)) return false;
        int d = WinterConfig.INSULATION_CHECK_RADIUS.get();
        int e = WinterConfig.INSULATION_MAX_VISITED.get();
        ArrayDeque<BlockPos> f = new ArrayDeque<>();
        it.unimi.dsi.fastutil.longs.LongOpenHashSet g = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
        f.add(b);
        g.add(b.asLong());
        int h = 0;
        int i = 0;
        int j = 0;
        while (!f.isEmpty()) {
            BlockPos k = f.poll();
            if (++h > e) return false;
            for (Direction l : Direction.values()) {
                BlockPos m = k.relative(l);
                if (Math.abs(m.getX() - b.getX()) > d || Math.abs(m.getY() - b.getY()) > d || Math.abs(m.getZ() - b.getZ()) > d) return false;
                if (m.getY() < a.getMinBuildHeight() || m.getY() >= a.getMaxBuildHeight()) return false;
                long n = m.asLong();
                if (!g.add(n)) continue;
                BlockState o = a.getBlockState(m);
                if (isWall(a, m, o)) {
                    i++;
                    if (o.is(ModBlocks.INSULATION_PANEL.get())) j++;
                } else {
                    f.add(m.immutable());
                }
            }
        }
        return i > 0 && j / (float) i >= WinterConfig.INSULATION_MIN_PANEL_RATIO.get();
    }

    private static boolean isWall(Level a, BlockPos b, BlockState c) {
        if (c.is(ModBlocks.INSULATION_PANEL.get())) return true;
        return !c.isAir() && c.isSolidRender(a, b);
    }

    public static void burstCold(ServerLevel a, BlockPos b, int c, float d) {
        double e = c * (double) c;
        for (Player f : a.players()) {
            if (f.distanceToSqr(b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5) <= e) addCold(f, d);
        }
        extinguishNearbyHeat(a, b, c);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone a) {
        if (a.getOriginal() instanceof ServerPlayer b && a.getEntity() instanceof ServerPlayer c) {
            Data d = get(b);
            if (a.isWasDeath() && WinterConfig.COLD_RESET_ON_DEATH.get()) d.cold = 0f;
            d.insulated = false;
            d.insulTick = 0;
            Data old = DATA.remove(b.getUUID());
            if (old != null) DATA.put(c.getUUID(), old);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent a) {
        if (a.getEntity() instanceof ServerPlayer b) {
            Data c = DATA.remove(b.getUUID());
            if (c != null) b.getPersistentData().putFloat("WinterCold", c.cold);
        }
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent a) {
        if (a.getEntity() instanceof Player b && getCold(b) >= WinterConfig.COLD_FREEZE_THRESHOLD.get()) {
            b.setDeltaMovement(0, 0, 0);
            b.hasImpulse = true;
        }
    }
}