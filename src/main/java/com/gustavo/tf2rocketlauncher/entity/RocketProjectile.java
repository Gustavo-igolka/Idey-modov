package com.gustavo.tf2rocketlauncher.entity;

import com.gustavo.tf2rocketlauncher.item.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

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
        if (tickCount >= MAX_LIFETIME_TICKS) discard();
    }

    @Override
    protected void onHit(HitResult hitResult) {
        if (!level().isClientSide) {
            applyBlast();
            discard();
        }
    }

    private void applyBlast() {
        Vec3 center = position();
        for (LivingEntity target : level().getEntitiesOfClass(
                LivingEntity.class, new AABB(center, center).inflate(EXPLOSION_RADIUS))) {
            Vec3 offset = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D).subtract(center);
            double distance = offset.length();
            if (distance > EXPLOSION_RADIUS) continue;

            double falloff = 1.0D - distance / EXPLOSION_RADIUS;
            boolean selfHit = target == getOwner();
            float damage = (float) (6.0D * falloff * (selfHit ? 0.18D : 1.0D));
            if (damage > 0.1F) target.hurt(level().damageSources().explosion(this, getOwner()), damage);

            Vec3 direction = offset.lengthSqr() < 1.0E-6D
                    ? new Vec3(0.0D, 1.0D, 0.0D)
                    : offset.normalize();
            direction = direction.add(0.0D, selfHit ? 0.65D : 0.25D, 0.0D).normalize();
            double strength = (selfHit ? 2.35D : 1.55D) * falloff;
            target.setDeltaMovement(target.getDeltaMovement().add(direction.scale(strength)));
            target.hurtMarked = true;
        }
    }
}
