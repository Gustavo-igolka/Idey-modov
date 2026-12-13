package com.gustavo.tf2rocketlauncher;

import com.gustavo.tf2rocketlauncher.block.ModBlocks;
import com.gustavo.tf2rocketlauncher.item.ModItems;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs {
    public static final CreativeModeTab TF2 = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            ResourceLocation.fromNamespaceAndPath(Tf2RocketLauncher.MOD_ID, "tf2_items"),
            CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                    .title(Component.translatable("itemGroup.tf2_rocket_launcher"))
                    .icon(() -> new ItemStack(ModItems.ROCKET_LAUNCHER))
                    .displayItems((parameters, entries) -> {
                        entries.accept(ModItems.ROCKET_LAUNCHER);
                        entries.accept(ModItems.SHOTGUN);
                        entries.accept(ModItems.SHOVEL);
                        entries.accept(ModItems.AMMO_PACK);
                        entries.accept(ModItems.MINI_MEDKIT);
                        entries.accept(ModItems.MEDKIT);
                        entries.accept(ModItems.SMALL_AMMO_PACK);
                        entries.accept(ModItems.LARGE_AMMO_PACK);
                        entries.accept(ModBlocks.MINI_MEDKIT_SPAWNER);
                        entries.accept(ModBlocks.MEDKIT_SPAWNER);
                        entries.accept(ModBlocks.SMALL_AMMO_SPAWNER);
                        entries.accept(ModBlocks.LARGE_AMMO_SPAWNER);
                        entries.accept(ModBlocks.RED_TEAM_SPAWN);
                        entries.accept(ModBlocks.BLU_TEAM_SPAWN);
                        entries.accept(ModBlocks.SUPPLY_CABINET);
                    }).build()
    );

    private ModCreativeTabs() {}
    public static void initialize() {}
}
