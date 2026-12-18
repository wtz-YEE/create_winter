package com.wtz.createwinter.item;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class FrostCompassItem extends Item {
    public FrostCompassItem(Properties a) {
        super(a);
    }

    public static String dirKey(BlockPos a, BlockPos b) {
        int c = b.getX() - a.getX();
        int d = b.getZ() - a.getZ();
        if (c == 0 && d == 0) return "here";
        if (Math.abs(c) <= Math.abs(d) * 0.4142) return d > 0 ? "south" : "north";
        if (Math.abs(d) <= Math.abs(c) * 0.4142) return c > 0 ? "east" : "west";
        if (c > 0) return d > 0 ? "southeast" : "northeast";
        return d > 0 ? "southwest" : "northwest";
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("item.create_winter.frost_compass.desc").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        if (!a.isClientSide) {
            BlockPos e = b.blockPosition();
            BlockPos f = null;
            int g = 48 * 48 + 1;
            for (BlockPos h : BlockPos.betweenClosed(e.offset(-48, -16, -48), e.offset(48, 16, 48))) {
                if (!a.hasChunkAt(h)) continue;
                BlockState i = a.getBlockState(h);
                if (!i.is(ModBlocks.FROST_CRYSTAL_GROWER.get()) && !i.is(ModBlocks.ICE_OUTPOST.get())) continue;
                int j = (int) h.distSqr(e);
                if (j < g) {
                    g = j;
                    f = h.immutable();
                }
            }
            if (f == null) {
                b.displayClientMessage(Component.translatable("message.create_winter.compass_none"), true);
            } else {
                int k = (int) Math.sqrt(g);
                Component l = Component.translatable(a.getBlockState(f).getBlock().getDescriptionId());
                b.displayClientMessage(Component.translatable("message.create_winter.compass_found", l, Component.translatable("message.create_winter.dir." + dirKey(e, f)), k), true);
                a.playSound(null, e, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 1.2f);
            }
            b.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(d, a.isClientSide);
    }
}