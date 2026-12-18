package com.wtz.createwinter.item;

import com.wtz.createwinter.entity.FrostGrenadeEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class FrostGrenadeItem extends Item {
    public FrostGrenadeItem(Properties a) {
        super(a);
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("item.create_winter.frost_grenade.desc").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        if (!a.isClientSide) {
            FrostGrenadeEntity e = new FrostGrenadeEntity(a, b);
            e.shootFromRotation(b, b.getXRot(), b.getYRot(), 0f, 1.15f, 1.0f);
            a.addFreshEntity(e);
            if (!b.getAbilities().instabuild) d.shrink(1);
            a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.8f, 1.2f);
        }
        b.getCooldowns().addCooldown(this, 10);
        return InteractionResultHolder.sidedSuccess(d, a.isClientSide);
    }
}