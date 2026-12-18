package com.wtz.createwinter.registry;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.fluid.ColdAirFluid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Consumer;

public class ModFluids {
    public static final DeferredRegister<FluidType> A = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, CreateWinter.MODID);
    public static final DeferredRegister<Fluid> B = DeferredRegister.create(ForgeRegistries.FLUIDS, CreateWinter.MODID);

    public static final RegistryObject<FluidType> COLD_AIR_TYPE = A.register("cold_air", () -> new FluidType(FluidType.Properties.create()
            .descriptionId("fluid_type.create_winter.cold_air")
            .density(-100)
            .viscosity(300)
            .temperature(120)
            .canDrown(false)
            .canSwim(false)
            .canConvertToSource(false)
            .lightLevel(4)) {
        @Override
        public void initializeClient(Consumer<IClientFluidTypeExtensions> a) {
            a.accept(new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return CreateWinter.asResource("block/cold_air_still");
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return CreateWinter.asResource("block/cold_air_flow");
                }
            });
        }
    });

    public static final RegistryObject<FlowingFluid> COLD_AIR = B.register("cold_air", ColdAirFluid.Source::new);
    public static final RegistryObject<FlowingFluid> COLD_AIR_FLOWING = B.register("cold_air_flowing", ColdAirFluid.Flowing::new);

    public static void register(IEventBus a) {
        A.register(a);
        B.register(a);
    }
}