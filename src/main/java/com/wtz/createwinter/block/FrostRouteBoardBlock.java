package com.wtz.createwinter.block;

import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.wtz.createwinter.item.FrostCompassItem;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class FrostRouteBoardBlock extends Block {
    public FrostRouteBoardBlock(Properties a) {
        super(a);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        if (!b.isClientSide) {
            BlockPos g = null;
            int h = 24 * 24 + 1;
            for (BlockPos i : BlockPos.betweenClosed(c.offset(-24, -8, -24), c.offset(24, 8, 24))) {
                if (!(b.getBlockEntity(i) instanceof StationBlockEntity j)) continue;
                GlobalStation k = j.getStation();
                if (k == null) continue;
                int l = (int) i.distSqr(c);
                if (l < h) {
                    h = l;
                    g = i.immutable();
                }
            }
            if (g != null) {
                StationBlockEntity j = (StationBlockEntity) b.getBlockEntity(g);
                GlobalStation k = j.getStation();
                int l = (int) Math.sqrt(h);
                d.displayClientMessage(Component.translatable("message.create_winter.route_station", k.name, Component.translatable("message.create_winter.dir." + FrostCompassItem.dirKey(c, g)), l), false);
            } else {
                d.displayClientMessage(Component.translatable("message.create_winter.route_none"), false);
            }
            BlockPos m = null;
            int n = 24 * 24 + 1;
            for (BlockPos o : BlockPos.betweenClosed(c.offset(-24, -8, -24), c.offset(24, 8, 24))) {
                if (!b.getBlockState(o).is(ModBlocks.ICE_OUTPOST.get())) continue;
                int p = (int) o.distSqr(c);
                if (p < n) {
                    n = p;
                    m = o.immutable();
                }
            }
            if (m != null) {
                d.displayClientMessage(Component.translatable("message.create_winter.route_outpost", Component.translatable("message.create_winter.dir." + FrostCompassItem.dirKey(c, m)), (int) Math.sqrt(n)), false);
            }
        }
        return InteractionResult.sidedSuccess(b.isClientSide);
    }
}