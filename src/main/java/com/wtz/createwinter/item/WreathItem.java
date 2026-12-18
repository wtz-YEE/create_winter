package com.wtz.createwinter.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.UUID;

public class WreathItem extends BlockItem implements Equipable {
    private static final UUID A = UUID.fromString("7c1f0f9e-1d1e-4d1e-9a4d-0b1e6e1a2a01");

    public WreathItem(Block a, Properties b) {
        super(a, b);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        return swapWithEquipmentSlot(this, a, b, c);
    }

    @Override
    public net.minecraft.sounds.SoundEvent getEquipSound() {
        return SoundEvents.GRASS_PLACE;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot a) {
        Multimap<Attribute, AttributeModifier> b = super.getDefaultAttributeModifiers(a);
        if (a != EquipmentSlot.HEAD) return b;
        ImmutableMultimap.Builder<Attribute, AttributeModifier> c = ImmutableMultimap.builder();
        c.putAll(b);
        c.put(Attributes.ARMOR, new AttributeModifier(A, "wreath_armor", 1.0, AttributeModifier.Operation.ADDITION));
        return c.build();
    }
}