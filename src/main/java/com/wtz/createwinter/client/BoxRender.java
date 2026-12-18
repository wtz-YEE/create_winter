package com.wtz.createwinter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4f;

public class BoxRender {
    public static void box(PoseStack a, VertexConsumer b, float c, float d, float e, float f, float g, float h, int i, int j, int k, int l) {
        Matrix4f m = a.last().pose();
        float n = i / 255f;
        float o = j / 255f;
        float p = k / 255f;
        quad(b, m, c, d, e, c, g, e, f, g, e, f, d, e, 0, 0, -1, n, o, p, l);
        quad(b, m, f, d, h, f, g, h, c, g, h, c, d, h, 0, 0, 1, n, o, p, l);
        quad(b, m, c, g, e, c, g, h, f, g, h, f, g, e, 0, 1, 0, n, o, p, l);
        quad(b, m, c, d, h, c, d, e, f, d, e, f, d, h, 0, -1, 0, n, o, p, l);
        quad(b, m, c, d, h, c, g, h, c, g, e, c, d, e, -1, 0, 0, n, o, p, l);
        quad(b, m, f, d, e, f, g, e, f, g, h, f, d, h, 1, 0, 0, n, o, p, l);
    }

    private static void quad(VertexConsumer a, Matrix4f b, float c, float d, float e, float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q, float r, float s, float t, int u) {
        vertex(a, b, c, d, e, 0f, 1f, o, p, q, r, s, t, u);
        vertex(a, b, f, g, h, 0f, 0f, o, p, q, r, s, t, u);
        vertex(a, b, i, j, k, 1f, 0f, o, p, q, r, s, t, u);
        vertex(a, b, l, m, n, 1f, 1f, o, p, q, r, s, t, u);
    }

    private static void vertex(VertexConsumer a, Matrix4f b, float c, float d, float e, float f, float g, float h, float i, float j, float k, float l, float m, int n) {
        a.vertex(b, c, d, e).color(k, l, m, 1f).uv(f, g).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(n).normal(h, i, j).endVertex();
    }
}