package com.gustavo.tf2rocketlauncher.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class AmmoPickupItem extends Item {
    private final float refillFraction;

    public AmmoPickupItem(Properties properties, float refillFraction) {
        super(properties.stacksTo(16));
        this.refillFraction = refillFraction;
    }

    public boolean canRefill(Player player) {
        return AmmoManager.canRefillAllReserves(player);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !(entity instanceof Player player)) return;
        int restored = AmmoManager.refillAllReserves(player, refillFraction);
        if (restored <= 0) return;
        stack.shrink(1);
    }
}