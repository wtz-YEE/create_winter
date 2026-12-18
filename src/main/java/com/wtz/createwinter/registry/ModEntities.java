package com.wtz.createwinter.registry;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.entity.ColdAirHovercraft;
import com.wtz.createwinter.entity.FrostGrenadeEntity;
import com.wtz.createwinter.entity.MolotovEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> A = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, CreateWinter.MODID);

    public static final RegistryObject<EntityType<ColdAirHovercraft>> HOVERCRAFT = A.register("cold_air_hovercraft",
            () -> EntityType.Builder.<ColdAirHovercraft>of(ColdAirHovercraft::new, MobCategory.MISC)
                    .sized(1.4f, 0.6f)
                    .clientTrackingRange(10)
                    .build("create_winter:cold_air_hovercraft"));

    public static final RegistryObject<EntityType<FrostGrenadeEntity>> FROST_GRENADE = A.register("frost_grenade",
            () -> EntityType.Builder.<FrostGrenadeEntity>of(FrostGrenadeEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("create_winter:frost_grenade"));

    public static final RegistryObject<EntityType<MolotovEntity>> MOLOTOV = A.register("molotov",
            () -> EntityType.Builder.<MolotovEntity>of(MolotovEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("create_winter:molotov"));

    public static final RegistryObject<EntityType<com.wtz.createwinter.entity.IceSled>> ICE_SLED = A.register("ice_sled",
            () -> EntityType.Builder.<com.wtz.createwinter.entity.IceSled>of(com.wtz.createwinter.entity.IceSled::new, MobCategory.MISC)
                    .sized(1.4f, 0.7f)
                    .clientTrackingRange(10)
                    .build("create_winter:ice_sled"));

    public static void register(IEventBus a) {
        A.register(a);
    }
}