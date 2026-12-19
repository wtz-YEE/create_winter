package com.wtz.createwinter.event;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.registry.ModEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CreateWinter.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class Chapter2Events {
    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent a) {
        if (a.phase != TickEvent.Phase.END || a.player.level().isClientSide) return;
        Player b = a.player;
        if (b.isSleeping() && b.tickCount % 40 == 0) {
            b.removeEffect(ModEffects.HANGOVER.get());
            b.getPersistentData().putInt("CWDrunk", 0);
        }
        if (b.isOnFire() && b.hasEffect(ModEffects.SOBER.get()) && b.tickCount % 20 == 0) b.clearFire();
    }
}