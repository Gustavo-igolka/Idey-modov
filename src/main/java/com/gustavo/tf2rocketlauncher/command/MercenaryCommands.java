package com.gustavo.tf2rocketlauncher.command;

import com.gustavo.tf2rocketlauncher.item.ModItems;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import java.util.Set;

public final class MercenaryCommands {
    private static final Set<Item> SOLDIER_LOADOUT = Set.of(
            ModItems.ROCKET_LAUNCHER,
            ModItems.SHOTGUN,
            ModItems.SHOVEL
    );

    private MercenaryCommands() {}

    public static void initialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("mercenary")
                        .executes(context -> {
                            context.getSource().sendSuccess(() -> Component.literal(
                                    "Доступные наёмники: Солдат. Выбор: /mercenary soldier"), false);
                            return 1;
                        })
                        .then(Commands.literal("soldier").executes(context -> {
                            var player = context.getSource().getPlayerOrException();
                            player.getTags().stream()
                                    .filter(tag -> tag.startsWith("tf2_class_"))
                                    .toList()
                                    .forEach(player::removeTag);
                            player.addTag("tf2_class_soldier");

                            // Replace only this mod's Soldier weapons; keep the player's other items.
                            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                                var stack = player.getInventory().getItem(slot);
                                if (SOLDIER_LOADOUT.contains(stack.getItem())) {
                                    player.getInventory().setItem(slot, net.minecraft.world.item.ItemStack.EMPTY);
                                }
                            }

                            player.getInventory().add(ModItems.ROCKET_LAUNCHER.getDefaultInstance());
                            player.getInventory().add(ModItems.SHOTGUN.getDefaultInstance());
                            player.getInventory().add(ModItems.SHOVEL.getDefaultInstance());
                            context.getSource().sendSuccess(() -> Component.literal(
                                    "Вы выбрали класс: Солдат. Снаряжение обновлено."), false);
                            return 1;
                        }))));
    }
}
