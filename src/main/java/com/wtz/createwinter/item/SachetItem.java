package com.wtz.createwinter.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class SachetItem extends Item implements Equipable {
    public SachetItem(Properties a) {
        super(a);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        return this.swapWithEquipmentSlot(this, a, b, c);
    }

    @Override
    public void inventoryTick(ItemStack a, Level b, Entity c, int d, boolean e) {
        if (b instanceof ServerLevel f && c instanceof LivingEntity g && g.getItemBySlot(EquipmentSlot.HEAD) == a && d % 12 == 0) {
            f.sendParticles(ParticleTypes.HAPPY_VILLAGER, g.getX(), g.getEyeY() + 0.2, g.getZ(), 2, 0.3, 0.25, 0.3, 0.01);
        }
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("item.create_winter.sachet.desc").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}