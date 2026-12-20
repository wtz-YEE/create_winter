package com.wtz.createwinter.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class ExoModuleItem extends Item {
    public enum ModuleType {
        STORAGE, EFFICIENCY, CAPACITY, REINFORCE, PUMP, MOBILITY, JET, FLUID_TANK, AUTO_CHARGE, PICKUP, INSULATION, FLASK, EXPEDITION, COLD_CHAIN, PORTABLE_TOOL, AUTO_ATTACK, INJECTION
    }

    private final ModuleType type;

    public ExoModuleItem(ModuleType a, Properties b) {
        super(b);
        type = a;
    }

    public ModuleType getType() {
        return type;
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        String e = switch (type) {
            case STORAGE -> "module.create_winter.storage.desc";
            case EFFICIENCY -> "module.create_winter.efficiency.desc";
            case CAPACITY -> "module.create_winter.capacity.desc";
            case REINFORCE -> "module.create_winter.reinforce.desc";
            case PUMP -> "module.create_winter.pump.desc";
            case MOBILITY -> "module.create_winter.mobility.desc";
            case JET -> "module.create_winter.jet.desc";
            case FLUID_TANK -> "module.create_winter.fluid_tank.desc";
            case AUTO_CHARGE -> "module.create_winter.auto_charge.desc";
            case PICKUP -> "module.create_winter.pickup.desc";
            case INSULATION -> "module.create_winter.insulation.desc";
            case FLASK -> "module.create_winter.flask.desc";
            case EXPEDITION -> "module.create_winter.expedition.desc";
            case COLD_CHAIN -> "module.create_winter.cold_chain.desc";
            case PORTABLE_TOOL -> "module.create_winter.portable_tool.desc";
            case AUTO_ATTACK -> "module.create_winter.auto_attack.desc";
            case INJECTION -> "module.create_winter.injection.desc";
        };
        c.add(Component.translatable(e).withStyle(ChatFormatting.GRAY));
        if (type == ModuleType.PORTABLE_TOOL) {
            c.add(Component.translatable("module.create_winter.portable_tool.desc2").withStyle(ChatFormatting.DARK_AQUA));
        }
    }
}