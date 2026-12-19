package com.wtz.createwinter.block;

import com.wtz.createwinter.item.VodkaBottleItem;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

public class VodkaBarrelBlock extends BaseEntityBlock {
    public VodkaBarrelBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new VodkaBarrelBlockEntity(a, b);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level a, BlockState b, BlockEntityType<T> c) {
        return a.isClientSide ? null : createTickerHelper(c, ModBlocks.VODKA_BARREL_ENTITY.get(), VodkaBarrelBlockEntity::tick);
    }

    @Override
    public void onRemove(BlockState a, Level b, BlockPos c, BlockState d, boolean e) {
        if (!a.is(d.getBlock()) && b.getBlockEntity(c) instanceof VodkaBarrelBlockEntity g) {
            for (int i = 0; i < g.getInventory().getSlots(); i++) {
                ItemStack h = g.getInventory().getStackInSlot(i);
                if (!h.isEmpty()) Block.popResource(b, c, h);
            }
        }
        super.onRemove(a, b, c, d, e);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!(b.getBlockEntity(c) instanceof VodkaBarrelBlockEntity g)) return InteractionResult.PASS;
        ItemStack h = d.getItemInHand(e);
        if (h.is(Items.NAME_TAG) && h.hasCustomHoverName()) {
            if (!b.isClientSide) {
                g.setLabel(h.getHoverName().getString());
                if (!d.getAbilities().instabuild) h.shrink(1);
                b.playSound(null, c, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        String f2 = flavorOf(h);
        if (f2 != null && "plain".equals(g.getExtra()) && g.countBottles() > 0) {
            if (!b.isClientSide) {
                g.setExtra(f2);
                if (!d.getAbilities().instabuild) h.shrink(1);
                b.playSound(null, c, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.7f, 1.3f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (h.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            if (!b.isClientSide) {
                boolean i = false;
                for (int j = 0; j < g.getInventory().getSlots(); j++) {
                    ItemStack k = g.getInventory().getStackInSlot(j);
                    if (!(k.getItem() instanceof VodkaBottleItem l)) continue;
                    if (l.getGrade() == VodkaBottleItem.PREMIUM) continue;
                    int m = VodkaBottleItem.getAged(k) >= 3 ? VodkaBottleItem.PREMIUM : VodkaBottleItem.CHILLED;
                    ItemStack n = new ItemStack(m == VodkaBottleItem.PREMIUM ? ModBlocks.PREMIUM_VODKA.get() : ModBlocks.CHILLED_VODKA.get(), k.getCount());
                    n.getOrCreateTag().putInt("Aged", VodkaBottleItem.getAged(k));
                    n.getOrCreateTag().putString("Flavor", VodkaBottleItem.getFlavor(k));
                    if ("plain".equals(VodkaBottleItem.getFlavor2(k)) && !"plain".equals(g.getExtra())) VodkaBottleItem.setFlavor2(n, g.getExtra());
                    if (!g.getLabel().isEmpty() && !n.hasCustomHoverName()) n.setHoverName(net.minecraft.network.chat.Component.literal(g.getLabel()));
                    if (g.getLabel().isEmpty() && k.hasCustomHoverName()) n.setHoverName(k.getHoverName().copy());
                    g.getInventory().setStackInSlot(j, n);
                    i = true;
                }
                if (i) {
                    ItemStack o = new ItemStack(Items.BUCKET);
                    if (!d.getAbilities().instabuild) {
                        if (h.getCount() == 1) d.setItemInHand(e, o);
                        else {
                            h.shrink(1);
                            if (!d.getInventory().add(o)) d.drop(o, false);
                        }
                    }
                    b.playSound(null, c, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 1.5f);
                }
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (!h.isEmpty()) {
            if (h.getItem() instanceof VodkaBottleItem) {
                if (!b.isClientSide) {
                    ItemStack i = ItemHandlerHelper.insertItem(g.getInventory(), h.copy(), false);
                    if (i.getCount() != h.getCount()) {
                        if (!d.getAbilities().instabuild) d.setItemInHand(e, i);
                        b.playSound(null, c, SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, 0.7f, 1.0f);
                    }
                }
                return InteractionResult.sidedSuccess(b.isClientSide);
            }
            return InteractionResult.PASS;
        }
        if (!b.isClientSide) {
            for (int i = 0; i < g.getInventory().getSlots(); i++) {
                ItemStack j = g.getInventory().getStackInSlot(i);
                if (!j.isEmpty()) {
                    ItemStack k = g.getInventory().extractItem(i, 1, false);
                    if (!"plain".equals(g.getExtra()) && "plain".equals(VodkaBottleItem.getFlavor2(k))) VodkaBottleItem.setFlavor2(k, g.getExtra());
                    if (!g.getLabel().isEmpty() && !k.hasCustomHoverName()) k.setHoverName(net.minecraft.network.chat.Component.literal(g.getLabel()));
                    if (!d.getInventory().add(k)) d.drop(k, false);
                    break;
                }
            }
            b.playSound(null, c, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 0.7f, 1.0f);
        }
        return InteractionResult.sidedSuccess(b.isClientSide);
    }

    private static String flavorOf(ItemStack a) {
        if (a.isEmpty()) return null;
        if (a.is(ModBlocks.NECTAR.get())) return "flower";
        if (a.is(Items.SWEET_BERRIES)) return "berry";
        if (a.is(Items.APPLE)) return "apple";
        if (a.is(ModBlocks.FROST_PETAL.get())) return "frost";
        if (a.is(ModBlocks.FLAME_PETAL.get())) return "flame";
        for (var b : ModBlocks.PETALS) if (a.is(b.get())) return "flower";
        return null;
    }
}