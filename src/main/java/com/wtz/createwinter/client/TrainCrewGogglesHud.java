package com.wtz.createwinter.client;

import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.wtz.createwinter.item.FrostCompassItem;
import com.wtz.createwinter.item.TrainCrewGogglesItem;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.apache.commons.lang3.tuple.MutablePair;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TrainCrewGogglesHud {
    private static BlockPos outpost;
    private static int outpostDist = -1;

    private static class Row {
        final Component t;
        final int c;
        final boolean bar;
        final float r;
        final int bc;

        Row(Component a, int b) {
            t = a;
            c = b;
            bar = false;
            r = 0;
            bc = 0;
        }

        Row(Component a, int b, float d, int e) {
            t = a;
            c = b;
            bar = true;
            r = d;
            bc = e;
        }
    }

    public static void render(GuiGraphics a, float b) {
        Minecraft c = Minecraft.getInstance();
        LocalPlayer d = c.player;
        if (d == null || c.level == null || c.options.hideGui) return;
        boolean e = false;
        for (ItemStack f : d.getArmorSlots()) {
            if (f.getItem() instanceof TrainCrewGogglesItem) {
                e = true;
                break;
            }
        }
        if (!e) return;
        if (d.tickCount % 40 == 0) scanOutpost(d);
        Component g = null;
        List<Row> h = new ArrayList<>();
        if (d.getVehicle() instanceof CarriageContraptionEntity i) {
            Carriage j = i.getCarriage();
            if (j != null && j.train != null) {
                Train k = j.train;
                g = k.name.copy();
                double l = Math.abs(k.speed) * 20.0;
                h.add(new Row(Component.translatable("hud.create_winter.goggles.speed", String.format(Locale.ROOT, "%.1f", l)), 0xFFFFFFFF, (float) Math.min(1.0, l / 50.0), 0xFF8FDBFF));
                h.add(new Row(Component.translatable(k.currentlyBackwards ? "hud.create_winter.goggles.dir_back" : "hud.create_winter.goggles.dir_fwd"), 0xFFCCEDFF));
                if (k.navigation != null && k.navigation.destination != null) {
                    h.add(new Row(Component.translatable("hud.create_winter.goggles.next", k.navigation.destination.name), 0xFFE4F7FF));
                }
                GlobalStation m = k.getCurrentStation();
                if (m != null) {
                    h.add(new Row(Component.translatable("hud.create_winter.goggles.at", m.name), 0xFFE4F7FF));
                }
                Contraption n = i.getContraption();
                if (n != null) {
                    int o = 0;
                    int p = 0;
                    int q = 0;
                    int r = 0;
                    int s = 0;
                    for (MutablePair<StructureTemplate.StructureBlockInfo, MovementContext> t : n.getActors()) {
                        CompoundTag u = t.getRight().blockEntityData;
                        if (u == null) continue;
                        if (u.contains("Tanks")) {
                            p += u.getInt("ColdAir");
                            o += 4000 + u.getInt("Tanks") * 8000;
                            q = Math.max(q, u.getInt("Nozzle"));
                        } else if (u.contains("ColdAir")) {
                            r += u.getInt("ColdAir");
                            s += 6000;
                        }
                    }
                    if (o > 0) {
                        float v = p / (float) o;
                        h.add(new Row(Component.translatable("hud.create_winter.goggles.jet_cold", p, o), 0xFFE4F7FF, v, v < 0.2f ? 0xFFE8A0B0 : 0xFF7CE8FF));
                        h.add(new Row(Component.translatable("hud.create_winter.goggles.jet_nozzle", Component.translatable("hud.create_winter.goggles.nozzle." + q)), 0xFFCCEDFF));
                    }
                    if (r > 0 || s > 0) {
                        float v = s <= 0 ? 0f : r / (float) s;
                        h.add(new Row(Component.translatable("hud.create_winter.goggles.chain_cold", r), 0xFFE4F7FF, v, v < 0.2f ? 0xFFE8A0B0 : 0xFF7CE8FF));
                    }
                }
            }
        }
        if (outpost != null) {
            h.add(new Row(Component.translatable("hud.create_winter.goggles.outpost", Component.translatable("message.create_winter.dir." + FrostCompassItem.dirKey(d.blockPosition(), outpost)), outpostDist), 0xFF9FE3FF));
        }
        if (g == null && h.isEmpty()) return;
        int i2 = 0;
        for (Row r2 : h) {
            i2 += r2.bar ? 18 : 11;
        }
        if (g != null) i2 += 16;
        int j2 = Math.max(g == null ? 0 : c.font.width(g) + 16, 96);
        for (Row r2 : h) {
            j2 = Math.max(j2, c.font.width(r2.t) + 20);
        }
        j2 += 12;
        i2 += 12;
        int k2 = a.guiWidth() - j2 - 8;
        int l2 = 14;
        IceUi.glass(a, k2, l2, j2, i2, 0xC214416B, 0x66204C74, 0xCC7BC5EB);
        int m2 = l2 + 6;
        if (g != null) {
            IceUi.crystal(a, k2 + 9, m2 + 3, 0xFF9FE3FF);
            a.drawString(c.font, g, k2 + 16, m2, 0xFFF4FCFF, true);
            a.fill(k2 + 7, m2 + 12, k2 + j2 - 7, m2 + 13, 0x669FE3FF);
            m2 += 16;
        }
        for (Row r2 : h) {
            a.fill(k2 + 6, m2 + 3, k2 + 8, m2 + 5, 0xFF7BC5EB);
            a.drawString(c.font, r2.t, k2 + 12, m2, r2.c, true);
            if (r2.bar) {
                IceUi.bar(a, k2 + 12, m2 + 11, j2 - 24, 3, r2.r, r2.bc, 0xFFFFFFFF);
                m2 += 18;
            } else {
                m2 += 11;
            }
        }
    }

    private static void scanOutpost(LocalPlayer a) {
        BlockPos b = a.blockPosition();
        BlockPos c = null;
        int d = 32 * 32 + 1;
        for (BlockPos e : BlockPos.betweenClosed(b.offset(-32, -12, -32), b.offset(32, 12, 32))) {
            if (!a.level().hasChunkAt(e)) continue;
            BlockState f = a.level().getBlockState(e);
            if (!f.is(ModBlocks.ICE_OUTPOST.get())) continue;
            int g = (int) e.distSqr(b);
            if (g < d) {
                d = g;
                c = e.immutable();
            }
        }
        outpost = c;
        outpostDist = c == null ? -1 : (int) Math.sqrt(d);
    }
}