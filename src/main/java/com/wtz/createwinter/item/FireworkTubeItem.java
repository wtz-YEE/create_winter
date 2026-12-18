package com.wtz.createwinter.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class FireworkTubeItem extends Item {
    public FireworkTubeItem(Properties a) {
        super(a);
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("item.create_winter.firework_tube.desc").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        if (!a.isClientSide) {
            ItemStack e = new ItemStack(Items.FIREWORK_ROCKET);
            CompoundTag f = e.getOrCreateTag();
            CompoundTag g = new CompoundTag();
            g.putByte("Flight", (byte) 1);
            ListTag h = new ListTag();
            CompoundTag i = new CompoundTag();
            i.putByte("Type", (byte) 1);
            i.putIntArray("Colors", new int[]{0x7FD8F5, 0xFFB3D1, 0xFFE08A});
            h.add(i);
            CompoundTag j = new CompoundTag();
            j.putByte("Type", (byte) 0);
            j.putIntArray("Colors", new int[]{0xB8F0FF, 0xFFFFFF});
            h.add(j);
            g.put("Explosions", h);
            f.put("Fireworks", g);
            FireworkRocketEntity k = new FireworkRocketEntity(a, b.getX(), b.getEyeY() - 0.15, b.getZ(), e);
            k.setDeltaMovement(b.getLookAngle().scale(0.35));
            a.addFreshEntity(k);
            if (!b.getAbilities().instabuild) d.shrink(1);
            a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.9f, 1.1f);
        }
        b.getCooldowns().addCooldown(this, 12);
        return InteractionResultHolder.sidedSuccess(d, a.isClientSide);
    }
}