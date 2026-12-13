package com.gustavo.tf2rocketlauncher.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MedkitItem extends Item {
    private final float healFraction;

    public MedkitItem(Properties properties, float healFraction) {
        super(properties.stacksTo(16));
        this.healFraction = healFraction;
    }

    public boolean canHeal(Player player) {
        return player.getHealth() < player.getMaxHealth();
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !(entity instanceof Player player) || !canHeal(player)) return;
        float missing = player.getMaxHealth() - player.getHealth();
        float amount = Math.min(missing, player.getMaxHealth() * healFraction);
        if (amount <= 0.0F) return;
        player.heal(amount);
        stack.shrink(1);
    }
}