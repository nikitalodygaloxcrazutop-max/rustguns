package com.rustguns.entity;

import com.rustguns.RustGuns;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final RegistryKey<EntityType<?>> BULLET_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(RustGuns.MODID, "bullet"));

    public static final EntityType<BulletEntity> BULLET = Registry.register(Registries.ENTITY_TYPE, BULLET_KEY,
            EntityType.Builder.<BulletEntity>create(BulletEntity::new, SpawnGroup.MISC)
                    .dimensions(0.1f, 0.1f).maxTrackingRange(8).trackingTickInterval(1)
                    .disableSaving().disableSummon().build(BULLET_KEY));

    public static void init() {}
}
