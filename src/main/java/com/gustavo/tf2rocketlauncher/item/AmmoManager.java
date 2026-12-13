package com.gustavo.tf2rocketlauncher.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class AmmoManager {
    private static final String MAGAZINE_KEY = "Tf2Magazine";
    private static final String RESERVE_KEY = "Tf2Reserve";

    private AmmoManager() {}

    public static boolean isWeapon(Item item) {
        return item == ModItems.ROCKET_LAUNCHER || item == ModItems.SHOTGUN;
    }

    public static int magazineSize(Item item) {
        if (item == ModItems.ROCKET_LAUNCHER) return 4;
        if (item == ModItems.SHOTGUN) return 6;
        return 0;
    }

    public static int startingReserve(Item item) {
        if (item == ModItems.ROCKET_LAUNCHER) return 20;
        if (item == ModItems.SHOTGUN) return 32;
        return 0;
    }

    public static void initialize(ItemStack stack) {
        if (stack.isEmpty() || !isWeapon(stack.getItem())) return;
        CompoundTag tag = getTag(stack);
        boolean changed = false;
        if (!tag.contains(MAGAZINE_KEY)) {
            tag.putInt(MAGAZINE_KEY, magazineSize(stack.getItem()));
            changed = true;
        }
        if (!tag.contains(RESERVE_KEY)) {
            tag.putInt(RESERVE_KEY, startingReserve(stack.getItem()));
            changed = true;
        }
        if (changed) setTag(stack, tag);
    }

    public static int magazine(ItemStack stack) {
        initialize(stack);
        return Math.max(0, getTag(stack).getInt(MAGAZINE_KEY));
    }

    public static int reserve(ItemStack stack) {
        initialize(stack);
        return Math.max(0, getTag(stack).getInt(RESERVE_KEY));
    }

    public static boolean consumeRound(ItemStack stack) {
        initialize(stack);
        CompoundTag tag = getTag(stack);
        int magazine = Math.max(0, tag.getInt(MAGAZINE_KEY));
        if (magazine <= 0) return false;
        tag.putInt(MAGAZINE_KEY, magazine - 1);
        setTag(stack, tag);
        return true;
    }

    public static int reload(ItemStack stack) {
        if (stack.isEmpty() || !isWeapon(stack.getItem())) return 0;
        initialize(stack);
        CompoundTag tag = getTag(stack);
        int magazine = Math.max(0, tag.getInt(MAGAZINE_KEY));
        int reserve = Math.max(0, tag.getInt(RESERVE_KEY));
        int needed = Math.max(0, magazineSize(stack.getItem()) - magazine);
        int loaded = Math.min(needed, reserve);
        if (loaded <= 0) return 0;
        tag.putInt(MAGAZINE_KEY, magazine + loaded);
        tag.putInt(RESERVE_KEY, reserve - loaded);
        setTag(stack, tag);
        return loaded;
    }

    public static boolean canRefillAllReserves(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (canRefillReserve(stack)) return true;
        }
        return canRefillReserve(player.getOffhandItem());
    }

    private static boolean canRefillReserve(ItemStack stack) {
        if (stack.isEmpty() || !isWeapon(stack.getItem())) return false;
        initialize(stack);
        return reserve(stack) < startingReserve(stack.getItem());
    }

    public static int refillAllReserves(Player player) {
        return refillAllReserves(player, 1.0F);
    }

    public static int refillAllReserves(Player player, float fraction) {
        int restored = 0;
        for (ItemStack stack : player.getInventory().items) restored += refillReserve(stack, fraction);
        restored += refillReserve(player.getOffhandItem(), fraction);
        return restored;
    }

    private static int refillReserve(ItemStack stack, float fraction) {
        if (stack.isEmpty() || !isWeapon(stack.getItem())) return 0;
        initialize(stack);
        CompoundTag tag = getTag(stack);
        int current = Math.max(0, tag.getInt(RESERVE_KEY));
        int maximum = startingReserve(stack.getItem());
        int target = Math.min(maximum, current + Math.max(1, (int) Math.ceil(maximum * fraction)));
        int added = target - current;
        if (added > 0) {
            tag.putInt(RESERVE_KEY, target);
            setTag(stack, tag);
        }
        return added;
    }

    private static CompoundTag getTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static void setTag(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}