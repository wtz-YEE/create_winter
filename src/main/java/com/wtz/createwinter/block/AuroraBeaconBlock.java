package com.wtz.createwinter.block;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.util.Hands;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public class AuroraBeaconBlock extends BaseEntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final IntegerProperty TIER = IntegerProperty.create("tier", 0, 2);

    public AuroraBeaconBlock(Properties a) {
        super(a);
        registerDefaultState(stateDefinition.any().setValue(LIT, false).setValue(TIER, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> a) {
        a.add(LIT, TIER);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext a) {
        return defaultBlockState().setValue(LIT, a.getLevel().hasNeighborSignal(a.getClickedPos()));
    }

    @Override
    public void neighborChanged(BlockState a, Level b, BlockPos c, Block d, BlockPos e, boolean f) {
        boolean g = b.hasNeighborSignal(c);
        if (a.getValue(LIT) != g) b.setBlock(c, a.setValue(LIT, g), 3);
    }

    @Override
    public int getLightEmission(BlockState a, BlockGetter b, BlockPos c) {
        return a.getValue(LIT) ? 15 : 4;
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new AuroraBeaconBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return a.isClientSide ? null : createTickerHelper(c, ModBlocks.AURORA_BEACON_ENTITY.get(), AuroraBeaconBlockEntity::tick);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof AuroraBeaconBlockEntity g)) return InteractionResult.PASS;
        ItemStack h = d.getItemInHand(e);
        if (h.isEmpty()) {
            if (!b.isClientSide && d instanceof net.minecraft.server.level.ServerPlayer sp) com.wtz.createwinter.menu.MachineMenu.open(sp, com.wtz.createwinter.menu.MachineKind.AURORA_BEACON, c);
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (h.is(ModBlocks.FROST_CRYSTAL.get())) {
            int i = a.getValue(TIER);
            if (i >= 2) return InteractionResult.PASS;
            if (!b.isClientSide) {
                b.setBlock(c, a.setValue(TIER, i + 1), 3);
                if (!d.getAbilities().instabuild) h.shrink(1);
                b.playSound(null, c, SoundEvents.AMETHYST_CLUSTER_PLACE, SoundSource.BLOCKS, 1f, 1.4f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (h.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            if (g.getCold() + 1000 > AuroraBeaconBlockEntity.CAPACITY) return InteractionResult.PASS;
            if (!b.isClientSide) {
                g.addCold(1000);
                Hands.give(d, e, h, new ItemStack(Items.BUCKET));
                b.playSound(null, c, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (h.is(Items.BUCKET)) {
            if (g.getCold() < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                g.drainCold(1000);
                Hands.fill(d, e, h, new ItemStack(ModBlocks.COLD_AIR_BUCKET.get()));
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 1f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }
}