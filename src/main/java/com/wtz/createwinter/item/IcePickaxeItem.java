package com.wtz.createwinter.item;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class IcePickaxeItem extends PickaxeItem {
    public IcePickaxeItem(Properties a) {
        super(Tiers.IRON, 1, -2.8f, a);
    }

    public static boolean isCoated(ItemStack a) {
        return a.getOrCreateTag().getBoolean("FrostCoated");
    }

    public static boolean isIce(BlockState a) {
        return a.is(Blocks.ICE) || a.is(Blocks.PACKED_ICE) || a.is(Blocks.BLUE_ICE) || a.is(Blocks.FROSTED_ICE)
                || a.is(Blocks.SNOW_BLOCK) || a.is(Blocks.SNOW) || a.is(Blocks.POWDER_SNOW)
                || a.is(ModBlocks.ICE_BRICKS.get()) || a.is(ModBlocks.FROST_BRICKS.get());
    }

    @Override
    public float getDestroySpeed(ItemStack a, BlockState b) {
        if (isIce(b)) return isCoated(a) ? 18f : 10f;
        return super.getDestroySpeed(a, b);
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("item.create_winter.ice_pickaxe.desc").withStyle(ChatFormatting.GRAY));
        if (isCoated(a)) c.add(Component.translatable("tooltip.create_winter.ice_pickaxe.coated").withStyle(ChatFormatting.AQUA));
        else c.add(Component.translatable("tooltip.create_winter.ice_pickaxe.coat_hint").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public InteractionResult useOn(UseOnContext a) {
        if (a.getLevel().isClientSide) return InteractionResult.PASS;
        Player b = a.getPlayer();
        if (b == null) return InteractionResult.PASS;
        if (!isCoated(a.getItemInHand()) && b.getOffhandItem().is(ModBlocks.FROST_COATING.get())) {
            a.getItemInHand().getOrCreateTag().putBoolean("FrostCoated", true);
            if (!b.getAbilities().instabuild) b.getOffhandItem().shrink(1);
            a.getLevel().playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.POWDER_SNOW_PLACE, SoundSource.PLAYERS, 1f, 1.5f);
            b.getInventory().setChanged();
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        if (!isCoated(d) && b.getOffhandItem().is(ModBlocks.FROST_COATING.get())) {
            if (!a.isClientSide) {
                d.getOrCreateTag().putBoolean("FrostCoated", true);
                if (!b.getAbilities().instabuild) b.getOffhandItem().shrink(1);
                a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.POWDER_SNOW_PLACE, SoundSource.PLAYERS, 1f, 1.5f);
                b.getInventory().setChanged();
            }
            return InteractionResultHolder.sidedSuccess(d, a.isClientSide);
        }
        BlockHitResult e = getPlayerPOVHitResult(a, b, ClipContext.Fluid.NONE);
        if (e.getType() == HitResult.Type.BLOCK && isIce(a.getBlockState(e.getBlockPos()))) {
            b.startUsingItem(c);
            return InteractionResultHolder.consume(d);
        }
        return InteractionResultHolder.pass(d);
    }

    @Override
    public int getUseDuration(ItemStack a) {
        return 7200;
    }

    @Override
    public void onUseTick(Level a, LivingEntity b, ItemStack c, int d) {
        if (!(b instanceof Player e)) return;
        BlockHitResult f = getPlayerPOVHitResult(a, e, ClipContext.Fluid.NONE);
        if (f.getType() != HitResult.Type.BLOCK || !isIce(a.getBlockState(f.getBlockPos()))) {
            if (!a.isClientSide) e.stopUsingItem();
            return;
        }
        BlockPos g = f.getBlockPos();
        Vec3 h = e.getDeltaMovement();
        Vec3 i = Vec3.atCenterOf(g).subtract(e.getEyePosition()).normalize();
        double j = e.getXRot() < -18 ? 0.16 : (e.getXRot() > 18 ? -0.12 : 0.0);
        double k = isCoated(c) ? 0.12 : 0.08;
        e.setDeltaMovement(h.x * 0.35 + i.x * k, j, h.z * 0.35 + i.z * k);
        e.fallDistance = 0;
        e.hurtMarked = true;
        if (a instanceof ServerLevel l && e.tickCount % 3 == 0) {
            l.sendParticles(ParticleTypes.SNOWFLAKE, e.getX(), e.getY() + 0.8, e.getZ(), 2, 0.18, 0.18, 0.18, 0.01);
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack a, LivingEntity b, LivingEntity c) {
        b.setTicksFrozen(Math.min(600, b.getTicksFrozen() + (isCoated(a) ? 80 : 30)));
        return super.hurtEnemy(a, b, c);
    }
}