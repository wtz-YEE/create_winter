package com.wtz.createwinter.client;

import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.wtz.createwinter.CreateWinter;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CreateWinter.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class TrainStumbleHandler {
    private static double a;
    private static float b;

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent c) {
        if (c.phase != TickEvent.Phase.END) return;
        Player d = c.player;
        if (d != Minecraft.getInstance().player) return;
        if (d.getVehicle() instanceof CarriageContraptionEntity e && e.getCarriage() != null && e.getCarriage().train != null) {
            double f = Math.abs(e.getCarriage().train.speed);
            double g = f - a;
            if (g > 0.0006 && f > 0.15) {
                b = Math.min(40f, b + 5f + (float) (g * 3000));
            } else if (b > 0f) {
                b = Math.max(0f, b - 0.7f);
            }
            a = f;
        } else {
            a = 0;
            if (b > 0f) b = Math.max(0f, b - 2f);
        }
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles c) {
        if (b <= 0.01f) return;
        Minecraft d = Minecraft.getInstance();
        if (d.player == null) return;
        float e = (float) c.getPartialTick() + d.player.tickCount;
        float f = b / 40f;
        float g = Mth.sin(e * 0.9f) * 11f * f;
        float h = Mth.cos(e * 0.67f) * 4.5f * f + f * 5f;
        c.setRoll(c.getRoll() + g);
        c.setPitch(c.getPitch() - h);
        c.setYaw(c.getYaw() + Mth.sin(e * 0.45f) * 2.2f * f);
    }
}