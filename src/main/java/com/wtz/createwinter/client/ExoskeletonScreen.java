package com.wtz.createwinter.client;

import com.wtz.createwinter.menu.ExoLayout;
import com.wtz.createwinter.menu.ExoskeletonMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

public class ExoskeletonScreen extends AbstractContainerScreen<ExoskeletonMenu> {
    private static final int EDGE = 0xFF4C9FD3;
    private static final int EDGE_DEEP = 0xFF2E77AC;
    private static final int EDGE_SOFT = 0xFF7BC5EB;
    private static final int TOP = 0xFFE6F7FF;
    private static final int BOTTOM = 0xFFB6E4FB;
    private static final int SLOT = 0xFFE9F8FF;
    private static final int SLOT_EDGE = 0xFF62B6E2;
    private static final int SLOT_SHADE = 0xFFC4E9FB;
    private static final int TEXT = 0xFF17577F;
    private static final int TEXT_ACCENT = 0xFF0E5E91;

    public ExoskeletonScreen(ExoskeletonMenu a, Inventory b, Component c) {
        super(a, b, c);
        imageWidth = ExoLayout.WIDTH;
        imageHeight = ExoLayout.height(a.armCount, a.moduleCount, a.storageCount);
        inventoryLabelY = ExoLayout.invY(a.armCount, a.moduleCount, a.storageCount) - 11;
    }

    @Override
    public void render(GuiGraphics a, int b, int c, float d) {
        super.render(a, b, c, d);
        for (int i = 0; i < menu.armCount; i++) {
            Slot e = menu.slots.get(i);
            int f = leftPos + e.x + 18;
            int g = topPos + e.y;
            if (b >= f && b < f + 6 && c >= g && c < g + 16) {
                FluidStack h = getArmFluid(i);
                Component j = Component.translatable("gui.create_winter.exoskeleton.arm_fluid",
                        h.isEmpty() ? Component.translatable("gui.create_winter.exoskeleton.empty") : h.getDisplayName(),
                        h.getAmount(), menu.getArmFluidCapacity());
                a.renderTooltip(font, j, b, c);
                break;
            }
        }
    }

    private FluidStack getArmFluid(int a) {
        int b = menu.getArmFluidAmount(a);
        int c = menu.getArmFluidId(a);
        if (b <= 0 || c < 0) return FluidStack.EMPTY;
        net.minecraft.world.level.material.Fluid d = net.minecraft.core.registries.BuiltInRegistries.FLUID.byId(c);
        if (d == null) return FluidStack.EMPTY;
        return new FluidStack(d, b);
    }

    @Override
    protected void renderBg(GuiGraphics a, float b, int c, int d) {
        int e = leftPos;
        int f = topPos;
        int g = imageWidth;
        int h = imageHeight;
        IceUi.round(a, e - 1, f + 4, g + 2, h + 1, 0x5520608F);
        IceUi.round(a, e - 2, f - 2, g + 4, h + 4, EDGE_DEEP);
        IceUi.round(a, e - 1, f - 1, g + 2, h + 2, 0xFFFFFFFF);
        a.fillGradient(e, f, e + g, f + h, TOP, BOTTOM);
        a.fillGradient(e + 1, f + 1, e + g - 1, f + 18, 0xFFC6E8FF, 0xFFE4F6FF);
        a.fill(e + 1, f + 18, e + g - 1, f + 19, 0xFF98D3EF);
        a.fill(e + 1, f + 19, e + g - 1, f + 20, 0x99FFFFFF);
        deco(a, e, f, g, h);
        section(a, e, f, 20, ExoLayout.armY() + ExoLayout.armRows(menu.armCount) * 26 - 26);
        section(a, e, f, ExoLayout.moduleLabelY(menu.armCount) - 3, ExoLayout.moduleRows(menu.moduleCount) * 24 + 9);
        if (menu.storageCount > 0) {
            section(a, e, f, ExoLayout.storageLabelY(menu.armCount, menu.moduleCount) - 3, ExoLayout.storageRows(menu.storageCount) * 18 + 13);
        }
        for (Slot i : menu.slots) {
            int j = e + i.x;
            int k = f + i.y;
            IceUi.round(a, j - 1, k - 1, 18, 18, SLOT_EDGE);
            IceUi.round(a, j, k, 16, 16, 0xFFF4FCFF);
            a.fill(j, k, j + 16, k + 1, SLOT_SHADE);
            a.fill(j, k, j + 1, k + 16, SLOT_SHADE);
            a.fill(j + 1, k + 1, j + 15, k + 15, SLOT);
            a.fill(j, k + 15, j + 16, k + 16, 0xFFFFFFFF);
            a.fill(j + 15, k, j + 16, k + 16, 0xFFFFFFFF);
        }
        for (int i = 0; i < menu.armCount; i++) {
            Slot j = menu.slots.get(i);
            int k = e + j.x + 18;
            int l = f + j.y;
            IceUi.round(a, k, l - 1, 7, 18, SLOT_EDGE);
            IceUi.round(a, k + 1, l, 5, 16, 0xFFD6F0FF);
            FluidStack m = getArmFluid(i);
            if (!m.isEmpty()) {
                int n = Math.max(1, menu.getArmFluidCapacity());
                int o = Math.max(1, Math.round(14f * m.getAmount() / n));
                int p = IClientFluidTypeExtensions.of(m.getFluid()).getTintColor(m) | 0xFF000000;
                IceUi.round(a, k + 1, l + 15 - o, 5, o, p);
                if (o > 1) a.fill(k + 2, l + 15 - o + 1, k + 3, l + 15 - o + 2, 0x66FFFFFF);
            }
        }
        int i = ExoLayout.invY(menu.armCount, menu.moduleCount, menu.storageCount);
        a.fill(e + 8, f + i - 15, e + g - 8, f + i - 14, 0xFFA6D9F1);
        a.fill(e + 8, f + i - 14, e + g - 8, f + i - 13, 0x99FFFFFF);
        float j = menu.getCapacity() <= 0 ? 0f : menu.getColdAir() / (float) menu.getCapacity();
        IceUi.bar(a, e + g - 74, f + 13, 60, 4, j, j < 0.25f ? 0xFFE8A0B0 : 0xFF8FDBFF, 0xFFFFFFFF);
    }

