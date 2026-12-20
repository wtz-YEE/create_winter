package com.wtz.createwinter.menu;

import com.wtz.createwinter.block.CocktailStationBlockEntity;
import com.wtz.createwinter.block.ColdAirChargerBlockEntity;
import com.wtz.createwinter.block.DiningCounterBlockEntity;
import com.wtz.createwinter.block.IcePlacerBlockEntity;
import com.wtz.createwinter.block.SnowMakerBlockEntity;
import com.wtz.createwinter.block.StationColdAirPortBlockEntity;
import com.wtz.createwinter.item.ExoData;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MachineActions {
    public static void handle(ServerPlayer a, BlockPos b, int c) {
        if (a == null) return;
        Level d = a.level();
        if (!d.hasChunkAt(b) || a.blockPosition().distSqr(b) > 64) return;
        MachineKind e = MachineKind.of(d.getBlockState(b).getBlock());
        if (e == null) return;
        switch (e) {
            case COCKTAIL_STATION -> {
                if (!(d.getBlockEntity(b) instanceof CocktailStationBlockEntity f)) return;
                if (c == 0) {
                    if (!f.stir()) {
                        a.displayClientMessage(Component.translatable("gui.create_winter.machine.no_recipe"), true);
                        return;
                    }
                    d.playSound(null, b, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.8f, 1.5f);
                    return;
                }
                if (c >= 10 && c < 16) {
                    if (f.addIngredient(c - 9)) d.playSound(null, b, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.55f, 1.4f + (c - 10) * 0.03f);
                    else a.displayClientMessage(Component.translatable("gui.create_winter.machine.no_recipe"), true);
                }
            }
            case FIRE_STILL -> {
                if (c != 0 || !(d.getBlockEntity(b) instanceof com.wtz.createwinter.block.FireStillBlockEntity f)) return;
                if (!f.toggleMode()) a.displayClientMessage(Component.translatable("message.create_winter.still_need_coil"), true);
                else d.playSound(null, b, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.6f, f.isRectifying() ? 1.4f : 0.9f);
            }
            case COLD_CRISPER -> {
            }
            case ICE_PLACER -> {
                if (c != 0 || !(d.getBlockEntity(b) instanceof IcePlacerBlockEntity f)) return;
                f.cycleWidth();
                a.displayClientMessage(Component.translatable("message.create_winter.ice_placer", f.getWidth()), true);
            }
            case SNOW_MAKER -> {
                if (!(d.getBlockEntity(b) instanceof SnowMakerBlockEntity f)) return;
                if (c == 0) f.cycleWidth();
                else if (c == 1) f.togglePowder();
                a.displayClientMessage(Component.translatable("message.create_winter.snow_maker", f.getWidth(), Component.translatable(f.isPowder() ? "message.create_winter.snow_maker.powder" : "message.create_winter.snow_maker.layer")), true);
            }
            case COLD_AIR_CHARGER -> {
                if (c != 0 || !(d.getBlockEntity(b) instanceof ColdAirChargerBlockEntity f)) return;
                chargeExo(a, b, f.getColdAir(), f::drainColdAir);
            }
            case STATION_COLD_AIR_PORT -> {
                if (c != 0 || !(d.getBlockEntity(b) instanceof StationColdAirPortBlockEntity f)) return;
                chargeExo(a, b, f.getColdAir(), f::drainColdAir);
            }
            case DINING_COUNTER -> {
                if (c != 0 || !(d.getBlockEntity(b) instanceof DiningCounterBlockEntity f)) return;
                if (f.getCold() < DiningCounterBlockEntity.COST) return;
                f.drainCold(DiningCounterBlockEntity.COST);
                ItemStack g = new ItemStack(ModBlocks.CHILLED_VODKA.get());
                if (!a.getInventory().add(g)) a.drop(g, false);
                a.getInventory().setChanged();
                d.playSound(null, b, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 1.3f);
            }
            default -> {
            }
        }
    }

    private static void chargeExo(ServerPlayer a, BlockPos b, int c, java.util.function.IntUnaryOperator d) {
        ItemStack e = a.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isExo(e)) return;
        int f = Math.min(c, ExoData.getCapacity(e) - ExoData.getColdAir(e));
        if (f <= 0) return;
        d.applyAsInt(f);
        ExoData.setColdAir(e, ExoData.getColdAir(e) + f);
        a.getInventory().setChanged();
        a.level().playSound(null, b, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 0.8f, 1.4f);
    }
}