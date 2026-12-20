package com.wtz.createwinter.registry;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.menu.ExoskeletonMenu;
import com.wtz.createwinter.menu.MachineMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> A = DeferredRegister.create(Registries.MENU, CreateWinter.MODID);

    public static final RegistryObject<MenuType<ExoskeletonMenu>> EXO = A.register("exoskeleton", () -> IForgeMenuType.create((a, b, c) -> {
        int d = c.readVarInt();
        int e = c.readVarInt();
        int f = c.readVarInt();
        int g = c.readVarInt();
        return new ExoskeletonMenu(a, b, d, e, f, g, new SimpleContainer(e + f + g), net.minecraft.world.item.ItemStack.EMPTY);
    }));

    public static final RegistryObject<MenuType<MachineMenu>> MACHINE = A.register("machine", () -> IForgeMenuType.create(MachineMenu::new));

    public static void register(IEventBus a) {
        A.register(a);
    }
}