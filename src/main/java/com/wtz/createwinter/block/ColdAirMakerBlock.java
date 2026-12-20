package com.wtz.createwinter.block;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;
import com.wtz.createwinter.item.ColdAirGunItem;
import com.wtz.createwinter.item.PortableColdAirTankItem;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ColdAirMakerBlock extends DirectionalKineticBlock implements IBE<ColdAirMakerBlockEntity>, ICogWheel {
    public ColdAirMakerBlock(Properties p) {
        super(p);
    }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return Shapes.block();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState s) {
        return s.getValue(FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader w, BlockPos p, BlockState s, Direction f) {
        return f.getAxis() == s.getValue(FACING).getAxis();
    }

    @Override
    public Class<ColdAirMakerBlockEntity> getBlockEntityClass() {
        return ColdAirMakerBlockEntity.class;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new ColdAirMakerBlockEntity(a, b);
    }

    @Override
    public BlockEntityType<? extends ColdAirMakerBlockEntity> getBlockEntityType() {
        return ModBlocks.COLD_AIR_MAKER_ENTITY.get();
    }

    @Override
    public BlockState getRotatedBlockState(BlockState a, Direction b) {
        return a.setValue(FACING, a.getValue(FACING).getOpposite());
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        ItemStack g = d.getItemInHand(e);
        BlockEntity h = b.getBlockEntity(c);
        if (!(h instanceof ColdAirMakerBlockEntity i)) return InteractionResult.PASS;
        if (g.isEmpty()) {
            if (!b.isClientSide && d instanceof net.minecraft.server.level.ServerPlayer sp) com.wtz.createwinter.menu.MachineMenu.open(sp, com.wtz.createwinter.menu.MachineKind.COLD_AIR_MAKER, c);
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (g.getItem() instanceof ColdAirGunItem) {
            int j = Math.min(i.getColdAir(), ColdAirGunItem.CAPACITY - ColdAirGunItem.getColdAir(g));
            if (j <= 0) return InteractionResult.PASS;
            if (!b.isClientSide) {
                int k = i.drainColdAir(j);
                ColdAirGunItem.addColdAir(g, k);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 0.8f, 1.4f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (g.getItem() instanceof PortableColdAirTankItem) {
            int j = Math.min(i.getColdAir(), PortableColdAirTankItem.CAPACITY - PortableColdAirTankItem.getColdAir(g));
            if (j <= 0) return InteractionResult.PASS;
            if (!b.isClientSide) {
                int k = i.drainColdAir(j);
                PortableColdAirTankItem.setColdAir(g, PortableColdAirTankItem.getColdAir(g) + k);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 0.8f, 1.4f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (!g.is(Items.BUCKET)) return InteractionResult.PASS;
        if (!i.hasColdAir()) return InteractionResult.PASS;
        if (!b.isClientSide) {
            i.drainTank();
            com.wtz.createwinter.util.Hands.fill(d, e, g, new ItemStack(ModBlocks.COLD_AIR_BUCKET.get()));
            b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 1.0f, 1.1f);
        }
        return InteractionResult.sidedSuccess(b.isClientSide);
    }
}