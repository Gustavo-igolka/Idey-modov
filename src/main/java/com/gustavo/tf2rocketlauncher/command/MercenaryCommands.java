package com.gustavo.tf2rocketlauncher.command;

import com.gustavo.tf2rocketlauncher.item.AmmoManager;
import com.gustavo.tf2rocketlauncher.item.ModItems;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

public final class MercenaryCommands {
    private static final Set<Item> SOLDIER_LOADOUT = Set.of(
            ModItems.ROCKET_LAUNCHER,
            ModItems.SHOTGUN,
            ModItems.SHOVEL
    );

    private MercenaryCommands() {}

    private static int setTeam(net.minecraft.server.level.ServerPlayer player, String team) {
        player.getTags().stream()
                .filter(tag -> tag.equals("tf2_team_red") || tag.equals("tf2_team_blue"))
                .toList().forEach(player::removeTag);
        player.addTag("tf2_team_" + team);
        player.displayClientMessage(Component.literal(
                team.equals("red") ? "Вы вступили в команду RED." : "Вы вступили в команду BLU."), false);
        return 1;
    }

    public static void initialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("mercenary")
                        .executes(context -> {
                            context.getSource().sendSuccess(() -> Component.literal(
                                    "Доступные наёмники: Солдат. Выбор: /mercenary soldier"), false);
                            return 1;
                        })
                        .then(Commands.literal("team")
                                .then(Commands.literal("red").executes(context -> setTeam(context.getSource().getPlayerOrException(), "red")))
                                .then(Commands.literal("blue").executes(context -> setTeam(context.getSource().getPlayerOrException(), "blue"))))
                        .then(Commands.literal("reload").executes(context -> {
                            var player = context.getSource().getPlayerOrException();
                            ItemStack held = player.getMainHandItem();
                            int loaded = AmmoManager.reload(held);
                            if (loaded > 0) {
                                player.displayClientMessage(Component.literal(
                                        "Перезаряжено: +" + loaded + " | " +
                                        AmmoManager.magazine(held) + "/" +
                                        AmmoManager.magazineSize(held.getItem()) +
                                        " (резерв: " + AmmoManager.reserve(held) + ")"), true);
                            } else if (AmmoManager.isWeapon(held.getItem())) {
                                player.displayClientMessage(Component.literal(
                                        "Перезарядка не требуется или нет боезапаса."), true);
                            } else {
                                player.displayClientMessage(Component.literal(
                                        "Возьмите ракетницу или дробовик в основную руку."), true);
                            }
                            return 1;
                        }))
                        .then(Commands.literal("soldier").executes(context -> {
                            var player = context.getSource().getPlayerOrException();
                            player.getTags().stream()
                                    .filter(tag -> tag.startsWith("tf2_class_"))
                                    .toList()
                                    .forEach(player::removeTag);

                            player.addTag("tf2_class_soldier");

                            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                                ItemStack stack = player.getInventory().getItem(slot);
                                if (SOLDIER_LOADOUT.contains(stack.getItem())) {
                                    player.getInventory().setItem(slot, ItemStack.EMPTY);
                                }
                            }

                            ItemStack rocketLauncher = ModItems.ROCKET_LAUNCHER.getDefaultInstance();
                            AmmoManager.initialize(rocketLauncher);
                            ItemStack shotgun = ModItems.SHOTGUN.getDefaultInstance();
                            AmmoManager.initialize(shotgun);
                            player.getInventory().add(rocketLauncher);
                            player.getInventory().add(shotgun);
                            player.getInventory().add(ModItems.SHOVEL.getDefaultInstance());

                            context.getSource().sendSuccess(() -> Component.literal(
                                    "Вы выбрали класс: Солдат. Ракетница: 4/20, дробовик: 6/32."), false);
                            return 1;
                        }))));
    }
}
