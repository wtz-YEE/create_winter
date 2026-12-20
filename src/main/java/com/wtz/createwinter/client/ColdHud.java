package com.wtz.createwinter.client;

import com.wtz.createwinter.event.ColdClientData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.ForgeGui;

public class ColdHud {
    public static void render(ForgeGui a, GuiGraphics b, float c, int d, int e) {
        Minecraft f = Minecraft.getInstance();
        if (f.player == null || f.options.hideGui) return;
        float g = ColdClientData.cold;
        if (g <= 0.01f && !ColdClientData.coldBiome) return;
        int h = 104;
        int i = 25;
        int j = d / 2 - h / 2;
        int k = e - 78;
        IceUi.glass(b, j, k, h, i, 0xC214416B, 0x66204C74, 0xCC7BC5EB);
        IceUi.crystal(b, j + 10, k + 8, 0xFF9FE3FF);
        int l = g < 50f ? 0xFFBFEFFF : g < 75f ? 0xFF5FB8FF : g >= 100f ? 0xFFFF5A6A : 0xFF2E77AC;
        Component m = Component.literal(Math.round(g) + "%");
        b.drawString(f.font, m, j + 19, k + 4, 0xFFE7F8FF, true);
        if (ColdClientData.insulated) {
            Component n = Component.translatable("hud.create_winter.cold.insulated");
            b.drawString(f.font, n, j + h - 8 - f.font.width(n), k + 4, 0xFF9FE3FF, true);
        }
        IceUi.bar(b, j + 8, k + 15, h - 16, 5, g / 100f, l, 0xCCFFFFFF);
        int o = j + 8;
        int p = k + 15;
        int q = Math.round((h - 16) * 0.5f);
        b.fill(o + q, p - 1, o + q + 1, p + 6, 0xAAE7F8FF);
    }
}