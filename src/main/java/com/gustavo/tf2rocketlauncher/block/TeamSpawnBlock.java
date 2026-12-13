package com.gustavo.tf2rocketlauncher.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class TeamSpawnBlock extends Block {
    private final String teamTag;
    private final String teamName;

    public TeamSpawnBlock(Properties properties, String teamTag, String teamName) {
        super(properties);
        this.teamTag = teamTag;
        this.teamName = teamName;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;

        if (!serverPlayer.getTags().contains(teamTag)) {
            serverPlayer.displayClientMessage(Component.literal(
                    "Эта точка респавна предназначена для команды " + teamName + "."), true);
            return InteractionResult.CONSUME;
        }

        serverPlayer.setRespawnPosition(level.dimension(), pos.above(), 0.0F, true, true);
        serverPlayer.displayClientMessage(Component.literal(
                "Точка возрождения команды " + teamName + " установлена."), true);
        return InteractionResult.CONSUME;
    }
}
