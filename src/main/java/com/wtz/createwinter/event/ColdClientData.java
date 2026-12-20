package com.wtz.createwinter.event;

public class ColdClientData {
    public static float cold;
    public static boolean insulated;
    public static boolean coldBiome;

    public static void set(float a, boolean b, boolean c) {
        cold = a;
        insulated = b;
        coldBiome = c;
    }

    public static void reset() {
        cold = 0f;
        insulated = false;
        coldBiome = false;
    }
}