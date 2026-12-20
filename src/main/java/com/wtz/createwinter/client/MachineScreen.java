package com.wtz.createwinter.client;

import com.wtz.createwinter.block.AuroraBeaconBlock;
import com.wtz.createwinter.block.DiningCounterBlockEntity;
import com.wtz.createwinter.menu.MachineKind;
import com.wtz.createwinter.menu.MachineLayout;
import com.wtz.createwinter.menu.MachineMenu;
import com.wtz.createwinter.recipe.CocktailMixer;
import com.wtz.createwinter.item.MixedCocktailItem;
import com.wtz.createwinter.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private int cEdge = 0xFF4C9FD3;
    private int cEdgeDeep = 0xFF2E77AC;
    private int cTop = 0xFFE6F7FF;
    private int cBottom = 0xFFB6E4FB;
    private int cSlot = 0xFFE9F8FF;
    private int cSlotEdge = 0xFF62B6E2;
    private int cSlotShade = 0xFFC4E9FB;
    private int cText = 0xFF17577F;
    private int cTextDark = 0xFF0E5E91;
    private int cCold = 0xFF8FDBFF;
    private int cWater = 0xFF4A9DE0;
    private int cBar = 0xFF5FB8E8;
    private int cHeaderA = 0xFFC6E8FF;
    private int cHeaderB = 0xFFE4F6FF;
    private int cLine = 0xFF98D3EF;
    private int cCrystal = 0xFF3E90C6;
    private boolean warm;

    private static boolean isWarm(MachineKind a) {
        return switch (a) {
            case FERMENTING_BARREL, FIRE_STILL, VODKA_BARREL, COCKTAIL_STATION, PICKLE_BARREL, GRAIN_MILL, INFUSION_JAR, DINING_COUNTER, FLOWER_BED, FLOWER_STAND -> true;
            default -> false;
        };
    }

    public MachineScreen(MachineMenu a, Inventory b, Component c) {
        super(a, b, c);
        warm = isWarm(a.kind);
        if (warm) {
            cEdge = 0xFFB56A2E;
            cEdgeDeep = 0xFF7A4318;
            cTop = 0xFFFFF1DC;
            cBottom = 0xFFEBCB9F;
            cSlot = 0xFFFFF6E8;
            cSlotEdge = 0xFFC98745;
            cSlotShade = 0xFFE3B980;
            cText = 0xFF5A2F12;
            cTextDark = 0xFF7A4318;
            cCold = 0xFF8FD9FF;
            cWater = 0xFF4A9DE0;
            cBar = 0xFFE08A32;
            cHeaderA = 0xFFFFE0B8;
            cHeaderB = 0xFFFFF3DF;
            cLine = 0xFFD79B5B;
            cCrystal = 0xFFD07A2E;
        }
        imageWidth = MachineLayout.WIDTH;
        imageHeight = MachineLayout.height(a.kind);
        inventoryLabelY = MachineLayout.invY(a.kind) - 11;
    }

    private int val(int a) {
        return menu.value(a);
    }

    @Override
    public boolean mouseClicked(double a, double b, int c) {
        if (c == 0) {
            if (menu.kind == MachineKind.COCKTAIL_STATION && a >= leftPos + 104 && a < leftPos + 170 && b >= topPos + 18 && b < topPos + 78) {
                int row = (int) ((b - (topPos + 18)) / 10);
                if (row >= 0 && row < 6) {
                    ItemStack st = menu.slots.get(1 + row).getItem();
                    if (!st.isEmpty() && CocktailMixer.isAddable(st)) {
                        ModNetwork.CHANNEL.sendToServer(new ModNetwork.MachineAction(menu.pos, 10 + row));
                        Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0f));
                        return true;
                    }
                }
            }
            for (MachineLayout.Btn d : MachineLayout.buttons(menu.kind)) {
                int e = leftPos + d.x();
                int f = topPos + d.y();
                if (a >= e && a < e + d.w() && b >= f && b < f + d.h()) {
                    ModNetwork.CHANNEL.sendToServer(new ModNetwork.MachineAction(menu.pos, d.action()));
                    Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0f));
                    return true;
                }
            }
        }
        return super.mouseClicked(a, b, c);
    }

    @Override
    protected void renderBg(GuiGraphics a, float b, int c, int d) {
        int e = leftPos;
        int f = topPos;
        int g = imageWidth;
        int h = imageHeight;
        IceUi.round(a, e - 1, f + 4, g + 2, h + 1, 0x5520608F);
        IceUi.round(a, e - 2, f - 2, g + 4, h + 4, cEdgeDeep);
        IceUi.round(a, e - 1, f - 1, g + 2, h + 2, 0xFFFFFFFF);
        a.fillGradient(e, f, e + g, f + h, cTop, cBottom);
        a.fillGradient(e + 1, f + 1, e + g - 1, f + 18, cHeaderA, cHeaderB);
        a.fill(e + 1, f + 18, e + g - 1, f + 19, cLine);
        a.fill(e + 1, f + 19, e + g - 1, f + 20, 0x99FFFFFF);
        deco(a, e, f, g, h);
        int iy = MachineLayout.invY(menu.kind);
        a.fill(e + 8, f + iy - 15, e + g - 8, f + iy - 14, cLine);
        a.fill(e + 8, f + iy - 13, e + g - 8, f + iy - 12, cLine);
        a.fill(e + 8, f + iy - 14, e + g - 8, f + iy - 13, 0x99FFFFFF);
        int mx = e + g - 32;
        int my = f + 2;
        IceUi.round(a, mx, my, 30, 26, cSlotEdge);
        IceUi.round(a, mx + 1, my + 1, 28, 24, warm ? 0xFFFFF6E8 : 0xFFEFFAFF);
        a.pose().pushPose();
        a.pose().translate(e + g - 30, f + 5, 200f);
        a.pose().scale(1.3f, 1.3f, 1f);
        a.renderItem(menu.kind.icon(), 0, 0);
        a.pose().popPose();
        for (Slot s : menu.slots) {
            int j = e + s.x;
            int k = f + s.y;
            IceUi.round(a, j - 1, k - 1, 18, 18, cSlotEdge);
            IceUi.round(a, j, k, 16, 16, 0xFFF4FCFF);
            a.fill(j, k, j + 16, k + 1, cSlotShade);
            a.fill(j, k, j + 1, k + 16, cSlotShade);
            a.fill(j + 1, k + 1, j + 15, k + 15, cSlot);
            a.fill(j, k + 15, j + 16, k + 16, 0xFFFFFFFF);
            a.fill(j + 15, k, j + 16, k + 16, 0xFFFFFFFF);
        }
        switch (menu.kind) {
            case FERMENTING_BARREL -> barH(a, 68, 38, 40, 7, val(0) / (float)Math.max(1, val(1)), cBar);
            case FROST_CRYSTAL_GROWER -> {
                int cap = Math.max(1, val(5));
                barH(a, 58, 22, 60, 5, val(0) / (float)cap, cCold);
                barH(a, 58, 31, 60, 5, val(1) / (float)cap, cWater);
                barH(a, 58, 40, 60, 5, val(3) / (float)Math.max(1, val(6)), cBar);
            }
            case FIRE_STILL -> barH(a, 24, 48, 74, 5, val(0) / (float)Math.max(1, val(1)), cBar);
            case PICKLE_BARREL -> barH(a, 76, 43, 34, 7, val(0) / (float)Math.max(1, val(1)), cBar);
            case VODKA_BARREL -> barH(a, 8, 52, 100, 5, val(0) / (float)Math.max(1, val(1)), cBar);
            case GRAIN_MILL -> barH(a, 54, 42, 68, 7, val(0) / (float)Math.max(1, val(1)), cBar);
            case INFUSION_JAR -> barH(a, 8, 54, 100, 5, val(0) / (float)Math.max(1, val(1)), cBar);
            case REFRIGERATED_CONTAINER -> barH(a, 8, 17, 60, 4, val(0) / (float)Math.max(1, val(1)), cCold);
            case FLOWER_BED -> barH(a, 50, 60, 76, 4, val(2) >= 2 ? 1f : val(1) / 200f, cBar);
            case FLOWER_STAND -> {
                barH(a, 8, 18, 80, 5, val(0) / (float)Math.max(1, val(6)), cCold);
                barH(a, 96, 18, 52, 5, val(5) > 0 ? 1f : val(3) / (float)Math.max(1, val(4)), 0xFF8FD5F7);
            }
            case COLD_AIR_TURBINE -> barV(a, 64, 24, 12, 42, val(0) / (float)Math.max(1, val(1)), cCold);
            case COLD_AIR_CHARGER, COLD_AIR_MAKER, STATION_COLD_AIR_PORT -> barV(a, 36, 24, 14, 44, val(0) / (float)Math.max(1, val(1)), cCold);
            case ICE_PLACER, SNOW_MAKER -> {
                barV(a, 34, 24, 12, 40, val(0) / (float)Math.max(1, val(2)), cCold);
                barV(a, 52, 24, 12, 40, val(1) / (float)Math.max(1, val(2)), cWater);
            }
            case FREEZER, COLD_CRISPER -> {
                barV(a, 38, 24, 14, 44, val(0) / (float)Math.max(1, val(1)), cCold);
                barH(a, 66, 46, 94, 5, val(2) / (float)Math.max(1, val(3)), cBar);
            }
            case DINING_COUNTER, AURORA_BEACON -> barV(a, 36, 24, 14, 44, val(0) / (float)Math.max(1, val(1)), cCold);
            default -> {
            }
        }
        if (menu.kind == MachineKind.COCKTAIL_STATION) {
            ItemStack base = menu.slots.get(0).getItem();
            int col = base.isEmpty() ? 0xFFE8F4FF : (base.hasTag() && base.getTag().contains("MixColor") ? base.getTag().getInt("MixColor") : CocktailMixer.baseColor(base));
            int added = base.hasTag() ? base.getTag().getInt("MixAdded") : 0;
            IceUi.round(a, e + 72, f + 24, 44, 44, cSlotEdge);
            IceUi.round(a, e + 73, f + 25, 42, 42, 0xFFF4FCFF);
            int lvl = Math.min(16, base.isEmpty() ? 0 : 3 + added * 2);
            if (lvl > 0) a.fill(e + 83, f + 49 - lvl, e + 97, f + 49, 0xFF000000 | (col & 0xFFFFFF));
            IceUi.round(a, e + 104, f + 18, 66, 60, cSlotEdge);
            IceUi.round(a, e + 105, f + 19, 64, 58, 0xFFFFF6E8);
            a.fill(e + 105, f + 19, e + 169, f + 20, 0x99FFFFFF);
        }
        for (MachineLayout.Btn btn : MachineLayout.buttons(menu.kind)) {
            int bx = e + btn.x();
            int by = f + btn.y();
            boolean hov = c >= bx && c < bx + btn.w() && d >= by && d < by + btn.h();
            IceUi.round(a, bx - 1, by - 1, btn.w() + 2, btn.h() + 2, hov ? cEdgeDeep : cEdge);
            IceUi.round(a, bx, by, btn.w(), btn.h(), hov ? 0xFFD9F2FF : 0xFFF4FCFF);
            a.fill(bx + 1, by + 1, bx + btn.w() - 1, by + 2, 0x99FFFFFF);
        }
    }

    private void barH(GuiGraphics a, int b, int c, int d, int e, float f, int g) {
        IceUi.bar(a, leftPos + b, topPos + c, d, e, f, g, 0xFFFFFFFF);
    }

    private void barV(GuiGraphics a, int b, int c, int d, int e, float f, int g) {
        int x = leftPos + b;
        int y = topPos + c;
        float i = Math.max(0f, Math.min(1f, f));
        IceUi.round(a, x - 1, y - 1, d + 2, e + 2, 0xCC2E77AC);
        IceUi.round(a, x, y, d, e, 0xCC1E5A86);
        int k = Math.round((e - 2) * i);
        if (k > 0) {
            IceUi.round(a, x + 1, y + e - 1 - k, d - 2, k, g);
            if (k > 1) a.fill(x + 2, y + e - 1 - k, x + d - 2, y + e - k, 0x88FFFFFF);
        }
    }

    private void info(GuiGraphics a, Component b, int c, int d, float e, int f) {
        IceUi.text(a, b, c, d, e, f, false);
    }

    @Override
    protected void renderLabels(GuiGraphics a, int b, int c) {
        IceUi.crystal(a, 8, 10, cCrystal);
        a.drawString(font, title, 16, 6, cText, false);
        switch (menu.kind) {
            case FERMENTING_BARREL -> {
                int t = Math.max(1, val(1));
                info(a, Component.translatable("gui.create_winter.machine.progress", Math.round(val(0) * 100f / t)), 68, 50, 0.68f, cText);
                ItemStack in = menu.slots.get(0).getItem();
                if (!in.isEmpty()) {
                    String fl = com.wtz.createwinter.block.FermentingBarrelBlockEntity.flavorFor(in);
                    info(a, Component.translatable("tooltip.create_winter.vodka.flavor." + fl), 68, 59, 0.62f, cTextDark);
                }
            }
            case FROST_CRYSTAL_GROWER -> {
                int cap = Math.max(1, val(5));
                int pm = Math.max(1, val(6));
                info(a, Component.translatable("gui.create_winter.machine.cold", val(0), cap), 58, 48, 0.55f, cText);
                info(a, Component.translatable("gui.create_winter.machine.water", val(1), cap), 58, 54, 0.55f, cText);
                info(a, Component.translatable("gui.create_winter.machine.snow_progress", val(2), Math.round(val(3) * 100f / pm)), 8, 60, 0.62f, cTextDark);
            }
            case FIRE_STILL -> {
                int t = Math.max(1, val(1));
                info(a, Component.translatable("gui.create_winter.machine.progress", Math.round(val(0) * 100f / t)), 24, 56, 0.62f, cText);
                info(a, Component.translatable("gui.create_winter.machine.heat", Component.translatable(val(2) > 0 ? (val(3) > 0 ? "gui.create_winter.machine.strong" : "gui.create_winter.machine.normal") : "gui.create_winter.machine.none")), 24, 67, 0.55f, cTextDark);
                info(a, Component.translatable(val(5) > 0 ? "gui.create_winter.machine.mode_rectify" : "gui.create_winter.machine.mode_normal"), 104, 68, 0.55f, cTextDark);
                if (val(6) <= 0) info(a, Component.translatable("gui.create_winter.machine.need_bottle"), 60, 20, 0.55f, 0xFFB84A2E);
            }
            case PICKLE_BARREL -> info(a, Component.translatable("gui.create_winter.machine.progress", Math.round(val(0) * 100f / Math.max(1, val(1)))), 76, 53, 0.65f, cText);
            case GRAIN_MILL -> info(a, Component.translatable("gui.create_winter.machine.progress", Math.round(val(0) * 100f / Math.max(1, val(1)))), 54, 52, 0.65f, cText);
            case INFUSION_JAR -> info(a, Component.translatable("gui.create_winter.machine.progress", Math.round(val(0) * 100f / Math.max(1, val(1)))), 8, 62, 0.62f, cText);
            case VODKA_BARREL -> {
                info(a, Component.translatable("gui.create_winter.machine.aging", Math.round(val(0) * 100f / Math.max(1, val(1)))), 8, 60, 0.62f, cText);
                info(a, Component.translatable("gui.create_winter.machine.bottles", val(2)), 72, 60, 0.62f, cText);
                info(a, Component.translatable("gui.create_winter.machine.grade", val(3)), 126, 60, 0.62f, cTextDark);
            }
            case REFRIGERATED_CONTAINER -> info(a, Component.translatable("gui.create_winter.machine.cold", val(0), val(1)), 72, 14, 0.55f, cText);
            case FLOWER_STAND -> {
                info(a, Component.translatable("gui.create_winter.machine.cold", val(0), val(6)), 8, 26, 0.58f, cText);
                if (val(5) > 0) info(a, Component.translatable("gui.create_winter.machine.preserved"), 8, 34, 0.62f, cTextDark);
                else info(a, Component.translatable("gui.create_winter.machine.rot", Math.round(val(1) * 100f / Math.max(1, val(2)))), 8, 34, 0.62f, cText);
                info(a, Component.translatable("gui.create_winter.machine.preserve", Math.round(val(3) * 100f / Math.max(1, val(4)))), 92, 26, 0.62f, cTextDark);
            }
            case COLD_AIR_TURBINE -> {
                info(a, Component.translatable("gui.create_winter.machine.cold", val(0), val(1)), 84, 24, 0.6f, cText);
                info(a, Component.translatable("gui.create_winter.machine.turbine_tier", val(2), val(3)), 84, 35, 0.6f, cText);
                info(a, Component.translatable("gui.create_winter.machine.turbine_out", String.format("%.1f", val(4) / 100f), val(5)), 84, 46, 0.58f, cTextDark);
            }
            case COLD_AIR_CHARGER, STATION_COLD_AIR_PORT -> info(a, Component.translatable("gui.create_winter.machine.cold", val(0), val(1)), 64, 28, 0.68f, cText);
            case COLD_AIR_MAKER -> info(a, Component.translatable("gui.create_winter.machine.cold", val(0), val(1)), 64, 28, 0.68f, cText);
            case DINING_COUNTER -> {
                info(a, Component.translatable("gui.create_winter.machine.cold", val(0), val(1)), 64, 28, 0.68f, cText);
                info(a, Component.translatable("gui.create_winter.machine.dining", val(0) / Math.max(1, val(2))), 64, 39, 0.65f, cTextDark);
            }
            case ICE_PLACER -> {
                info(a, Component.translatable("gui.create_winter.machine.cold", val(0), val(2)), 72, 24, 0.6f, cText);
                info(a, Component.translatable("gui.create_winter.machine.water", val(1), val(2)), 72, 33, 0.6f, cText);
                info(a, Component.translatable("gui.create_winter.machine.width", val(3)), 72, 42, 0.65f, cTextDark);
                info(a, Component.translatable("gui.create_winter.machine.status", Component.translatable(val(4) > 0 ? "gui.create_winter.machine.working" : "gui.create_winter.machine.idle")), 72, 51, 0.62f, cTextDark);
            }
            case SNOW_MAKER -> {
                info(a, Component.translatable("gui.create_winter.machine.cold", val(0), val(2)), 72, 22, 0.6f, cText);
                info(a, Component.translatable("gui.create_winter.machine.water", val(1), val(2)), 72, 31, 0.6f, cText);
                info(a, Component.translatable("gui.create_winter.machine.width", val(3)), 72, 40, 0.65f, cText);
                info(a, Component.translatable("gui.create_winter.machine.mode", Component.translatable(val(4) > 0 ? "message.create_winter.snow_maker.powder" : "message.create_winter.snow_maker.layer")), 72, 48, 0.62f, cTextDark);
            }
            case FREEZER, COLD_CRISPER -> {
                info(a, Component.translatable("gui.create_winter.machine.cold", val(0), val(1)), 66, 22, 0.62f, cText);
                info(a, Component.translatable("gui.create_winter.machine.status", Component.translatable(val(4) > 0 ? "gui.create_winter.machine.working" : "gui.create_winter.machine.idle")), 66, 31, 0.62f, cTextDark);
                info(a, Component.translatable("gui.create_winter.machine.progress", Math.round(val(2) * 100f / Math.max(1, val(3)))), 66, 55, 0.62f, cText);
                if (menu.kind == MachineKind.COLD_CRISPER) info(a, Component.translatable("gui.create_winter.machine.cold_cost", val(5)), 66, 63, 0.55f, cTextDark);
            }
            case COCKTAIL_STATION -> {
                info(a, Component.translatable("gui.create_winter.machine.current_glass"), 74, 14, 0.55f, cTextDark);
                info(a, Component.translatable("gui.create_winter.machine.addable"), 106, 9, 0.55f, cTextDark);
                for (int i = 0; i < 6; i++) {
                    ItemStack st = menu.slots.get(1 + i).getItem();
                    if (st.isEmpty() || !CocktailMixer.isAddable(st)) continue;
                    int y = 20 + i * 10;
                    a.pose().pushPose();
                    a.pose().translate(109, y, 200f);
                    a.pose().scale(0.5f, 0.5f, 1f);
                    a.renderItem(st, 0, 0);
                    a.pose().popPose();
                    a.pose().pushPose();
                    a.pose().translate(120, y + 2, 200f);
                    a.pose().scale(0.55f, 0.55f, 1f);
                    a.drawString(font, st.getHoverName(), 0, 0, cTextDark, false);
                    a.pose().popPose();
                    if (st.getCount() > 1) info(a, Component.literal("x" + st.getCount()), 152, y + 2, 0.5f, cTextDark);
                }
                ItemStack base = menu.slots.get(0).getItem();
                if (!base.isEmpty() && base.hasTag() && base.getTag().getInt("MixAdded") > 0) {
                    int sw = base.getTag().getInt("MixSweet"), so = base.getTag().getInt("MixSour"), co = base.getTag().getInt("MixCold"), he = base.getTag().getInt("MixHeat");
                    info(a, Component.translatable("gui.create_winter.machine.mix_summary", sw, so, co, he), 8, 77, 0.5f, cTextDark);
                }
            }
            case FIREWORK_RACK -> info(a, Component.translatable("gui.create_winter.machine.rack", val(0)), 8, 59, 0.68f, cText);
            case AURORA_BEACON -> {
                info(a, Component.translatable("gui.create_winter.machine.cold", val(0), val(1)), 68, 28, 0.68f, cText);
                BlockState s = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getBlockState(menu.pos);
                int t = s != null && s.hasProperty(AuroraBeaconBlock.TIER) ? s.getValue(AuroraBeaconBlock.TIER) : 0;
                info(a, Component.translatable("gui.create_winter.machine.tier", t), 68, 40, 0.68f, cTextDark);
            }
            case FLOWER_BED -> {
                info(a, Component.translatable("gui.create_winter.machine.planted", val(0), 4), 8, 24, 0.65f, cText);
                info(a, Component.translatable("gui.create_winter.machine.progress", val(2) >= 2 ? 100 : Math.round(val(1) * 100f / 200f)), 8, 34, 0.65f, cTextDark);
            }
            default -> {
            }
        }
        for (MachineLayout.Btn btn : MachineLayout.buttons(menu.kind)) {
            Component t = Component.translatable(btn.key());
            if (menu.kind == MachineKind.FIRE_STILL && btn.action() == 0) {
                if (val(4) <= 0) t = Component.translatable("gui.create_winter.machine.mode_none");
                else t = Component.translatable(val(5) > 0 ? "gui.create_winter.machine.mode_rectify_btn" : "gui.create_winter.machine.mode_normal_btn");
            }
            int w = font.width(t);
            a.drawString(font, t, btn.x() + (btn.w() - w) / 2, btn.y() + (btn.h() - 8) / 2, cText, false);
        }
        a.drawString(font, Component.translatable("container.inventory"), 8, inventoryLabelY, cText, false);
    }

    private void deco(GuiGraphics a, int e, int f, int g, int h) {
        int i = cEdge;
        int j = warm ? 0xFFE7B77A : 0xFF9BD8F4;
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
        IceUi.crystal(a, e + g / 2, f - 4, warm ? 0xFFD98A3C : 0xFF7BC5EB);
    }
}