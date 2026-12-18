package com.wtz.createwinter.item;

import com.wtz.createwinter.block.BouquetBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class BouquetItem extends BlockItem {
    public BouquetItem(Block a, Properties b) {
        super(a, b);
    }

    @Override
    public InteractionResult place(BlockPlaceContext a) {
        int[] b = null;
        ItemStack c = a.getItemInHand();
        if (c.hasTag() && c.getTag().contains("Colors")) b = c.getTag().getIntArray("Colors");
        InteractionResult d = super.place(a);
        if (d.consumesAction() && !a.getLevel().isClientSide && b != null) {
            BlockPos e = a.getClickedPos().relative(a.getClickedFace());
            BlockEntity f = a.getLevel().getBlockEntity(e);
            if (!(f instanceof BouquetBlockEntity)) f = a.getLevel().getBlockEntity(a.getClickedPos());
            if (f instanceof BouquetBlockEntity g) g.setColors(b);
        }
        return d;
    }
}