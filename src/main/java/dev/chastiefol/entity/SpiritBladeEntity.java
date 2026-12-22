package dev.chastiefol.entity;

import dev.chastiefol.content.ModContent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public final class SpiritBladeEntity extends ThrowableItemProjectile {
    private static final String TARGET_TAG = "TargetId";
    private static final String DAMAGE_TAG = "BladeDamage";
    private int targetId = -1;
    private float damage = 5.0f;

    public SpiritBladeEntity(EntityType<? extends SpiritBladeEntity> type, Level level) {
        super(type, level);
    }

    public SpiritBladeEntity(Level level, LivingEntity owner, LivingEntity target, float damage) {
        super(ModContent.SPIRIT_BLADE.get(), owner, level);
        this.targetId = target.getId();
        this.damage = damage;
        Vec3 direction = target.getBoundingBox().getCenter().subtract(owner.getEyePosition()).normalize();
        setPos(owner.getX() - direction.z * 0.55, owner.getY() + 1.05, owner.getZ() + direction.x * 0.55);
        setNoGravity(true);
        setDeltaMovement(direction.scale(0.85));
    }

    @Override
    protected Item getDefaultItem() {
        return ModContent.SPIRIT_BLADE_ITEM.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.END_ROD, getX(), getY(), getZ(), 0, 0, 0);
            level().addParticle(ParticleTypes.CRIT, getX(), getY(), getZ(), 0, 0, 0);
        } else {
            Entity target = level().getEntity(targetId);
            if (target instanceof LivingEntity livingTarget && livingTarget.isAlive() && tickCount < 32) {
                Vec3 desired = livingTarget.getBoundingBox().getCenter().subtract(position()).normalize().scale(0.95);
                Vec3 velocity = getDeltaMovement().scale(0.72).add(desired.scale(0.28)).normalize().scale(0.92);
                setDeltaMovement(velocity);
            }
            if (tickCount > 50) discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide) discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity owner = getOwner();
        Entity hit = result.getEntity();
        if (!level().isClientSide && hit instanceof LivingEntity target && target != owner
                && (owner == null || !target.isAlliedTo(owner))) {
            target.hurt(damageSources().indirectMagic(this, owner), damage);
            target.invulnerableTime = 0;
            target.knockback(0.22, getDeltaMovement().x, getDeltaMovement().z);
            level().broadcastEntityEvent(target, (byte) 4);
            discard();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt(TARGET_TAG, targetId);
        tag.putFloat(DAMAGE_TAG, damage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        targetId = tag.getInt(TARGET_TAG);
        damage = tag.getFloat(DAMAGE_TAG);
    }

    public int getTargetId() {
        return targetId;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
