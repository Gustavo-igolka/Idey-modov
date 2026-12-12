package com.gustavo.tf2rocketlauncher.entity;

import com.gustavo.tf2rocketlauncher.item.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class RocketProjectile extends ThrowableItemProjectile {
    private static final float EXPLOSION_RADIUS = 3.2F;
    private static final int MAX_LIFETIME_TICKS = 100;

    public RocketProjectile(EntityType<? extends RocketProjectile> entityType, Level level) {
        super(entityType, level);
        setNoGravity(true);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ROCKET;
    }

    @Override
    public void tick() {
        super.tick();
        setNoGravity(true);

        if (tickCount >= MAX_LIFETIME_TICKS) {
            discard();
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        if (!level().isClientSide) {
            // No block damage: the blast still damages and launches nearby entities,
            // including the shooter, which is what makes rocket jumping possible.
            level().explode(this, getX(), getY(), getZ(), EXPLOSION_RADIUS, Level.ExplosionInteraction.NONE);
            discard();
        }
    }
}
