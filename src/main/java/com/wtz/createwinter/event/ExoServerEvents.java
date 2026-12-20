package com.wtz.createwinter.event;

import com.wtz.createwinter.block.ColdAirChargerBlock;
import com.wtz.createwinter.block.ColdAirChargerBlockEntity;
import com.wtz.createwinter.block.FlowerBedBlock;
import com.wtz.createwinter.registry.ModEffects;
import com.wtz.createwinter.item.ColdAirGunItem;
import com.wtz.createwinter.item.VodkaBottleItem;
import com.wtz.createwinter.item.ExoArmActions;
import com.wtz.createwinter.item.ExoData;
import com.wtz.createwinter.item.ExoModuleItem;
import com.simibubi.create.AllFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = "create_winter", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ExoServerEvents {
    private static final Map<UUID, MineState> MINING = new HashMap<>();
    private static final Map<UUID, Integer> SELECTED = new HashMap<>();
    private static final Map<UUID, Long> AUTO_NEXT = new HashMap<>();
    private static final Set<UUID> JETTING = new HashSet<>();
    private static final UUID UUID_ARMOR = UUID.fromString("7c1f0f9e-1d1e-4d1e-9a4d-0b1e6e1a1a01");
    private static final UUID UUID_TOUGH = UUID.fromString("7c1f0f9e-1d1e-4d1e-9a4d-0b1e6e1a1a02");
    private static final UUID UUID_MOVE = UUID.fromString("7c1f0f9e-1d1e-4d1e-9a4d-0b1e6e1a1a03");
    private static final UUID UUID_EXPEDITION = UUID.fromString("7c1f0f9e-1d1e-4d1e-9a4d-0b1e6e1a1a04");
    private static final UUID UUID_CLIMB = UUID.fromString("7c1f0f9e-1d1e-4d1e-9a4d-0b1e6e1a1a05");
    private static final UUID UUID_ATTACK = UUID.fromString("7c1f0f9e-1d1e-4d1e-9a4d-0b1e6e1a1a06");

    private static class MineState {
        BlockPos pos = BlockPos.ZERO;
        float progress;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent a) {
        if (a.phase != TickEvent.Phase.END) return;
        Player b = a.player;
        if (b.level().isClientSide) return;
        ItemStack c = b.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isExo(c)) {
            MINING.remove(b.getUUID());
            SELECTED.remove(b.getUUID());
            AUTO_NEXT.remove(b.getUUID());
            JETTING.remove(b.getUUID());
            clearModifier(b, Attributes.ARMOR, UUID_ARMOR);
            clearModifier(b, Attributes.ARMOR_TOUGHNESS, UUID_TOUGH);
            clearModifier(b, Attributes.MOVEMENT_SPEED, UUID_MOVE);
            clearModifier(b, Attributes.MOVEMENT_SPEED, UUID_EXPEDITION);
            clearModifier(b, Attributes.MOVEMENT_SPEED, UUID_CLIMB);
            clearModifier(b, Attributes.ATTACK_SPEED, UUID_ATTACK);
            if (b.getPersistentData().getBoolean("ExoClimb")) {
                b.getPersistentData().putBoolean("ExoClimb", false);
                if (!b.isSpectator()) b.setNoGravity(false);
            }
            return;
        }
        boolean d = ExoData.getColdAir(c) > 0;
        if (ExoData.hasFreezeImmunity(c) && b.getTicksFrozen() > 0) b.setTicksFrozen(0);
        if (d && b.getTicksFrozen() > 0) b.setTicksFrozen(0);
        if (JETTING.contains(b.getUUID())) {
            if (d && ExoData.hasModule(c, ExoModuleItem.ModuleType.JET)) {
                int e = ExoData.getColdAir(c);
                if (e > 0) ExoData.setColdAir(c, e - 1);
                b.fallDistance = 0;
                c.getOrCreateTag();
                if (e <= 1) JETTING.remove(b.getUUID());
            } else {
                JETTING.remove(b.getUUID());
            }
        }
        boolean e = d && ExoData.hasModule(c, ExoModuleItem.ModuleType.MOBILITY);
        double f = ExoData.countModules(c, ExoModuleItem.ModuleType.REINFORCE);
        applyModifier(b, Attributes.ARMOR, UUID_ARMOR, "exo_reinforce_armor", f * 2.0, AttributeModifier.Operation.ADDITION);
        applyModifier(b, Attributes.ARMOR_TOUGHNESS, UUID_TOUGH, "exo_reinforce_tough", f * 1.0, AttributeModifier.Operation.ADDITION);
        if (e) applyModifier(b, Attributes.MOVEMENT_SPEED, UUID_MOVE, "exo_mobility", 0.5, AttributeModifier.Operation.MULTIPLY_TOTAL);
        else clearModifier(b, Attributes.MOVEMENT_SPEED, UUID_MOVE);
        boolean q = d && ExoData.hasModule(c, ExoModuleItem.ModuleType.EXPEDITION) && isFrozenGround(b.level().getBlockState(b.getOnPos()));
        if (q) applyModifier(b, Attributes.MOVEMENT_SPEED, UUID_EXPEDITION, "exo_expedition", 0.3, AttributeModifier.Operation.MULTIPLY_TOTAL);
        else clearModifier(b, Attributes.MOVEMENT_SPEED, UUID_EXPEDITION);
        boolean g = e && ExoData.isArmsEnabled(c) && !b.isSpectator() && ExoData.findArmWith(c, s -> ExoData.isSticker(s)) >= 0;
        boolean h = g && (ExoData.hasCeilingContact(b) || (!b.onGround() && ExoData.hasWallContact(b)));
        boolean i = b.getPersistentData().getBoolean("ExoClimb");
        if (h) {
            b.getPersistentData().putBoolean("ExoClimb", true);
            b.setNoGravity(true);
            b.fallDistance = 0;
        } else if (i) {
            b.getPersistentData().putBoolean("ExoClimb", false);
            if (!b.isSpectator()) b.setNoGravity(false);
        }
        int stickerCount = ExoData.countMatchingArms(c, ExoData::isSticker);
        if (e && b.getPersistentData().getBoolean("ExoClimb") && stickerCount > 1) applyModifier(b, Attributes.MOVEMENT_SPEED, UUID_CLIMB, "exo_sticker_stack", 0.25 * (stickerCount - 1), AttributeModifier.Operation.MULTIPLY_TOTAL);
        else clearModifier(b, Attributes.MOVEMENT_SPEED, UUID_CLIMB);
        int weaponStack = ExoData.maxSameWeaponArms(c);
        if (d && ExoData.isArmsEnabled(c) && weaponStack > 1) applyModifier(b, Attributes.ATTACK_SPEED, UUID_ATTACK, "exo_weapon_stack", 0.2 * (weaponStack - 1), AttributeModifier.Operation.MULTIPLY_TOTAL);
        else clearModifier(b, Attributes.ATTACK_SPEED, UUID_ATTACK);
        if (b.tickCount % 20 == 0) {
            if (ExoData.hasModule(c, ExoModuleItem.ModuleType.AUTO_CHARGE)) autoCharge(b, c);
            int j = ExoData.getColdAir(c);
            if (j > 0) {
                int k = ExoData.getConsumption(c);
                if (ExoData.hasModule(c, ExoModuleItem.ModuleType.EXPEDITION) && b.level().getBiome(b.blockPosition()).value().getBaseTemperature() < 0.15f) {
                    k = Math.max(1, (int) Math.ceil(k * 0.75));
                }
                ExoData.setColdAir(c, j - k);
            }
            b.getInventory().setChanged();
        }
        if (b.tickCount % 10 == 0 && ExoData.hasModule(c, ExoModuleItem.ModuleType.PICKUP)) {
            pickupNearby(b, c);
        }
        if (d && ExoData.isArmsEnabled(c) && !b.isSpectator() && !b.isUsingItem() && b.getMainHandItem().isEmpty() && ExoData.hasModule(c, ExoModuleItem.ModuleType.AUTO_ATTACK)) {
            autoAttack(b, c);
        }
    }

    private static boolean isFrozenGround(BlockState a) {
        return a.is(net.minecraft.world.level.block.Blocks.SNOW) || a.is(net.minecraft.world.level.block.Blocks.SNOW_BLOCK) || a.is(net.minecraft.world.level.block.Blocks.POWDER_SNOW) || a.is(net.minecraft.world.level.block.Blocks.ICE) || a.is(net.minecraft.world.level.block.Blocks.PACKED_ICE) || a.is(net.minecraft.world.level.block.Blocks.BLUE_ICE) || a.is(net.minecraft.world.level.block.Blocks.FROSTED_ICE) || a.is(com.wtz.createwinter.registry.ModBlocks.ICE_BRICKS.get()) || a.is(com.wtz.createwinter.registry.ModBlocks.FROST_BRICKS.get());
    }

    private static void autoCharge(Player a, ItemStack b) {
        int c = ExoData.getCapacity(b) - ExoData.getColdAir(b);
        if (c <= 0) return;
        int d = 0;
        BlockPos e = a.blockPosition();
        for (BlockPos f : BlockPos.betweenClosed(e.offset(-4, -2, -4), e.offset(4, 3, 4))) {
            if (!(a.level().getBlockEntity(f) instanceof ColdAirChargerBlockEntity g)) continue;
            int h = Math.min(Math.min(100 - d, c - d), g.getColdAir());
            if (h <= 0) continue;
            g.drainColdAir(h);
            d += h;
            if (d >= 100 || d >= c) break;
        }
        if (d > 0) ExoData.setColdAir(b, ExoData.getColdAir(b) + d);
    }

    private static void pickupNearby(Player a, ItemStack b) {
        int c = ExoData.storageSize(b);
        if (c <= 0) return;
        List<ItemEntity> d = a.level().getEntitiesOfClass(ItemEntity.class, a.getBoundingBox().inflate(4.0), x -> x.isAlive() && !x.getItem().isEmpty());
        boolean e = false;
        for (ItemEntity f : d) {
            ItemStack g = f.getItem().copy();
            ItemStack h = insertStorage(b, c, g);
            if (h.getCount() != g.getCount()) {
                e = true;
                if (h.isEmpty()) f.discard();
                else f.setItem(h);
            }
        }
        if (e) {
            a.getInventory().setChanged();
            a.level().playSound(null, a.getX(), a.getY(), a.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.3f, 1.2f);
        }
    }

    private static ItemStack insertStorage(ItemStack a, int b, ItemStack c) {
        ItemStack d = c.copy();
        if (ExoData.hasModule(a, ExoModuleItem.ModuleType.COLD_CHAIN) && com.wtz.createwinter.item.Perishables.is(d)) com.wtz.createwinter.item.Perishables.preserve(d);
        for (int i = 0; i < b && !d.isEmpty(); i++) {
            ItemStack e = ExoData.getStorage(a, i);
            if (e.isEmpty()) {
                int f = Math.min(d.getCount(), d.getMaxStackSize());
                ItemStack g = d.copy();
                g.setCount(f);
                ExoData.setStorage(a, i, g);
                d.shrink(f);
            } else if (ItemStack.isSameItemSameTags(e, d) && e.getCount() < e.getMaxStackSize()) {
                int f = Math.min(d.getCount(), e.getMaxStackSize() - e.getCount());
                e.grow(f);
                ExoData.setStorage(a, i, e);
                d.shrink(f);
            }
        }
        return d;
    }

    private static void clearModifier(Player a, Attribute b, UUID c) {
        AttributeInstance d = a.getAttribute(b);
        if (d != null) d.removeModifier(c);
    }

    private static void applyModifier(Player a, Attribute b, UUID c, String d, double e, AttributeModifier.Operation f) {
        AttributeInstance g = a.getAttribute(b);
        if (g == null) return;
        g.removeModifier(c);
        if (e != 0) g.addTransientModifier(new AttributeModifier(c, d, e, f));
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent a) {
        if (!(a.getEntity() instanceof Player b)) return;
        if (!a.getSource().is(DamageTypeTags.IS_FREEZING)) return;
        ItemStack c = b.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (ExoData.hasFreezeImmunity(c) || b.hasEffect(ModEffects.COLD_RESIST.get())) a.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem a) {
        if (a.getLevel().isClientSide) return;
        if (!a.getEntity().getMainHandItem().isEmpty()) return;
        if (tryInject(a.getEntity())) {
            a.setCanceled(true);
            a.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        if (tryDrinkFlask(a.getEntity())) {
            a.setCanceled(true);
            a.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    private static boolean tryInject(Player a) {
        ItemStack b = a.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        int c = selectedArm(a, b);
        if (!ExoData.canInject(b, c)) return false;
        FluidStack d = ExoData.getArmFluid(b, c);
        List<MobEffectInstance> e = ExoData.potionEffects(d);
        for (MobEffectInstance f : e) {
            if (f.getEffect().isInstantenous()) {
                f.getEffect().applyInstantenousEffect(a, a, a, f.getAmplifier(), 1.0);
            } else {
                a.addEffect(new MobEffectInstance(f.getEffect(), 1200, f.getAmplifier(), false, true, true));
            }
        }
        ExoData.setArmFluid(b, c, d.getAmount() <= 100 ? FluidStack.EMPTY : new FluidStack(d, d.getAmount() - 100));
        a.getInventory().setChanged();
        a.level().playSound(null, a.getX(), a.getY(), a.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8f, 1.25f);
        if (a.level() instanceof ServerLevel g) {
            g.sendParticles(ParticleTypes.INSTANT_EFFECT, a.getX(), a.getY() + 1.1, a.getZ(), 18, 0.35, 0.5, 0.35, 0.12);
        }
        return true;
    }

    private static boolean isMeleeWeapon(ItemStack a) {
        return ExoData.isMeleeWeapon(a);
    }

    private static float weaponDamage(ItemStack a) {
        float b = 0f;
        for (AttributeModifier c : a.getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE)) {
            b += (float) c.getAmount();
        }
        return b;
    }

    private static void autoAttack(Player a, ItemStack b) {
        long c = a.level().getGameTime();
        Long d = AUTO_NEXT.get(a.getUUID());
        if (d != null && c < d) return;
        int e = Math.max(0, selectedArm(a, b));
        int f = ExoData.getArmCount(b);
        for (int g = 0; g < f; g++) {
            int h = (e + g) % f;
            ItemStack i = ExoData.getArm(b, h);
            if (i.isEmpty()) continue;
            if (i.getItem() instanceof BowItem || i.getItem() instanceof CrossbowItem) {
                LivingEntity j = findTarget(a, 18.0);
                if (j == null || !shootArrow(a, b, h, i, j)) continue;
                int dup = ExoData.countSameArms(b, h);
                double raw = i.getItem() instanceof CrossbowItem ? 24 : 20;
                AUTO_NEXT.put(a.getUUID(), c + Math.max(2, Math.round(raw / ExoData.cooldownFactor(b, h))));
                return;
            }
            if (isMeleeWeapon(i)) {
                LivingEntity j = findTarget(a, 4.5);
                if (j == null || !meleeAttack(a, b, h, i, j)) continue;
                double factor = ExoData.cooldownFactor(b, h);
                double k = Math.max(0.5, a.getAttributeValue(Attributes.ATTACK_SPEED) / factor);
                long raw = Math.max(8, Math.min(30, Math.round(20.0 / k)));
                AUTO_NEXT.put(a.getUUID(), c + Math.max(2, Math.round(raw / factor)));
                return;
            }
        }
    }

    private static LivingEntity findTarget(Player a, double b) {
        LivingEntity c = null;
        double d = b * b;
        for (LivingEntity e : a.level().getEntitiesOfClass(LivingEntity.class, a.getBoundingBox().inflate(b), x -> x instanceof Enemy && x.isAlive() && !x.isSpectator() && a.canAttack(x) && a.hasLineOfSight(x))) {
            double f = a.distanceToSqr(e);
            if (f <= d) {
                d = f;
                c = e;
            }
        }
        return c;
    }

    private static boolean meleeAttack(Player a, ItemStack b, int c, ItemStack d, LivingEntity e) {
        float f = (float) a.getAttributeValue(Attributes.ATTACK_DAMAGE) + weaponDamage(d);
        a.resetAttackStrengthTicker();
        a.swing(InteractionHand.MAIN_HAND, true);
        boolean g = e.hurt(a.damageSources().playerAttack(a), f);
        if (g) {
            a.level().playSound(null, a.getX(), a.getY(), a.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 0.8f, 1.0f);
            if (!a.getAbilities().instabuild) {
                d.hurtAndBreak(1, a, x -> {});
                ExoData.setArm(b, c, d.isEmpty() ? ItemStack.EMPTY : d);
                a.getInventory().setChanged();
            }
        }
        return g;
    }

    private static int arrowSlot(ItemStack a) {
        int b = ExoData.storageSize(a);
        for (int c = 0; c < b; c++) {
            if (ExoData.getStorage(a, c).getItem() instanceof ArrowItem) return c;
        }
        return -1;
    }

    private static boolean shootArrow(Player a, ItemStack b, int c, ItemStack d, LivingEntity e) {
        if (!ExoData.hasModule(b, ExoModuleItem.ModuleType.STORAGE)) return false;
        int f = arrowSlot(b);
        if (f < 0) return false;
        ItemStack g = ExoData.getStorage(b, f).copy();
        if (!(g.getItem() instanceof ArrowItem)) return false;
        boolean h = d.getItem() instanceof CrossbowItem;
        Level i = a.level();
        Vec3 j = new Vec3(a.getX(), a.getEyeY() - 0.1, a.getZ());
        Vec3 k = e.position().add(0, e.getBbHeight() * 0.5, 0);
        double l = Math.sqrt(k.distanceToSqr(j));
        double m = h ? 3.15 : 3.0;
        double n = l / m;
        Vec3 o = new Vec3(k.x, k.y + 0.025 * n * n, k.z);
        int p = h ? EnchantmentHelper.getItemEnchantmentLevel(Enchantments.MULTISHOT, d) : 0;
        int q = h ? EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PIERCING, d) : 0;
        int r = h ? 0 : EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS, d);
        int s = h ? 0 : EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS, d);
        boolean t = !h && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, d) > 0;
        ItemStack u = g.copy();
        u.setCount(1);
        for (int v = 0; v < (p > 0 ? 3 : 1); v++) {
            AbstractArrow w = ((ArrowItem) u.getItem()).createArrow(i, u, a);
            w.setPos(j.x, j.y, j.z);
            Vec3 x = o.subtract(j).normalize();
            if (p > 0 && v != 1) {
                Vec3 y = x.cross(new Vec3(0, 1, 0));
                if (y.lengthSqr() < 1.0e-4) y = x.cross(new Vec3(1, 0, 0));
                y = y.normalize();
                x = x.add(y.scale((v == 0 ? -1 : 1) * 0.17)).normalize();
            }
            w.shoot(x.x, x.y, x.z, (float) m, 1.0f);
            if (!h) w.setCritArrow(true);
            if (r > 0) w.setBaseDamage(w.getBaseDamage() + (double) r * 0.5 + 0.5);
            if (s > 0) w.setKnockback(s);
            if (q > 0) w.setPierceLevel((byte) q);
            if (t) w.setSecondsOnFire(100);
            i.addFreshEntity(w);
        }
        i.playSound(null, a.getX(), a.getY(), a.getZ(), h ? SoundEvents.CROSSBOW_SHOOT : SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0f, h ? 1.0f : 1.2f);
        a.swing(InteractionHand.MAIN_HAND, true);
        if (!a.getAbilities().instabuild) {
            g.shrink(1);
            ExoData.setStorage(b, f, g.isEmpty() ? ItemStack.EMPTY : g);
            d.hurtAndBreak(1, a, x -> {});
            ExoData.setArm(b, c, d.isEmpty() ? ItemStack.EMPTY : d);
        }
        a.getInventory().setChanged();
        return true;
    }

    private static boolean tryDrinkFlask(Player a) {
        ItemStack b = a.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isExo(b) || !ExoData.hasModule(b, ExoModuleItem.ModuleType.FLASK)) return false;
        int c = ExoData.getFlaskPremium(b);
        int d = ExoData.getFlaskChilled(b);
        int e = ExoData.getFlaskVodka(b);
        if (c <= 0 && d <= 0 && e <= 0) return false;
        int f = c > 0 ? VodkaBottleItem.PREMIUM : (d > 0 ? VodkaBottleItem.CHILLED : VodkaBottleItem.NORMAL);
        if (c > 0) ExoData.setFlaskPremium(b, c - 1);
        else if (d > 0) ExoData.setFlaskChilled(b, d - 1);
        else ExoData.setFlaskVodka(b, e - 1);
        VodkaBottleItem.drink(a, f, "plain", 0);
        a.level().playSound(null, a.getX(), a.getY(), a.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8f, 1.0f);
        a.getInventory().setChanged();
        return true;
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent a) {
        UUID b = a.getEntity().getUUID();
        MINING.remove(b);
        SELECTED.remove(b);
        AUTO_NEXT.remove(b);
        JETTING.remove(b);
    }

    public static void selectArm(Player a, int b) {
        ItemStack c = a.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isExo(c)) return;
        if (b < -1 || b >= ExoData.getArmCount(c)) return;
        SELECTED.put(a.getUUID(), b);
    }

    private static int selectedArm(Player a, ItemStack b) {
        int c = ExoData.getArmCount(b);
        if (c <= 0) return -1;
        Integer d = SELECTED.get(a.getUUID());
        return d == null || d < 0 || d >= c ? 0 : d;
    }

    public static void toggleArms(Player a, boolean b) {
        ItemStack c = a.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isExo(c)) return;
        ExoData.setArmsEnabled(c, b);
        if (!b) {
            MINING.remove(a.getUUID());
            SELECTED.remove(a.getUUID());
        }
        a.getInventory().setChanged();
        if (a instanceof net.minecraft.server.level.ServerPlayer d) d.inventoryMenu.broadcastChanges();
    }

    public static void jet(Player a, boolean b) {
        if (b) JETTING.add(a.getUUID());
        else JETTING.remove(a.getUUID());
    }

    public static void sprayGun(Player a, int b) {
        ItemStack c = a.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isExo(c) || !ExoData.isArmsEnabled(c)) return;
        if (b < 0 || b >= ExoData.getArmCount(c)) return;
        if (!ExoData.isColdAirGun(ExoData.getArm(c, b))) return;
        ItemStack d = ExoData.getArm(c, b);
        if (ColdAirGunItem.spray(a, d, ExoData.extraSameArms(c, b))) {
            ExoData.setArm(c, b, d);
            a.getInventory().setChanged();
        }
    }

    public static void armUse(net.minecraft.server.level.ServerPlayer a, int b, BlockPos c, int d, float e, float f, float g, boolean h) {
        if (a == null || !(a.level() instanceof net.minecraft.server.level.ServerLevel i)) return;
        if (!i.hasChunkAt(c)) return;
        if (!a.getMainHandItem().isEmpty()) return;
        ItemStack j = a.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isPowered(j) || !ExoData.isArmsEnabled(j)) return;
        if (b < 0 || b >= ExoData.getArmCount(j)) return;
        ItemStack selected = ExoData.getArm(j, b);
        int reach = 8;
        if (selected.getItem() instanceof BlockItem || ExoData.isWrench(selected)) reach += Math.min(4, ExoData.extraSameArms(j, b));
        if (a.blockPosition().distSqr(c) > (double) reach * reach) return;
        BlockState k = i.getBlockState(c);
        if (k.isAir()) return;
        BlockHitResult l = new BlockHitResult(new Vec3(e, f, g), Direction.from3DDataValue(d), c, false);
        int m = ExoArmActions.flags(a, j, b, c, k, h);
        if ((m & ExoArmActions.GUN) != 0) {
            ItemStack n = ExoData.getArm(j, b);
            if (ColdAirGunItem.spray(a, n, ExoData.extraSameArms(j, b))) {
                ExoData.setArm(j, b, n);
                a.getInventory().setChanged();
            }
            return;
        }
        if ((m & ExoArmActions.PUMP) != 0 && !(k.getBlock() instanceof ColdAirChargerBlock)) {
            if (tryPumpArm(a, j, b, c, l)) return;
        }
        if ((m & ExoArmActions.GARDEN) != 0 && k.getBlock() instanceof FlowerBedBlock) {
            boolean o = false;
            int radius = Math.min(3, (h ? 1 : 0) + ExoData.extraSameArms(j, b));
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-radius, -radius, -radius), c.offset(radius, radius, radius))) {
                BlockState q = i.getBlockState(p);
                if (q.getBlock() instanceof FlowerBedBlock && FlowerBedBlock.harvest(i, p, q)) o = true;
            }
            if (o) return;
        }
        if ((m & ExoArmActions.TOOL) != 0) {
            if (com.wtz.createwinter.item.PortableToolArm.use(a, j, b, c)) return;
        }
        if ((m & ExoArmActions.WRENCH) != 0) {
            if (tryWrenchArm(a, j, b, l)) return;
        }
        if (!h && (m & ExoArmActions.PLACE) != 0) {
            if (tryPlaceArm(a, j, b, l)) return;
        }
        if (h) tryDrinkFlask(a);
    }

    private static boolean tryWrenchArm(Player a, ItemStack b, int c, BlockHitResult d) {
        ItemStack e = ExoData.getArm(b, c).copy();
        UseOnContext f = new UseOnContext(a.level(), a, InteractionHand.MAIN_HAND, e, d);
        InteractionResult g = e.getItem().useOn(f);
        if (g.consumesAction()) {
            ExoData.setArm(b, c, e.isEmpty() ? ItemStack.EMPTY : e);
            a.getInventory().setChanged();
            return true;
        }
        return false;
    }

    private static boolean tryPlaceArm(Player a, ItemStack b, int c, BlockHitResult d) {
        ItemStack e = ExoData.getArm(b, c).copy();
        if (!(e.getItem() instanceof BlockItem)) return false;
        BlockPlaceContext f = new BlockPlaceContext(a.level(), a, InteractionHand.MAIN_HAND, e, d);
        InteractionResult g = ((BlockItem) e.getItem()).place(f);
        if (g.consumesAction()) {
            if (!a.getAbilities().instabuild) {
                e.shrink(1);
                ExoData.setArm(b, c, e.isEmpty() ? ItemStack.EMPTY : e);
            }
            return true;
        }
        return false;
    }

    private static boolean tryPumpArm(Player a, ItemStack b, int c, BlockPos d, BlockHitResult e) {
        if (!ExoData.isSpout(ExoData.getArm(b, c))) return false;
        BlockEntity f = a.level().getBlockEntity(d);
        if (f == null) return false;
        IFluidHandler g = f.getCapability(ForgeCapabilities.FLUID_HANDLER, e.getDirection()).orElse(null);
        if (g == null) return false;
        FluidStack h = ExoData.getArmFluid(b, c);
        if (!h.isEmpty()) {
            int i = g.fill(h, IFluidHandler.FluidAction.EXECUTE);
            if (i > 0) {
                int j = h.getAmount() - i;
                ExoData.setArmFluid(b, c, j <= 0 ? FluidStack.EMPTY : new FluidStack(h, j));
                a.getInventory().setChanged();
                a.level().playSound(null, d, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8f, 1.2f);
                return true;
            }
        }
        int k = ExoData.getArmFluidCapacity(b) - h.getAmount();
        if (k <= 0) return false;
        FluidStack l = g.drain(Math.min(1000, k), IFluidHandler.FluidAction.SIMULATE);
        if (l.isEmpty()) return false;
        if (!h.isEmpty() && h.getFluid() != l.getFluid()) return false;
        FluidStack m = g.drain(l.getAmount(), IFluidHandler.FluidAction.EXECUTE);
        if (m.isEmpty()) return false;
        if (h.isEmpty()) ExoData.setArmFluid(b, c, m);
        else {
            FluidStack n = h.copy();
            n.setAmount(h.getAmount() + m.getAmount());
            ExoData.setArmFluid(b, c, n);
        }
        a.getInventory().setChanged();
        a.level().playSound(null, d, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.8f, 1.2f);
        return true;
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent a) {
        Player b = a.getEntity();
        if (b.level().isClientSide) return;
        if (!b.getMainHandItem().isEmpty()) return;
        ItemStack c = b.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isPowered(c) || !ExoData.isArmsEnabled(c)) return;
        int d = selectedArm(b, c);
        if (d < 0 || !ExoData.isMeleeWeapon(ExoData.getArm(c, d))) return;
        if (b.getAttackStrengthScale(0.5f) < 0.9f) return;
        Entity e = a.getTarget();
        if (!(e instanceof LivingEntity f)) return;
        ItemStack g = ExoData.getArm(c, d).copy();
        float h = (float) b.getAttributeValue(Attributes.ATTACK_DAMAGE) + weaponDamage(g);
        a.setCanceled(true);
        b.resetAttackStrengthTicker();
        if (f.hurt(b.damageSources().playerAttack(b), h)) {
            if (!b.getAbilities().instabuild) {
                g.hurtAndBreak(1, b, x -> {});
                ExoData.setArm(c, d, g.isEmpty() ? ItemStack.EMPTY : g);
                b.getInventory().setChanged();
            }
        }
    }

    public static void armMine(net.minecraft.server.level.ServerPlayer a, BlockPos b, int c) {
        ItemStack d = a.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isPowered(d) || !ExoData.isArmsEnabled(d) || !a.getMainHandItem().isEmpty()) {
            MINING.remove(a.getUUID());
            return;
        }
        Level e = a.level();
        if (!e.hasChunkAt(b) || a.blockPosition().distSqr(b) > 36) {
            MINING.remove(a.getUUID());
            return;
        }
        BlockState f = e.getBlockState(b);
        if (f.isAir() || f.getDestroySpeed(e, b) < 0) {
            MINING.remove(a.getUUID());
            return;
        }
        if (c < 0 || c >= ExoData.getArmCount(d)) {
            MINING.remove(a.getUUID());
            return;
        }
        int q = c;
        if (f.getBlock() instanceof FlowerBedBlock) {
            if (ExoData.isGardener(ExoData.getArm(d, q)) && FlowerBedBlock.harvest(e, b, f)) {
                MINING.remove(a.getUUID());
                return;
            }
        }
        ItemStack j = ExoData.getArm(d, q);
        if (!ExoArmActions.canMine(j, f)) {
            MINING.remove(a.getUUID());
            return;
        }
        int g = q;
        float h = j.getDestroySpeed(f);
        if (ExoData.isDigger(j)) h *= Math.max(1, ExoData.countSameArms(d, q));
        MineState l = MINING.computeIfAbsent(a.getUUID(), x -> new MineState());
        if (!b.equals(l.pos)) {
            l.pos = b.immutable();
            l.progress = 0;
        }
        float m = f.getDestroySpeed(e, b) <= 0 ? 1f : h / f.getDestroySpeed(e, b) / 30f;
        l.progress += m;
        if (l.progress < 1f) return;
        ItemStack n = ExoData.getArm(d, g).copy();
        MINING.remove(a.getUUID());
        BlockEntity o = e.getBlockEntity(b);
        Block.dropResources(f, e, b, o, a, n);
        e.levelEvent(2001, b, Block.getId(f));
        e.removeBlock(b, false);
        if (!a.getAbilities().instabuild) {
            n.hurtAndBreak(1, a, x -> {});
            ExoData.setArm(d, g, n.isEmpty() ? ItemStack.EMPTY : n);
            a.getInventory().setChanged();
        }
    }
}