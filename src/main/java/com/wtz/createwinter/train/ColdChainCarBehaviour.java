package com.wtz.createwinter.train;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import com.wtz.createwinter.block.ColdChainCarBlockEntity;
import com.wtz.createwinter.block.StationColdAirPortBlockEntity;
import com.wtz.createwinter.item.Perishables;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ColdChainCarBehaviour implements MovementBehaviour {
    @Override
    public void tick(MovementContext a) {
        if (a.world == null || a.world.isClientSide || a.blockEntityData == null) return;
        if (!(a.contraption.entity instanceof CarriageContraptionEntity b)) return;
        Carriage c = b.getCarriage();
        if (c == null || c.train == null) return;
        Train d = c.train;
        CompoundTag e = a.blockEntityData;
        int f = e.getInt("ColdAir");
        if (f > ColdChainCarBlockEntity.CAPACITY) f = ColdChainCarBlockEntity.CAPACITY;
        if (f < ColdChainCarBlockEntity.CAPACITY && Math.abs(d.speed) < 0.02) f += refill(a, ColdChainCarBlockEntity.CAPACITY - f);
        int g = e.getInt("Tick") + 1;
        e.putInt("Tick", g);
        if (g % 20 == 0) {
            if (f > 0) {
                f--;
                aura(a);
            }
        }
        e.putInt("ColdAir", f);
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

    private static void aura(MovementContext a) {
        Vec3 b = a.position;
        AABB c = new AABB(b.x - 5, b.y - 3, b.z - 5, b.x + 5, b.y + 4, b.z + 5);
        for (ItemEntity d : a.world.getEntitiesOfClass(ItemEntity.class, c)) {
            ItemStack e = d.getItem();
            if (Perishables.is(e)) Perishables.preserve(e);
        }
        for (Entity f : a.world.getEntitiesOfClass(Entity.class, c)) {
            if (f.isOnFire()) f.setRemainingFireTicks(0);
        }
    }
}