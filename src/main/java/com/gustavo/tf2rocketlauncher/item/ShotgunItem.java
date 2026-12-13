package com.gustavo.tf2rocketlauncher.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.ProjectileUtil;

public class ShotgunItem extends Item {
    private static final int PELLETS = 10;
    private static final int COOLDOWN_TICKS = 18;
    private static final double RANGE = 12.0D;
    private static final float DAMAGE_PER_PELLET = 2.5F;
    private static final double SPREAD = 0.075D;

    public ShotgunItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        AmmoManager.initialize(stack);

        if (AmmoManager.magazine(stack) <= 0) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("Нет патронов! Нажмите R для перезарядки."), true);
            }
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide) {
            if (!AmmoManager.consumeRound(stack)) return InteractionResultHolder.fail(stack);

            Vec3 start = player.getEyePosition();
            Vec3 look = player.getViewVector(1.0F);

            for (int i = 0; i < PELLETS; i++) {
                Vec3 direction = look.add(
                        player.getRandom().triangle(0.0D, SPREAD),
                        player.getRandom().triangle(0.0D, SPREAD),
                        player.getRandom().triangle(0.0D, SPREAD)
                ).normalize();
                Vec3 intendedEnd = start.add(direction.scale(RANGE));

                BlockHitResult blockHit = level.clip(new ClipContext(
                        start, intendedEnd,
                        ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE,
                        player
                ));
                Vec3 end = blockHit.getType() == HitResult.Type.MISS
                        ? intendedEnd
                        : blockHit.getLocation();

                AABB searchBox = player.getBoundingBox()
                        .expandTowards(end.subtract(start))
                        .inflate(0.75D);
                EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                        player, start, end, searchBox,
                        entity -> entity instanceof LivingEntity
                                && entity != player && entity.isPickable(),
                        0.0D
                );
                if (entityHit != null && entityHit.getEntity() instanceof LivingEntity target) {
                    target.hurt(level.damageSources().playerAttack(player), DAMAGE_PER_PELLET);
                }
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.8F, 1.6F);
        }

        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
