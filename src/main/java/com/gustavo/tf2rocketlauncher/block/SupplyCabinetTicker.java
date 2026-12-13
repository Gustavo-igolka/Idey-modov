package com.gustavo.tf2rocketlauncher.block;

import com.gustavo.tf2rocketlauncher.item.AmmoManager;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;

public final class SupplyCabinetTicker {
    private static final Map<UUID, Set<BlockPos>> NEAR_CABINETS = new HashMap<>();

    private SupplyCabinetTicker() {}

    public static void initialize() {
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (ServerPlayer player : world.players()) {
                Set<BlockPos> current = new HashSet<>();
                BlockPos origin = player.blockPosition();

                for (int x = -1; x <= 1; x++) {
                    for (int y = -1; y <= 2; y++) {
                        for (int z = -1; z <= 1; z++) {
                            BlockPos pos = origin.offset(x, y, z);
                            var state = world.getBlockState(pos);
                            if (state.getBlock() != ModBlocks.SUPPLY_CABINET
                                    || state.getValue(DoublePlantBlock.HALF) != DoubleBlockHalf.LOWER) {
                                continue;
                            }

                            AABB contactArea = new AABB(pos).inflate(0.16D);
                            if (contactArea.intersects(player.getBoundingBox())) {
                                current.add(pos.immutable());
                            }
                        }
                    }
                }

                Set<BlockPos> previous = NEAR_CABINETS.getOrDefault(player.getUUID(), Set.of());
                for (BlockPos cabinet : current) {
                    if (!previous.contains(cabinet)) {
                        AmmoManager.refillAllReserves(player, 1.0F);
                    }
                }
                if (current.isEmpty()) NEAR_CABINETS.remove(player.getUUID());
                else NEAR_CABINETS.put(player.getUUID(), current);
            }
        });
    }
}
