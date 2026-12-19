package com.wtz.createwinter.block;

import com.wtz.createwinter.item.VodkaBottleItem;
import com.wtz.createwinter.item.WinterDrinkItem;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

public class BarrelTapBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public BarrelTapBlock(Properties a) {
        super(a);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> a) {
        a.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext a) {
        Direction b = a.getClickedFace();
        if (!b.getAxis().isHorizontal()) b = a.getHorizontalDirection();
        return defaultBlockState().setValue(FACING, b);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        ItemStack g = d.getItemInHand(e);
        if (!(g.getItem() instanceof WinterDrinkItem h) || h.getMode() != WinterDrinkItem.MUG) return InteractionResult.PASS;
        if (g.getTag() != null && g.getTag().getBoolean("MugFilled")) return InteractionResult.PASS;
        VodkaBarrelBlockEntity i = null;
        BlockPos j = c.relative(a.getValue(FACING).getOpposite());
        if (b.getBlockEntity(j) instanceof VodkaBarrelBlockEntity k) i = k;
        if (i == null) {
            for (Direction l : Direction.Plane.HORIZONTAL) {
                if (b.getBlockEntity(c.relative(l)) instanceof VodkaBarrelBlockEntity k) { i = k; break; }
            }
        }
        if (i == null) return InteractionResult.PASS;
        if (!b.isClientSide) {
            for (int l = 0; l < i.getInventory().getSlots(); l++) {
                ItemStack m = i.getInventory().getStackInSlot(l);
                if (!(m.getItem() instanceof VodkaBottleItem n)) continue;
                ItemStack o = i.getInventory().extractItem(l, 1, false);
                if (!o.isEmpty()) {
                    WinterDrinkItem.fillMug(g, n.getGrade(), VodkaBottleItem.getFlavor(o), VodkaBottleItem.getAged(o), VodkaBottleItem.getFlavor2(o), i.getLabel());
                    b.playSound(null, c, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 0.8f, 1.35f);
                    return InteractionResult.sidedSuccess(false);
                }
            }
            d.displayClientMessage(Component.translatable("message.create_winter.tap_empty").withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResult.sidedSuccess(b.isClientSide);
    }
}