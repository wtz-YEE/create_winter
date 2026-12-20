package com.wtz.createwinter.block;

import com.wtz.createwinter.item.PetalColors;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public class FlowerBedBlock extends BaseEntityBlock {
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 2);

    public FlowerBedBlock(Properties a) {
        super(a);
        registerDefaultState(stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> a) {
        a.add(AGE);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new FlowerBedBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return a.isClientSide ? null : createTickerHelper(c, ModBlocks.FLOWER_BED_ENTITY.get(), FlowerBedBlockEntity::tick);
    }

    public static boolean harvest(Level a, BlockPos b, BlockState c) {
        if (c.getValue(AGE) < 2) return false;
        if (!(a.getBlockEntity(b) instanceof FlowerBedBlockEntity d)) return false;
        int e = d.getPlanted();
        String f = d.getFlower();
        if (e <= 0 || f.isEmpty()) return false;
        boolean h = false;
        for (int k = 0; k < d.getOut().getSlots(); k++) if (!d.getOut().getStackInSlot(k).isEmpty()) h = true;
        if (h) d.popOutputs(a, b);
        else {
            popResource(a, b, new ItemStack(PetalColors.petal(f), e));
            popResource(a, b, new ItemStack(ModBlocks.NECTAR.get(), 1));
        }
        d.setGrowth(0);
        a.setBlockAndUpdate(b, c.setValue(AGE, 0));
        a.playSound(null, b, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 0.9f, 1.1f);
        return true;
    }

    @Override
    public void playerDestroy(Level a, Player b, BlockPos c, BlockState d, BlockEntity e, ItemStack f) {
        if (e instanceof FlowerBedBlockEntity g && !b.getAbilities().instabuild) {
            if (g.getPlanted() > 0 && !g.getFlower().isEmpty()) {
                ItemStack h = g.getFlowerStack();
                if (!h.isEmpty()) Block.popResource(a, c, new ItemStack(h.getItem(), g.getPlanted()));
            }
            for (int i = 0; i < g.getOut().getSlots(); i++) {
                ItemStack j = g.getOut().getStackInSlot(i);
                if (!j.isEmpty()) Block.popResource(a, c, j.copy());
            }
        }
        super.playerDestroy(a, b, c, d, e, f);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof FlowerBedBlockEntity g)) return InteractionResult.PASS;
        ItemStack h = d.getItemInHand(e);
        if (a.getValue(AGE) >= 2 && h.isEmpty() && !d.isShiftKeyDown()) {
            if (!b.isClientSide) harvest(b, c, a);
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (h.isEmpty() && (a.getValue(AGE) < 2 || d.isShiftKeyDown())) {
            if (!b.isClientSide && d instanceof net.minecraft.server.level.ServerPlayer sp) com.wtz.createwinter.menu.MachineMenu.open(sp, com.wtz.createwinter.menu.MachineKind.FLOWER_BED, c);
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (!h.isEmpty() && h.getItem() instanceof BlockItem i && i.getBlock().defaultBlockState().is(BlockTags.SMALL_FLOWERS) && g.getPlanted() < 4 && a.getValue(AGE) < 2) {
            String j = PetalColors.flowerOf(h);
            if (g.getPlanted() > 0 && !j.equals(g.getFlower())) return InteractionResult.PASS;
            if (!b.isClientSide) {
                g.setFlower(j);
                g.setPlanted(g.getPlanted() + 1);
                g.setGrowth(0);
                b.setBlockAndUpdate(c, a.setValue(AGE, 1));
                if (!d.getAbilities().instabuild) h.shrink(1);
                b.playSound(null, c, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.8f, 1.2f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }
}