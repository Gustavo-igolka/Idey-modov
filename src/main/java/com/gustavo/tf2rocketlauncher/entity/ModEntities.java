package com.gustavo.tf2rocketlauncher.entity;

import com.gustavo.tf2rocketlauncher.Tf2RocketLauncher;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.core.Registry;

public final class ModEntities {
    public static final EntityType<RocketProjectile> ROCKET = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(Tf2RocketLauncher.MOD_ID, "rocket"),
            EntityType.Builder.<RocketProjectile>of(RocketProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .build("rocket")
    );

    private ModEntities() {
    }

    public static void initialize() {
        // Forces entity registration.
    }
}
