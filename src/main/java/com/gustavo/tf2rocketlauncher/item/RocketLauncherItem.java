package com.gustavo.tf2rocketlauncher.item;

import com.gustavo.tf2rocketlauncher.entity.ModEntities;
import com.gustavo.tf2rocketlauncher.entity.RocketProjectile;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class RocketLauncherItem extends Item {
    private static final int FIRE_COOLDOWN_TICKS = 12;
    private static final float ROCKET_SPEED = 2.8F;

    public RocketLauncherItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        AmmoManager.initialize(stack);

        if (AmmoManager.magazine(stack) <= 0) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("Нет ракет! Нажмите R для перезарядки."), true);
            }
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide) {
            if (!AmmoManager.consumeRound(stack)) return InteractionResultHolder.fail(stack);

            RocketProjectile rocket = new RocketProjectile(ModEntities.ROCKET, level);
            rocket.setOwner(player);
            rocket.setPos(player.getX(), player.getEyeY() - 0.15D, player.getZ());
            rocket.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, ROCKET_SPEED, 0.0F);
            level.addFreshEntity(rocket);

            level.playSound(
                    null,
                    player.getX(), player.getY(), player.getZ(),
                    SoundEvents.CROSSBOW_SHOOT,
                    SoundSource.PLAYERS,
                    1.0F,
                    0.75F + level.random.nextFloat() * 0.1F
            );
        }

        player.getCooldowns().addCooldown(this, FIRE_COOLDOWN_TICKS);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
