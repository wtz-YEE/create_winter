package com.wtz.createwinter.client;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = CreateWinter.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void a(FMLClientSetupEvent e) {
        PonderIndex.addPlugin(new ModPonderPlugin());
        e.enqueueWork(() -> {
            BlockEntityRenderers.register(ModBlocks.FROST_BURNER_ENTITY.get(), FrostBurnerRenderer::new);
            BlockEntityRenderers.register(ModBlocks.COLD_AIR_MAKER_ENTITY.get(), ColdAirMakerRenderer::new);
            BlockEntityRenderers.register(ModBlocks.FREEZER_ENTITY.get(), FreezerRenderer::new);
            BlockEntityRenderers.register(ModBlocks.COLD_AIR_TURBINE_ENTITY.get(), ColdAirTurbineRenderer::new);
            net.minecraft.client.renderer.entity.EntityRenderers.register(com.wtz.createwinter.registry.ModEntities.ICE_SKIFF.get(), WinterVehicleRenderer::new);
            net.minecraft.client.renderer.entity.EntityRenderers.register(com.wtz.createwinter.registry.ModEntities.SNOW_CRAWLER.get(), WinterVehicleRenderer::new);
            net.minecraft.client.renderer.entity.EntityRenderers.register(com.wtz.createwinter.registry.ModEntities.GLACIER_DRILL.get(), WinterVehicleRenderer::new);
            net.minecraft.client.renderer.entity.EntityRenderers.register(com.wtz.createwinter.registry.ModEntities.AURORA_GLIDER.get(), WinterVehicleRenderer::new);
            net.minecraft.client.gui.screens.MenuScreens.register(com.wtz.createwinter.registry.ModMenus.EXO.get(), ExoskeletonScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(com.wtz.createwinter.registry.ModMenus.MACHINE.get(), MachineScreen::new);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.COLD_AIR_BLOCK.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModFluids.COLD_AIR.get(), RenderType.translucent());
        });
    }
}