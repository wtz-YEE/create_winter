package com.wtz.createwinter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.wtz.createwinter.block.ColdAirMakerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class ColdAirMakerRenderer extends KineticBlockEntityRenderer<ColdAirMakerBlockEntity> {
    public ColdAirMakerRenderer(BlockEntityRendererProvider.Context a) {
        super(a);
    }

    @Override
    protected void renderSafe(ColdAirMakerBlockEntity a, float b, PoseStack c, MultiBufferSource d, int e, int f) {
    }
}