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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class BrazierBlock extends BaseEntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public BrazierBlock(Properties a) {
        super(a);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> a) {
        a.add(LIT);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new BrazierBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return a.isClientSide ? null : createTickerHelper(c, ModBlocks.BRAZIER_ENTITY.get(), BrazierBlockEntity::tick);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (d.isShiftKeyDown() || !d.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (!b.isClientSide) {
            boolean g = a.getValue(LIT);
            b.setBlockAndUpdate(c, a.setValue(LIT, !g));
            b.playSound(null, c, !g ? SoundEvents.FIRECHARGE_USE : SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, !g ? 1.0f : 0.9f);
        }
        return InteractionResult.sidedSuccess(b.isClientSide);
    }

    @Override
    public void animateTick(BlockState a, Level b, BlockPos c, net.minecraft.util.RandomSource d) {
        if (!a.getValue(LIT)) return;
        b.addParticle(ParticleTypes.FLAME, c.getX() + 0.5 + d.nextDouble() * 0.3 - 0.15, c.getY() + 0.75, c.getZ() + 0.5 + d.nextDouble() * 0.3 - 0.15, 0.0, 0.015, 0.0);
        if (d.nextInt(3) == 0) b.addParticle(ParticleTypes.SMOKE, c.getX() + 0.5, c.getY() + 0.9, c.getZ() + 0.5, 0.0, 0.04, 0.0);
    }
}