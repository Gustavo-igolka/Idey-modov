package com.gustavo.tf2rocketlauncher.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class AmmoPackItem extends Item {
    public AmmoPackItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !(entity instanceof Player player)) return;

        int restored = AmmoManager.refillAllReserves(player);
        if (restored <= 0) return;

        stack.shrink(1);
        player.displayClientMessage(
                Component.literal("Боезапас пополнен для всего оружия (+" + restored + ")."),
                true
        );
    }
}
