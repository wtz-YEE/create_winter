package com.wtz.createwinter.client;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CreateWinter.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class DrunkCamera {
    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles a) {
        Minecraft b = Minecraft.getInstance();
        if (b.player == null) return;
        int c = 0;
        var d = b.player.getEffect(ModEffects.DRUNK.get());
        if (d != null) c = d.getAmplifier() + 1;
        if (c <= 0) return;
        float e = (float) a.getPartialTick() + b.player.tickCount;
        float f = Mth.sin(e * 0.35f) * 1.15f * c;
        float g = Mth.cos(e * 0.27f) * 0.85f * c;
        a.setRoll(a.getRoll() + f);
        a.setPitch(a.getPitch() + g * 0.5f);
        a.setYaw(a.getYaw() + Mth.sin(e * 0.19f) * 0.6f * c);
    }
}