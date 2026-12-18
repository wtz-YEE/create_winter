package com.wtz.createwinter.block;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class IceOutpostBlock extends BaseEntityBlock {
    public IceOutpostBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new IceOutpostBlockEntity(a, b);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof IceOutpostBlockEntity g)) return InteractionResult.PASS;
        if (d.getItemInHand(e).getItem() instanceof BlockItem) return InteractionResult.PASS;
        if (!b.isClientSide) {
            if (!g.canClaim(b.getGameTime())) {
                long h = (g.getNextSupply() - b.getGameTime() + 19) / 20;
                d.displayClientMessage(Component.translatable("message.create_winter.outpost.cooldown", h).withStyle(ChatFormatting.GRAY), true);
                return InteractionResult.SUCCESS;
            }
            g.setNextSupply(b.getGameTime() + 24000);
            ItemStack[] i = {new ItemStack(ModBlocks.FROST_CRYSTAL.get(), 2), new ItemStack(ModBlocks.ICE_BOTTLE.get()), new ItemStack(ModBlocks.VODKA_BOTTLE.get())};
            for (ItemStack j : i) {
                if (!d.getInventory().add(j)) d.drop(j, false);
            }
            b.playSound(null, c, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1f, 1.2f);
            d.displayClientMessage(Component.translatable("message.create_winter.outpost.claimed").withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResult.sidedSuccess(b.isClientSide);
    }
}