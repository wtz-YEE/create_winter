package com.wtz.createwinter.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class IceUi {
    public static final int EDGE = 0xFF4C9FD3;
    public static final int EDGE_DEEP = 0xFF2E77AC;
    public static final int EDGE_LIGHT = 0xFFBDE6FA;

    public static void round(GuiGraphics a, int b, int c, int d, int e, int f) {
        if (d <= 0 || e <= 0) return;
        if (d < 5 || e < 5) {
            a.fill(b, c, b + d, c + e, f);
            return;
        }
        a.fill(b + 2, c, b + d - 2, c + 1, f);
        a.fill(b + 1, c + 1, b + d - 1, c + 2, f);
        a.fill(b, c + 2, b + d, c + e - 2, f);
        a.fill(b + 1, c + e - 2, b + d - 1, c + e - 1, f);
        a.fill(b + 2, c + e - 1, b + d - 2, c + e, f);
    }

    public static void glass(GuiGraphics a, int b, int c, int d, int e, int f, int g, int h) {
        round(a, b - 1, c - 1, d + 2, e + 2, h);
        round(a, b, c, d, e, f);
        if (d > 8 && e > 8) {
            a.fillGradient(b + 2, c + 3, b + d - 2, c + e - 2, 0x18FFFFFF, g);
            a.fill(b + 3, c + 1, b + d - 3, c + 2, 0x66FFFFFF);
            a.fill(b + 3, c + e - 2, b + d - 3, c + e - 1, 0x44103055);
            a.fill(b + 1, c + 3, b + 2, c + e - 3, 0x33FFFFFF);
            a.fill(b + d - 2, c + 3, b + d - 1, c + e - 3, 0x33103055);
        }
    }

    public static void bar(GuiGraphics a, int b, int c, int d, int e, float f, int g, int h) {
        if (d <= 0 || e <= 0) return;
        float i = Math.max(0f, Math.min(1f, f));
        if (e < 4) {
            a.fill(b - 1, c - 1, b + d + 1, c + e + 1, 0xCC2E77AC);
            a.fill(b, c, b + d, c + e, 0xCC1E5A86);
            int j = Math.round(d * i);
            if (j > 0) a.fill(b, c, b + j, c + e, g);
            if (j > 1) a.fill(b, c, b + j, c + 1, h);
            return;
        }
        round(a, b - 1, c - 1, d + 2, e + 2, 0xCC2E77AC);
        round(a, b, c, d, e, 0xCC1E5A86);
        int j = Math.round(d * i);
        if (j > 0) {
            round(a, b, c, j, e, g);
            if (j > 2) a.fill(b + 2, c + 1, b + j - 2, c + 2, h);
        }
    }

    public static void crystal(GuiGraphics a, int b, int c, int d) {
        a.fill(b, c - 2, b + 1, c + 3, d);
        a.fill(b - 1, c - 1, b + 2, c + 2, d);
        a.fill(b, c - 1, b + 1, c + 2, 0xFFF4FCFF);
        a.fill(b - 1, c, b + 2, c + 1, 0xFFF4FCFF);
        a.fill(b, c, b + 1, c + 1, d);
    }

    public static void spark(GuiGraphics a, int b, int c, int d) {
        a.fill(b - 1, c, b + 2, c + 1, d);
        a.fill(b, c - 1, b + 1, c + 2, d);
    }

    public static void text(GuiGraphics a, Component b, int c, int d, float e, int f, boolean g) {
        a.pose().pushPose();
        a.pose().translate(c, d, 0);
        a.pose().scale(e, e, 1f);
        a.drawString(Minecraft.getInstance().font, b, 0, 0, f, g);
        a.pose().popPose();
    }

    public static int width(Component a, float b) {
        return Math.round(Minecraft.getInstance().font.width(a) * b);
    }
}