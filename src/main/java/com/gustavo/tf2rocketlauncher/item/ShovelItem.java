package com.gustavo.tf2rocketlauncher.item;

import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

public class ShovelItem extends SwordItem {
    public ShovelItem(Properties properties) {
        super(Tiers.IRON, properties.attributes(SwordItem.createAttributes(Tiers.IRON, 4, -2.8F)));
    }
}
