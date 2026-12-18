package com.wtz.createwinter.block;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class IncenseBlock extends BaseEntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public IncenseBlock(Properties a) {
        super(a);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> a) {
        a.add(LIT);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext a) {
        return defaultBlockState().setValue(LIT, false);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new IncenseBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return a.isClientSide ? null : createTickerHelper(c, ModBlocks.INCENSE_ENTITY.get(), IncenseBlockEntity::tick);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        ItemStack g = d.getItemInHand(e);
        boolean h = a.getValue(LIT);
        boolean i = g.is(Items.FLINT_AND_STEEL) || g.is(Items.FIRE_CHARGE);
        if (!i && !g.isEmpty()) return InteractionResult.PASS;
        if (!b.isClientSide) {
            boolean j = !h;
            b.setBlockAndUpdate(c, a.setValue(LIT, j));
            if (b.getBlockEntity(c) instanceof IncenseBlockEntity k) k.setTimer(0);
            b.playSound(null, c, j ? SoundEvents.FIRECHARGE_USE : SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, j ? 1.2f : 0.9f);
            if (g.is(Items.FLINT_AND_STEEL)) g.hurtAndBreak(1, d, p -> p.broadcastBreakEvent(e));
            if (g.is(Items.FIRE_CHARGE) && !d.getAbilities().instabuild) g.shrink(1);
        }
        return InteractionResult.sidedSuccess(b.isClientSide);
    }

    @Override
    public void animateTick(BlockState a, Level b, BlockPos c, net.minecraft.util.RandomSource d) {
        if (!a.getValue(LIT)) return;
        b.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.getX() + 0.5 + d.nextDouble() * 0.2 - 0.1, c.getY() + 1.0, c.getZ() + 0.5 + d.nextDouble() * 0.2 - 0.1, 0.0, 0.02, 0.0);
        if (d.nextInt(3) == 0) b.addParticle(ParticleTypes.HAPPY_VILLAGER, c.getX() + 0.5 + d.nextDouble() * 0.8 - 0.4, c.getY() + 0.9, c.getZ() + 0.5 + d.nextDouble() * 0.8 - 0.4, 0.0, 0.01, 0.0);
    }
}