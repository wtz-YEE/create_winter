package com.wtz.createwinter.block;

import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.items.ItemHandlerHelper;

public class FireStillBlock extends BaseEntityBlock {
    public FireStillBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new FireStillBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return a.isClientSide ? null : createTickerHelper(c, ModBlocks.FIRE_STILL_ENTITY.get(), FireStillBlockEntity::tick);
    }

    @Override
    public void onRemove(BlockState a, Level b, BlockPos c, BlockState d, boolean e) {
        if (!a.is(d.getBlock()) && b.getBlockEntity(c) instanceof FireStillBlockEntity g) {
            for (int i = 0; i < g.getInventory().getSlots(); i++) {
                ItemStack h = g.getInventory().getStackInSlot(i);
                if (!h.isEmpty()) Block.popResource(b, c, h);
            }
        }
        super.onRemove(a, b, c, d, e);
    }

    public static int heatLevel(Level a, BlockPos b) {
        BlockPos[] c = {b.below(), b.above(), b.north(), b.south(), b.east(), b.west()};
        int d = 0;
        for (BlockPos e : c) {
            BlockState f = a.getBlockState(e);
            Block g = f.getBlock();
            if (g == Blocks.FIRE || g == Blocks.SOUL_FIRE) return 2;
            if (g instanceof CampfireBlock && f.getValue(CampfireBlock.LIT)) return 2;
            if (g instanceof BrazierBlock && f.getValue(BrazierBlock.LIT)) return 2;
            if (g == Blocks.LAVA || g == Blocks.MAGMA_BLOCK) d = 1;
        }
        return d;
    }

    public static boolean hasHeat(Level a, BlockPos b) {
        return heatLevel(a, b) > 0;
    }

    public static boolean hasStrongHeat(Level a, BlockPos b) {
        return heatLevel(a, b) == 2;
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof FireStillBlockEntity g)) return InteractionResult.PASS;
        ItemStack h = d.getItemInHand(e);
        if (!h.isEmpty()) {
            if (h.is(ModBlocks.CONDENSER_COIL.get())) {
                if (!g.hasCoil()) {
                    if (!b.isClientSide) {
                        g.setCoil(true);
                        if (!d.getAbilities().instabuild) h.shrink(1);
                        b.playSound(null, c, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.6f, 1.4f);
                        b.sendBlockUpdated(c, a, a, 3);
                    }
                    return InteractionResult.sidedSuccess(b.isClientSide);
                }
                return InteractionResult.PASS;
            }
            if (h.is(ModBlocks.MASH.get()) || h.is(net.minecraft.world.item.Items.GLASS_BOTTLE) || h.is(ModBlocks.ICE_BOTTLE.get()) || h.is(ModBlocks.ICE_CUP.get())) {
                if (!b.isClientSide) {
                    int slot = h.is(ModBlocks.MASH.get()) ? 0 : 1;
                    ItemStack cur = g.getInventory().getStackInSlot(slot);
                    if (cur.isEmpty() || (cur.is(h.getItem()) && cur.getCount() < cur.getMaxStackSize())) {
                        ItemStack add = h.copy();
                        add.setCount(1);
                        if (cur.isEmpty()) g.getInventory().setStackInSlot(slot, add);
                        else cur.grow(1);
                        if (!d.getAbilities().instabuild) h.shrink(1);
                        g.setChanged();
                        b.playSound(null, c, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.7f, 1.2f);
                    }
                }
                return InteractionResult.sidedSuccess(b.isClientSide);
            }
            return InteractionResult.PASS;
        }
        if (!b.isClientSide && d instanceof net.minecraft.server.level.ServerPlayer sp) com.wtz.createwinter.menu.MachineMenu.open(sp, com.wtz.createwinter.menu.MachineKind.FIRE_STILL, c);
        return InteractionResult.sidedSuccess(b.isClientSide);
    }
}