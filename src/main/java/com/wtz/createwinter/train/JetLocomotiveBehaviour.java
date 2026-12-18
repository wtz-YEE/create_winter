package com.wtz.createwinter.train;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import com.wtz.createwinter.block.JetLocomotiveBlockEntity;
import com.wtz.createwinter.block.StationColdAirPortBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class JetLocomotiveBehaviour implements MovementBehaviour {
    @Override
    public void tick(MovementContext a) {
        if (a.world == null || a.world.isClientSide || a.blockEntityData == null) return;
        if (!(a.contraption.entity instanceof CarriageContraptionEntity b)) return;
        Carriage c = b.getCarriage();
        if (c == null || c.train == null) return;
        Train d = c.train;
        CompoundTag e = a.blockEntityData;
        int f = e.getInt("Nozzle");
        int g = e.getInt("ColdAir");
        int h = e.getInt("Tanks");
        int i = JetLocomotiveBlockEntity.BASE_CAPACITY + h * JetLocomotiveBlockEntity.TANK_CAPACITY;
        if (g > i) g = i;
        if (g < i && Math.abs(d.speed) < 0.02) g += refill(a, i - g);
        if (f > 0 && g > 0 && Math.abs(d.throttle) > 0.02 && !d.derailed) {
            int j = f == 1 ? 1 : (f == 2 ? 2 : 4);
            int k = Math.min(g, j);
            g -= k;
            TrainJetManager.report(d.id, f);
            int l = e.getInt("Blow") + 1;
            if (l % 3 == 0) blow(a);
            e.putInt("Blow", l % 100);
        }
        e.putInt("ColdAir", g);
    }

    private static int refill(MovementContext a, int b) {
        BlockPos c = BlockPos.containing(a.position);
        int d = 0;
        for (BlockPos e : BlockPos.betweenClosed(c.offset(-3, -2, -3), c.offset(3, 2, 3))) {
            if (d >= b) break;
            if (a.world.getBlockEntity(e) instanceof StationColdAirPortBlockEntity f) {
                int g = Math.min(Math.min(200, b - d), f.getColdAir());
                if (g > 0) {
                    f.drainColdAir(g);
                    d += g;
                }
            }
        }
        return d;
    }

    private static void blow(MovementContext a) {
        BlockPos b = BlockPos.containing(a.position);
        for (BlockPos c : BlockPos.betweenClosed(b.offset(-2, -2, -2), b.offset(2, 1, 2))) {
            if (a.world.getBlockEntity(c) != null) continue;
            BlockState d = a.world.getBlockState(c);
            if (d.is(Blocks.SNOW) || d.is(Blocks.POWDER_SNOW)) a.world.removeBlock(c, false);
        }
    }
}