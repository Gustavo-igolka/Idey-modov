package com.gustavo.tf2rocketlauncher.block;

import com.gustavo.tf2rocketlauncher.Tf2RocketLauncher;
import com.gustavo.tf2rocketlauncher.item.ModItems;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
    private static final BlockBehaviour.Properties PROPERTIES =
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F, 6.0F);

    public static final Block MINI_MEDKIT_SPAWNER = registerBlock("mini_medkit_spawner", new SupplyBlock(PROPERTIES));
    public static final Block MEDKIT_SPAWNER = registerBlock("medkit_spawner", new SupplyBlock(PROPERTIES));
    public static final Block SMALL_AMMO_SPAWNER = registerBlock("small_ammo_spawner", new SupplyBlock(PROPERTIES));
    public static final Block LARGE_AMMO_SPAWNER = registerBlock("large_ammo_spawner", new SupplyBlock(PROPERTIES));
    public static final Block RED_TEAM_SPAWN = registerBlock("red_team_spawn",
            new TeamSpawnBlock(PROPERTIES, "tf2_team_red", "RED"));
    public static final Block BLU_TEAM_SPAWN = registerBlock("blu_team_spawn",
            new TeamSpawnBlock(PROPERTIES, "tf2_team_blue", "BLU"));
    public static final Block SUPPLY_CABINET = registerBlock("supply_cabinet",
            new SupplyCabinetBlock(PROPERTIES.noOcclusion()));

    public static final BlockEntityType<SupplyBlockEntity> SUPPLY_BLOCK_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
                    ResourceLocation.fromNamespaceAndPath(Tf2RocketLauncher.MOD_ID, "supply_spawner"),
                    FabricBlockEntityTypeBuilder.create(SupplyBlockEntity::new,
                            MINI_MEDKIT_SPAWNER, MEDKIT_SPAWNER, SMALL_AMMO_SPAWNER, LARGE_AMMO_SPAWNER).build(null));

    private ModBlocks() {}

    private static Block registerBlock(String name, Block block) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Tf2RocketLauncher.MOD_ID, name);
        Registry.register(BuiltInRegistries.BLOCK, id, block);
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties()));
        return block;
    }

    public static Item itemFor(Block block) {
        if (block == MINI_MEDKIT_SPAWNER) return ModItems.MINI_MEDKIT;
        if (block == MEDKIT_SPAWNER) return ModItems.MEDKIT;
        if (block == SMALL_AMMO_SPAWNER) return ModItems.SMALL_AMMO_PACK;
        if (block == LARGE_AMMO_SPAWNER) return ModItems.LARGE_AMMO_PACK;
        return null;
    }

    public static void initialize() {}
}