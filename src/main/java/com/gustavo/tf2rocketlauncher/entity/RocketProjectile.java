package com.gustavo.tf2rocketlauncher.entity;

import com.gustavo.tf2rocketlauncher.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class RocketProjectile extends ThrowableItemProjectile {
    private static final double BLAST_RADIUS = 3.2D;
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
            explodeAt(position());
            discard();
        }
    }

    private void explodeAt(Vec3 center) {
        // Explicit particles and sound: the zero-strength vanilla explosion does not
        // supply gameplay damage/knockback and cannot break blocks.
        level().explode(this, center.x, center.y, center.z, 0.0F, Level.ExplosionInteraction.NONE);
        if (level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y, center.z,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.SMOKE, center.x, center.y, center.z,
                    14, 0.28D, 0.22D, 0.28D, 0.035D);
        }
        level().playSound(null, center.x, center.y, center.z,
                SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.0F, 0.9F);

        AABB area = new AABB(center, center).inflate(BLAST_RADIUS);
        for (LivingEntity target : level().getEntitiesOfClass(LivingEntity.class, area)) {
            Vec3 targetCenter = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
            Vec3 offset = targetCenter.subtract(center);
            double distance = offset.length();
            if (distance > BLAST_RADIUS) continue;

            double falloff = Math.max(0.0D, 1.0D - distance / BLAST_RADIUS);
            boolean selfHit = target == getOwner();

            // Self damage is deliberately low; other targets take a stronger hit.
            float damage = (float) ((selfHit ? 3.0D : 12.0D) * falloff);
            if (damage > 0.1F) {
                target.hurt(level().damageSources().explosion(this, getOwner()), damage);
            }

            // Blast impulse is applied independently from damage for a reliable rocket jump.
            Vec3 direction = offset.lengthSqr() < 1.0E-6D
                    ? new Vec3(0.0D, 1.0D, 0.0D)
                    : offset.normalize();
            direction = direction.add(0.0D, selfHit ? 0.85D : 0.3D, 0.0D).normalize();
            double impulse = (selfHit ? 3.0D : 1.65D) * falloff;
            target.setDeltaMovement(target.getDeltaMovement().add(direction.scale(impulse)));
            target.hurtMarked = true;
        }
    }
}
