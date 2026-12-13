package com.gustavo.tf2rocketlauncher.block;

import com.gustavo.tf2rocketlauncher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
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

    public SupplyBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.SUPPLY_BLOCK_ENTITY, pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SupplyBlockEntity blockEntity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) return;
        Item item = ModBlocks.itemFor(state.getBlock());
        if (item == null) return;

        AABB area = new AABB(pos.getX() - 0.15, pos.getY() + 0.8, pos.getZ() - 0.15,
                pos.getX() + 1.15, pos.getY() + 2.5, pos.getZ() + 1.15);
        boolean itemPresent = !serverLevel.getEntitiesOfClass(ItemEntity.class, area,
                entity -> !entity.isRemoved() && entity.getItem().is(item)).isEmpty();

        if (!blockEntity.hasSpawned) {
            blockEntity.spawn(serverLevel, pos, item);
            return;
        }

        if (itemPresent) {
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

    private void spawn(ServerLevel level, BlockPos pos, Item item) {
        ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.05,
                pos.getZ() + 0.5, new ItemStack(item));
        entity.setUnlimitedLifetime();
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
        hasSpawned = true;
        cooldown = 0;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("HasSpawned", hasSpawned);
        tag.putInt("Cooldown", cooldown);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        hasSpawned = tag.getBoolean("HasSpawned");
        cooldown = Math.max(0, tag.getInt("Cooldown"));
    }
}