    private static void deco(GuiGraphics a, int e, int f, int g, int h) {
        int i = EDGE;
        int j = 0xFF9BD8F4;
        int k = e - 7;
        int l = f - 7;
        int m = e + g + 7;
        int n = f + h + 7;
        a.fill(k, l, k + 8, l + 1, i);
        a.fill(k, l, k + 1, l + 8, i);
        a.fill(k + 2, l + 1, k + 6, l + 2, j);
        a.fill(k + 1, l + 2, k + 2, l + 6, j);
        a.fill(m - 8, l, m, l + 1, i);
        a.fill(m - 1, l, m, l + 8, i);
        a.fill(m - 6, l + 1, m - 2, l + 2, j);
        a.fill(m - 2, l + 2, m - 1, l + 6, j);
        a.fill(k, n - 1, k + 8, n, i);
        a.fill(k, n - 8, k + 1, n, i);
        a.fill(k + 2, n - 2, k + 6, n - 1, j);
        a.fill(k + 1, n - 6, k + 2, n - 2, j);
        a.fill(m - 8, n - 1, m, n, i);
        a.fill(m - 1, n - 8, m, n, i);
        a.fill(m - 6, n - 2, m - 2, n - 1, j);
        a.fill(m - 2, n - 6, m - 1, n - 2, j);
        IceUi.crystal(a, e + g / 2, f - 4, 0xFF7BC5EB);
    }

    private void section(GuiGraphics a, int e, int f, int g, int h) {
        if (h <= 0) return;
        IceUi.round(a, e + 6, f + g, imageWidth - 12, h, 0xCC9BD8F4);
        if (h > 4) IceUi.round(a, e + 7, f + g + 1, imageWidth - 14, h - 2, 0x99EEF9FF);
    }

    @Override
    protected void renderLabels(GuiGraphics a, int b, int c) {
        IceUi.crystal(a, 8, 10, 0xFF3E90C6);
        a.drawString(font, title, 16, 6, TEXT, false);
        String e = menu.getColdAir() + "/" + menu.getCapacity() + " mB  -" + menu.getConsumption() + "/s";
        float f = 0.75f;
        int g = IceUi.width(Component.literal(e), f);
        IceUi.text(a, Component.literal(e), imageWidth - 14 - g, 3, f, TEXT_ACCENT, false);
        int h = ExoLayout.armY() - 10;
        IceUi.crystal(a, 10, h + 4, 0xFF3E90C6);
        a.drawString(font, Component.translatable("gui.create_winter.exoskeleton.arms", menu.armCount), 16, h, TEXT, false);
        int i = ExoLayout.moduleLabelY(menu.armCount);
        IceUi.crystal(a, 10, i + 4, 0xFF3E90C6);
        a.drawString(font, Component.translatable("gui.create_winter.exoskeleton.modules", menu.moduleCount), 16, i, TEXT, false);
        if (menu.storageCount > 0) {
            int j = ExoLayout.storageLabelY(menu.armCount, menu.moduleCount);
            IceUi.crystal(a, 10, j + 4, 0xFF3E90C6);
            a.drawString(font, Component.translatable("gui.create_winter.exoskeleton.storage", menu.storageCount), 16, j, TEXT, false);
        }
    }
}