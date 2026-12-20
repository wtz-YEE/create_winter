package com.wtz.createwinter.client;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.WinterConfig;
import com.wtz.createwinter.event.ColdClientData;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CreateWinter.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ColdClientEvents {
    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent a) {
        if (a.phase != TickEvent.Phase.END) return;
        Player b = a.player;
        if (b != Minecraft.getInstance().player) return;
        if (ColdClientData.cold >= WinterConfig.COLD_FREEZE_THRESHOLD.get()) {
            Vec3 c = b.getDeltaMovement();
            b.setDeltaMovement(0, Math.min(0, c.y), 0);
            b.setSprinting(false);
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut a) {
        ColdClientData.reset();
    }
}