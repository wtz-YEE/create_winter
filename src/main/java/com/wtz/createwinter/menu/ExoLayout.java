package com.wtz.createwinter.menu;

public class ExoLayout {
    public static final int WIDTH = 176;

    public static int armY() {
        return 30;
    }

    public static int armRows(int a) {
        return (a + 3) / 4;
    }

    public static int moduleLabelY(int a) {
        return armY() + armRows(a) * 26 + 4;
    }

    public static int moduleY(int a) {
        return moduleLabelY(a) + 10;
    }

    public static int moduleRows(int a) {
        return (a + 5) / 6;
    }

    public static int storageLabelY(int a, int b) {
        return moduleY(a) + moduleRows(b) * 24 + 4;
    }

    public static int storageY(int a, int b) {
        return storageLabelY(a, b) + 10;
    }

    public static int storageRows(int a) {
        return a > 0 ? (a + 8) / 9 : 0;
    }

    public static int invY(int a, int b, int c) {
        return storageY(a, b) + storageRows(c) * 18 + 8;
    }

    public static int height(int a, int b, int c) {
        return invY(a, b, c) + 3 * 18 + 4 + 18 + 6;
    }

    public static int armX(int a) {
        return 10 + (a % 4) * 26;
    }

    public static int armYPos(int a) {
        return armY() + (a / 4) * 26;
    }

    public static int moduleX(int a) {
        return 10 + (a % 6) * 24;
    }

    public static int moduleYPos(int a, int b) {
        return moduleY(a) + (b / 6) * 24;
    }

    public static int storageX(int a) {
        return 8 + (a % 9) * 18;
    }

    public static int storageYPos(int a, int b, int c) {
        return storageY(a, b) + (c / 9) * 18;
    }
}