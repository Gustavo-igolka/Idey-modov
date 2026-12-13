package com.gustavo.tf2rocketlauncher.item;

import com.gustavo.tf2rocketlauncher.Tf2RocketLauncher;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final Item ROCKET = register("rocket", new Item(new Item.Properties()));
    public static final Item ROCKET_LAUNCHER = register("rocket_launcher", new RocketLauncherItem(new Item.Properties()));
    public static final Item SHOTGUN = register("shotgun", new ShotgunItem(new Item.Properties()));
    public static final Item SHOVEL = register("shovel", new ShovelItem(new Item.Properties()));
    public static final Item AMMO_PACK = register("ammo_pack", new AmmoPackItem(new Item.Properties()));
    public static final Item MINI_MEDKIT = register("mini_medkit", new MedkitItem(new Item.Properties(), 0.205F));
    public static final Item MEDKIT = register("medkit", new MedkitItem(new Item.Properties(), 0.50F));
    public static final Item SMALL_AMMO_PACK = register("small_ammo_pack", new AmmoPickupItem(new Item.Properties(), 0.25F));
    public static final Item LARGE_AMMO_PACK = register("large_ammo_pack", new AmmoPickupItem(new Item.Properties(), 0.50F));

    private ModItems() {}

    private static Item register(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(Tf2RocketLauncher.MOD_ID, name), item);
    }

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(ROCKET_LAUNCHER);
            entries.accept(SHOTGUN);
            entries.accept(SHOVEL);
            entries.accept(AMMO_PACK);
            entries.accept(MINI_MEDKIT);
            entries.accept(MEDKIT);
            entries.accept(SMALL_AMMO_PACK);
            entries.accept(LARGE_AMMO_PACK);
        });
    }
}