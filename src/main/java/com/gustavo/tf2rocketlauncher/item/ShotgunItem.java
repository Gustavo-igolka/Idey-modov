package com.gustavo.tf2rocketlauncher.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.ProjectileUtil;

public class ShotgunItem extends Item {
    private static final int PELLETS = 10;
    private static final int COOLDOWN = 18;
    private static final double RANGE = 12.0D;

    public ShotgunItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            Vec3 start = player.getEyePosition();
            Vec3 look = player.getViewVector(1.0F);
            for (int i = 0; i < PELLETS; i++) {
                Vec3 direction = look.add(
                        player.getRandom().triangle(0.0D, 0.045D),
                        player.getRandom().triangle(0.0D, 0.045D),
                        player.getRandom().triangle(0.0D, 0.045D)
                ).normalize();
                Vec3 end = start.add(direction.scale(RANGE));
                AABB searchBox = player.getBoundingBox().expandTowards(direction.scale(RANGE)).inflate(1.0D);
                EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                        player, start, end, searchBox,
                        entity -> entity instanceof LivingEntity && entity != player && entity.isPickable(),
                        0.0D
                );
                if (hit != null && hit.getEntity() instanceof LivingEntity target) {
                    target.hurt(level.damageSources().playerAttack(player), 1.0F);
                }
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.35F, 1.8F);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
