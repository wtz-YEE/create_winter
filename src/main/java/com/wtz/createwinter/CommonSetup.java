package com.wtz.createwinter;

import com.wtz.createwinter.registry.ModBlocks;
import com.simibubi.create.api.stress.BlockStressValues;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = CreateWinter.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CommonSetup {
    @SubscribeEvent
    public static void a(FMLCommonSetupEvent e) {
        e.enqueueWork(() -> {
            BlockStressValues.IMPACTS.register(ModBlocks.COLD_AIR_MAKER.get(), () -> WinterConfig.MAKER_STRESS_IMPACT.get());
            BlockStressValues.IMPACTS.register(ModBlocks.FREEZER.get(), () -> 4.0);
            com.simibubi.create.api.behaviour.movement.MovementBehaviour.REGISTRY.register(ModBlocks.JET_LOCOMOTIVE.get(), new com.wtz.createwinter.train.JetLocomotiveBehaviour());
            com.simibubi.create.api.behaviour.movement.MovementBehaviour.REGISTRY.register(ModBlocks.COLD_CHAIN_CAR.get(), new com.wtz.createwinter.train.ColdChainCarBehaviour());
        });
    }
}