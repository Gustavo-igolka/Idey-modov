package com.gustavo.tf2rocketlauncher.block;

import com.gustavo.tf2rocketlauncher.item.AmmoPickupItem;
import com.gustavo.tf2rocketlauncher.item.MedkitItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;

public class SupplyItemEntity extends ItemEntity {
    public SupplyItemEntity(net.minecraft.world.level.Level level, double x, double y, double z,
                            net.minecraft.world.item.ItemStack stack) {
        super(level, x, y, z, stack);
    }

    @Override
    public void playerTouch(Player player) {
        if (level().isClientSide) return;
        if (getItem().getItem() instanceof MedkitItem medkit && !medkit.canHeal(player)) return;
        if (getItem().getItem() instanceof AmmoPickupItem ammo && !ammo.canRefill(player)) return;
        super.playerTouch(player);
    }
}