package com.wtz.createwinter.train;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = "create_winter", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class TrainJetManager {
    private static final Map<UUID, Integer> ACTIVE = new HashMap<>();

    public static void report(UUID a, int b) {
        Integer c = ACTIVE.get(a);
        if (c == null || b > c) ACTIVE.put(a, b);
    }

    public static double jetTopSpeed(int a) {
        return a == 1 ? 1.6 : (a == 2 ? 2.0 : 2.5);
    }

    public static double jetAccel(int a) {
        return a == 1 ? 1.6 : (a == 2 ? 2.4 : 3.4);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent a) {
        if (a.phase != TickEvent.Phase.END) return;
        if (ACTIVE.isEmpty()) return;
        for (Map.Entry<UUID, Integer> b : ACTIVE.entrySet()) {
            Train c = Create.RAILWAYS.trains.get(b.getKey());
            if (c == null) continue;
            apply(c, b.getValue());
        }
        ACTIVE.clear();
    }

    private static void apply(Train a, int b) {
        if (a.invalid || a.derailed || a.graph == null) return;
        double c = Math.abs(a.throttle);
        if (c < 0.02) return;
        double d = a.maxSpeed();
        if (d <= 0.02) return;
        double e = jetTopSpeed(b);
        if (e <= d) return;
        double f = a.targetSpeed;
        double g = d * c * 0.98;
        if (Math.abs(f) < g) return;
        double h = Math.signum(f) * e * c;
        if (Math.abs(h) <= Math.abs(f)) return;
        a.targetSpeed = h;
        a.approachTargetSpeed((float) jetAccel(b));
    }
}