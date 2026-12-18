package com.wtz.createwinter.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.item.ExoArmActions;
import com.wtz.createwinter.item.ExoData;
import com.wtz.createwinter.item.ExoTier;
import com.wtz.createwinter.registry.ModEntities;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber(modid = CreateWinter.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ExoClientEvents {
    public static final KeyMapping KEY = new KeyMapping("key.create_winter.exoskeleton", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.create_winter");
    public static final KeyMapping KEY_SWITCH = new KeyMapping("key.create_winter.switch_arm", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Q, "key.categories.create_winter");
    public static final KeyMapping KEY_ARMS = new KeyMapping("key.create_winter.toggle_arms", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.create_winter");
    private static float hudPos;
    private static int hudKey = Integer.MIN_VALUE;
    private static long hudTime;

    @SubscribeEvent
    public static void onKeys(RegisterKeyMappingsEvent a) {
        a.register(KEY);
        a.register(KEY_SWITCH);
        a.register(KEY_ARMS);
    }

    @SubscribeEvent
    public static void onOverlay(RegisterGuiOverlaysEvent a) {
        a.registerAboveAll("exo_hud", ExoClientEvents::render);
        a.registerAboveAll("train_goggles_hud", (g, h, i, j, k) -> TrainCrewGogglesHud.render(h, i));
    }

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers a) {
        a.registerEntityRenderer(ModEntities.HOVERCRAFT.get(), HovercraftRenderer::new);
        a.registerEntityRenderer(ModEntities.ICE_SLED.get(), IceSledRenderer::new);
        a.registerEntityRenderer(ModEntities.FROST_GRENADE.get(), b -> new ThrownItemRenderer<>(b, 1.0f, true));
        a.registerEntityRenderer(ModEntities.MOLOTOV.get(), b -> new ThrownItemRenderer<>(b, 1.0f, true));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers a) {
        for (String b : a.getSkins()) {
            Object c = a.getSkin(b);
            if (c instanceof PlayerRenderer d) {
                d.addLayer(new ExoArmLayer(d));
                d.addLayer(new FrozenTintLayer(d));
            }
        }
        for (EntityType<?> b : ForgeRegistries.ENTITY_TYPES.getValues()) {
            if (b == EntityType.PLAYER || !LivingEntity.class.isAssignableFrom(b.getBaseClass())) continue;
            try {
                LivingEntityRenderer c = a.getRenderer((EntityType) b);
                if (c != null) c.addLayer(new FrozenTintLayer(c));
            } catch (Exception ignored) {
            }
        }
    }

    public static void render(ForgeGui a, GuiGraphics b, float c, int d, int e) {
        Minecraft f = Minecraft.getInstance();
        if (f.player == null || f.options.hideGui) return;
        ItemStack g = f.player.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isExo(g)) return;
        ExoTier h = ExoData.getExo(g).getTier();
        Component i = Component.translatable("hud.create_winter.exo.status", Component.translatable("hud.create_winter.exo.tier." + h.getName()), ExoData.getColdAir(g), ExoData.getCapacity(g), ExoData.getConsumption(g));
        status(b, f, i, ExoData.getColdAir(g), ExoData.getCapacity(g));
        if (!f.player.getMainHandItem().isEmpty()) return;
        if (!(f.hitResult instanceof BlockHitResult j) || j.getType() != HitResult.Type.BLOCK) return;
        BlockPos k = j.getBlockPos();
        BlockState l = f.level.getBlockState(k);
        if (l.isAir() || l.getDestroySpeed(f.level, k) < 0) return;
        boolean m = f.options.keyShift.isDown();
        List<Integer> n = ExoArmActions.hudCandidates(f.player, g, k, l, m);
        if (!n.isEmpty()) drawCarousel(b, f, g, n, d, e);
    }

    private static void status(GuiGraphics a, Minecraft b, Component c, int d, int e) {
        int f = b.font.width(c);
        int g = 4;
        int h = 4;
        int i = f + 27;
        IceUi.glass(a, g, h, i, 18, 0xC214416B, 0x66204C74, 0xCC7BC5EB);
        IceUi.crystal(a, g + 8, h + 7, 0xFF9FE3FF);
        a.drawString(b.font, c, g + 15, h + 5, 0xFFE7F8FF, true);
        float j = e <= 0 ? 0f : d / (float) e;
        int k = j < 0.25f ? 0xFFE8A0B0 : 0xFF8FDBFF;
        IceUi.bar(a, g + 15, h + 14, f + 4, 2, j, k, 0xFFFFFFFF);
    }

    private static void drawCarousel(GuiGraphics a, Minecraft b, ItemStack c, List<Integer> d, int e, int f) {
        int g = d.size();
        int h = ExoClientForgeEvents.getSelectedArm();
        int i = d.indexOf(h);
        if (i < 0) i = 0;
        int j = d.hashCode() * 31 + ExoData.getArmCount(c);
        long k = System.nanoTime();
        float l = hudTime == 0 ? 0.016f : Math.min(0.05f, (k - hudTime) / 1.0e9f);
        hudTime = k;
        if (j != hudKey) {
            hudKey = j;
            hudPos = i;
        }
        float m = i;
        while (m - hudPos > g * 0.5f) m -= g;
        while (hudPos - m > g * 0.5f) m += g;
        hudPos += (m - hudPos) * Math.min(1f, l * 12f);
        if (Math.abs(m - hudPos) < 0.001f) hudPos = m;
        int n = 30;
        int o = f / 2;
        int p = 24 + g * 3;
        IceUi.glass(a, n - 15, o - p - 10, 30, (p + 10) * 2, 0x88103055, 0x55103055, 0x994C9FD3);
        a.fill(n - 14, o - 14, n + 14, o - 13, 0x449FE3FF);
        a.fill(n - 14, o + 13, n + 14, o + 14, 0x449FE3FF);
        a.fill(n - 14, o - 13, n - 13, o + 13, 0x449FE3FF);
        a.fill(n + 13, o - 13, n + 14, o + 13, 0x449FE3FF);
        a.fill(n - 12, o - 12, n + 12, o + 12, 0xDDE4F7FF);
        a.fill(n - 13, o - 13, n + 13, o - 11, 0xFF4C9FD3);
        a.fill(n - 13, o + 11, n + 13, o + 13, 0xFF4C9FD3);
        a.fill(n - 13, o - 11, n - 11, o + 11, 0xFF4C9FD3);
        a.fill(n + 11, o - 11, n + 13, o + 11, 0xFF4C9FD3);
        a.fill(n - 11, o - 11, n + 11, o - 10, 0xFFF4FCFF);
        a.fill(n - 11, o + 10, n + 11, o + 11, 0xFF8FD5F7);
        a.fill(n - 11, o - 10, n - 10, o + 10, 0xFFF4FCFF);
        a.fill(n + 10, o - 10, n + 11, o + 10, 0xFF8FD5F7);
        crystal(a, n - 13, o - 13);
        crystal(a, n + 13, o - 13);
        crystal(a, n - 13, o + 13);
        crystal(a, n + 13, o + 13);
        star(a, n, o - 15, 0xFF8FD5F7);
        star(a, n, o + 14, 0xFF8FD5F7);
        List<float[]> q = new ArrayList<>();
        for (int r = 0; r < g; r++) {
            float s = (r - hudPos) * (float) (Math.PI * 2 / g);
            float t = (float) Math.cos(s);
            if (t < -0.35f) continue;
            float u = (float) Math.sin(s);
            q.add(new float[]{r, t, u});
        }
        q.sort(Comparator.comparingDouble(x -> x[1]));
        for (float[] r : q) {
            ItemStack s = ExoData.getArm(c, d.get((int) r[0]));
            if (s.isEmpty()) continue;
            float t = r[1];
            float u = r[2];
            float v = o + u * p;
            float w = 0.62f + 0.38f * ((t + 1f) * 0.5f);
            a.pose().pushPose();
            a.pose().translate(n, v, 0);
            a.pose().scale(w, w, 1f);
            a.renderItem(s, -8, -8);
            a.pose().popPose();
        }
    }

    private static void crystal(GuiGraphics a, int x, int y) {
        a.fill(x - 1, y - 2, x + 2, y + 3, 0xFF4C9FD3);
        a.fill(x - 2, y - 1, x + 3, y + 2, 0xFF4C9FD3);
        a.fill(x - 1, y - 1, x + 2, y + 2, 0xFFF4FCFF);
        a.fill(x, y - 1, x + 1, y + 2, 0xFF9FE3FF);
        a.fill(x - 1, y, x + 2, y + 1, 0xFF9FE3FF);
    }

    private static void star(GuiGraphics a, int x, int y, int c) {
        a.fill(x - 1, y - 1, x + 2, y + 2, c);
        a.fill(x, y - 2, x + 1, y + 3, c);
        a.fill(x - 2, y, x + 3, y + 1, c);
        a.fill(x, y, x + 1, y + 1, 0xFFF4FCFF);
    }

    }