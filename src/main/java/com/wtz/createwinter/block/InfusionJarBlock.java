package com.wtz.createwinter.block;

import com.wtz.createwinter.item.VodkaBottleItem;
import com.wtz.createwinter.menu.MachineKind;
import com.wtz.createwinter.menu.MachineMenu;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.items.ItemHandlerHelper;

public class InfusionJarBlock extends BaseEntityBlock {
    public InfusionJarBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new InfusionJarBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return a.isClientSide ? null : createTickerHelper(c, ModBlocks.INFUSION_JAR_ENTITY.get(), InfusionJarBlockEntity::tick);
    }

    @Override
    public void onRemove(BlockState a, Level b, BlockPos c, BlockState d, boolean e) {
        if (!a.is(d.getBlock()) && b.getBlockEntity(c) instanceof InfusionJarBlockEntity g) {
            for (int i = 0; i < g.getInventory().getSlots(); i++) {
                ItemStack h = g.getInventory().getStackInSlot(i);
                if (!h.isEmpty()) Block.popResource(b, c, h);
            }
        }
        super.onRemove(a, b, c, d, e);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof InfusionJarBlockEntity g)) return InteractionResult.PASS;
        ItemStack h = d.getItemInHand(e);
        if (!h.isEmpty()) {
            if (h.getItem() instanceof VodkaBottleItem || InfusionJarBlockEntity.flavorItem(h)) {
                if (!b.isClientSide) {
                    ItemStack i;
                    if (h.getItem() instanceof VodkaBottleItem) i = g.insertBase(h.copy());
                    else {
                        i = g.insertFlavorOnly(h.copy(), 1);
                        if (i.getCount() == h.getCount()) i = g.insertFlavorOnly(h.copy(), 2);
                    }
                    if (i.getCount() != h.getCount()) {
                        if (!d.getAbilities().instabuild) d.setItemInHand(e, i);
                        b.playSound(null, c, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.6f, 1.2f);
                    }
                }
                return InteractionResult.sidedSuccess(b.isClientSide);
            }
        }
        if (!b.isClientSide && d instanceof ServerPlayer sp) MachineMenu.open(sp, MachineKind.INFUSION_JAR, c);
        return InteractionResult.sidedSuccess(b.isClientSide);
    }
}
