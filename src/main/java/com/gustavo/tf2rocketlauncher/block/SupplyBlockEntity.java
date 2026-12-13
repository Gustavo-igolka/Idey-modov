package com.gustavo.tf2rocketlauncher.block;

import com.gustavo.tf2rocketlauncher.item.ModItems;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class SupplyBlockEntity extends BlockEntity {
    private static final int RESPAWN_TICKS = 10 * 20;
    private boolean hasSpawned;
    private int cooldown;
    private UUID spawnedItemId;

    public SupplyBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.SUPPLY_BLOCK_ENTITY, pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SupplyBlockEntity blockEntity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) return;
        Item item = ModBlocks.itemFor(state.getBlock());
        if (item == null) return;

        if (!blockEntity.hasSpawned) {
            blockEntity.spawn(serverLevel, pos, item);
            return;
        }

        ItemEntity trackedItem = blockEntity.findSpawnedItem(serverLevel, pos, item);
        if (trackedItem != null) {
            if (blockEntity.cooldown != 0) {
                blockEntity.cooldown = 0;
                blockEntity.setChanged();
            }
            return;
        }

        if (blockEntity.cooldown == 0) {
            blockEntity.cooldown = RESPAWN_TICKS;
            blockEntity.setChanged();
            return;
        }

        blockEntity.cooldown--;
        if (blockEntity.cooldown <= 0) blockEntity.spawn(serverLevel, pos, item);
    }

    private ItemEntity findSpawnedItem(ServerLevel level, BlockPos pos, Item expectedItem) {
        if (spawnedItemId != null) {
            Entity entity = level.getEntity(spawnedItemId);
            if (entity instanceof ItemEntity itemEntity && !itemEntity.isRemoved()
                    && itemEntity.getItem().is(expectedItem)) {
                return itemEntity;
            }
        }

        // Fallback for older saved block entities and chunk reloads.
        AABB area = new AABB(pos.getX() - 0.35, pos.getY() + 0.65, pos.getZ() - 0.35,
                pos.getX() + 1.35, pos.getY() + 2.75, pos.getZ() + 1.35);
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area,
                candidate -> !candidate.isRemoved() && candidate.getItem().is(expectedItem))) {
            spawnedItemId = entity.getUUID();
            setChanged();
            return entity;
        }
        return null;
    }

    private void spawn(ServerLevel level, BlockPos pos, Item item) {
        ItemEntity entity = new SupplyItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.05,
                pos.getZ() + 0.5, new ItemStack(item));
        entity.setUnlimitedLifetime();
        entity.setDefaultPickUpDelay();
        entity.setNoGravity(true);
        entity.setDeltaMovement(0.0, 0.0, 0.0);
        level.addFreshEntity(entity);
        spawnedItemId = entity.getUUID();
        hasSpawned = true;
        cooldown = 0;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("HasSpawned", hasSpawned);
        tag.putInt("Cooldown", cooldown);
        if (spawnedItemId != null) tag.putUUID("SpawnedItem", spawnedItemId);
        else tag.remove("SpawnedItem");
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        hasSpawned = tag.getBoolean("HasSpawned");
        cooldown = Math.max(0, tag.getInt("Cooldown"));
        spawnedItemId = tag.hasUUID("SpawnedItem") ? tag.getUUID("SpawnedItem") : null;
    }
}