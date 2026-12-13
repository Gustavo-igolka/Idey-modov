package com.gustavo.tf2rocketlauncher.item;

import com.gustavo.tf2rocketlauncher.Tf2RocketLauncher;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final Item ROCKET = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(Tf2RocketLauncher.MOD_ID, "rocket"),
            new Item(new Item.Properties())
    );
    public static final Item ROCKET_LAUNCHER = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(Tf2RocketLauncher.MOD_ID, "rocket_launcher"),
            new RocketLauncherItem(new Item.Properties())
    );
    public static final Item SHOTGUN = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(Tf2RocketLauncher.MOD_ID, "shotgun"),
            new ShotgunItem(new Item.Properties())
    );
    public static final Item SHOVEL = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(Tf2RocketLauncher.MOD_ID, "shovel"),
            new ShovelItem(new Item.Properties())
    );
    public static final Item AMMO_PACK = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(Tf2RocketLauncher.MOD_ID, "ammo_pack"),
            new AmmoPackItem(new Item.Properties())
    );

    private ModItems() {}

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(ROCKET_LAUNCHER);
            entries.accept(SHOTGUN);
            entries.accept(SHOVEL);
            entries.accept(AMMO_PACK);
        });
    }
}
