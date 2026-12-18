package com.wtz.createwinter.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.block.ColdAirChargerBlock;
import com.wtz.createwinter.block.ColdAirMakerBlock;
import com.wtz.createwinter.block.ColdAirTurbineBlock;
import com.wtz.createwinter.block.FreezerBlock;
import com.wtz.createwinter.block.FrostBurnerBlock;
import com.wtz.createwinter.block.FrostCrystalGrowerBlock;
import com.wtz.createwinter.block.FrostLampBlock;
import com.wtz.createwinter.block.IcePlacerBlock;
import com.wtz.createwinter.block.SnowMakerBlock;
import com.wtz.createwinter.item.GoggleUpgradeItem;
import com.wtz.createwinter.item.WinterGogglesData;
import com.wtz.createwinter.item.WinterGogglesItem;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = CreateWinter.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ThermalVisionHandler {
    private static final int RADIUS = 18;
    private static final List<BlockPos> HOT = new ArrayList<>();
    private static final List<BlockPos> COLD = new ArrayList<>();
    private static int timer;

    private static boolean active(Minecraft a) {
        LocalPlayer b = a.player;
        if (b == null) return false;
        ItemStack c = b.getItemBySlot(EquipmentSlot.HEAD);
        return c.getItem() instanceof WinterGogglesItem && WinterGogglesData.has(c, GoggleUpgradeItem.UpgradeType.THERMAL);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent a) {
        if (a.phase != TickEvent.Phase.END) return;
        Minecraft b = Minecraft.getInstance();
        if (!active(b)) {
            HOT.clear();
            COLD.clear();
            timer = 0;
            return;
        }
        if (++timer < 10) return;
        timer = 0;
        HOT.clear();
        COLD.clear();
        BlockPos c = b.player.blockPosition();
        for (BlockPos d : BlockPos.betweenClosed(c.offset(-RADIUS, -RADIUS, -RADIUS), c.offset(RADIUS, RADIUS, RADIUS))) {
            BlockState e = b.level.getBlockState(d);
            if (e.isAir()) continue;
            if (isHeat(e)) {
                HOT.add(d.immutable());
                continue;
            }
            if (isCold(e)) COLD.add(d.immutable());
        }
    }

    private static boolean isHeat(BlockState a) {
        if (a.getBlock() instanceof FrostBurnerBlock) return false;
        if (a.getBlock() instanceof BlazeBurnerBlock) {
            BlazeBurnerBlock.HeatLevel b = a.getValue(BlazeBurnerBlock.HEAT_LEVEL);
            return b != BlazeBurnerBlock.HeatLevel.NONE;
        }
        if (a.getFluidState().is(FluidTags.LAVA)) return true;
        if (a.is(Blocks.MAGMA_BLOCK) || a.is(Blocks.FIRE) || a.is(Blocks.SOUL_FIRE)) return true;
        return a.getBlock() instanceof CampfireBlock && a.getValue(CampfireBlock.LIT);
    }

    private static boolean isCold(BlockState a) {
        if (a.getBlock() instanceof FrostBurnerBlock) {
            return a.getValue(BlazeBurnerBlock.HEAT_LEVEL) != BlazeBurnerBlock.HeatLevel.NONE;
        }
        if (a.is(ModBlocks.COLD_AIR_BLOCK.get())) return true;
        return a.getBlock() instanceof ColdAirMakerBlock
                || a.getBlock() instanceof ColdAirChargerBlock
                || a.getBlock() instanceof ColdAirTurbineBlock
                || a.getBlock() instanceof FreezerBlock
                || a.getBlock() instanceof SnowMakerBlock
                || a.getBlock() instanceof IcePlacerBlock
                || a.getBlock() instanceof FrostCrystalGrowerBlock
                || a.getBlock() instanceof FrostLampBlock;
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent a) {
        if (a.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft b = Minecraft.getInstance();
        if (!active(b) || (HOT.isEmpty() && COLD.isEmpty())) return;
        PoseStack c = a.getPoseStack();
        MultiBufferSource.BufferSource d = b.renderBuffers().bufferSource();
        VertexConsumer e = d.getBuffer(RenderType.lines());
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        for (BlockPos f : HOT) {
            LevelRenderer.renderLineBox(c, e, new AABB(f).inflate(0.02), 1f, 0.18f, 0.12f, 0.95f);
        }
        for (BlockPos f : COLD) {
            LevelRenderer.renderLineBox(c, e, new AABB(f).inflate(0.02), 0.25f, 0.72f, 1f, 0.95f);
        }
        d.endBatch(RenderType.lines());
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }
}