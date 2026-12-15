package com.schifta.blacklilysword.deus;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * O meteoro (a pedra que o Deus jogou no rosto) caindo do céu até a mira. Só visual até o impacto:
 * explosão do jogo que NÃO quebra blocos e não dá o dano dela; o dano é o da barra (físico ou mágico).
 */
public class MeteorEntity extends Entity {
    public static final int FALL_TICKS = 30;
    private static final EntityDataAccessor<Float> SPIN = SynchedEntityData.defineId(MeteorEntity.class, EntityDataSerializers.FLOAT);

    private Vec3 target = Vec3.ZERO;
    private UUID owner;
    private float damage;
    private boolean magic;
    private int radius = 4;

    public MeteorEntity(EntityType<? extends MeteorEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static void launch(ServerLevel level, ServerPlayer owner, Vec3 target, float damage, boolean magic, int radius) {
        MeteorEntity m = new MeteorEntity(DeusRegistry.METEORO.get(), level);
        Vec3 back = owner.position().subtract(target).multiply(1, 0, 1);
        back = back.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : back.normalize();
        Vec3 start = target.add(back.scale(28)).add(0, 64, 0);
        m.setPos(start);
        m.target = target;
        m.owner = owner.getUUID();
        m.damage = damage;
        m.magic = magic;
        m.radius = radius;
        m.setDeltaMovement(target.subtract(start).scale(1.0 / FALL_TICKS));
        m.entityData.set(SPIN, owner.getRandom().nextFloat() * 360F);
        level.addFreshEntity(m);
        level.playSound(null, target.x, target.y, target.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 2.0F, 0.5F);
    }

    public float spinOffset() {
        return entityData.get(SPIN);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SPIN, 0F);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 v = getDeltaMovement();
        if (!level().isClientSide) setPos(getX() + v.x, getY() + v.y, getZ() + v.z);
        if (level().isClientSide) {
            for (int i = 0; i < 6; i++) {
                double ox = (random.nextDouble() - 0.5) * 1.6, oy = (random.nextDouble() - 0.5) * 1.6, oz = (random.nextDouble() - 0.5) * 1.6;
                level().addParticle(ParticleTypes.FLAME, getX() + ox, getY() + 1 + oy, getZ() + oz, -v.x * 0.1, -v.y * 0.1, -v.z * 0.1);
                level().addParticle(ParticleTypes.LARGE_SMOKE, getX() + ox, getY() + 1 + oy, getZ() + oz, -v.x * 0.05, -v.y * 0.05, -v.z * 0.05);
            }
            if (random.nextInt(2) == 0) level().addParticle(ParticleTypes.LAVA, getX(), getY() + 1, getZ(), 0, 0, 0);
            return;
        }
        if (tickCount == 1 || tickCount % 8 == 0) {
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 2.5F, 0.4F);
        }
        if (tickCount >= FALL_TICKS || owner == null) {
            if (owner != null) impact();
            discard();
        }
    }

    private void impact() {
        ServerLevel sl = (ServerLevel) level();
        Entity src = sl.getPlayerByUUID(owner);
        ExplosionDamageCalculator noDamage = new ExplosionDamageCalculator() {
            @Override
            public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
                return false;
            }
        };
        sl.explode(this, null, noDamage, target.x, target.y, target.z, Mth.clamp(radius, 1, DeusSettings.RAIO_MAX),
                false, Level.ExplosionInteraction.NONE);
        sl.sendParticles(ParticleTypes.LAVA, target.x, target.y + 0.5, target.z, 40, radius * 0.4, 0.4, radius * 0.4, 0.2);
        sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, target.x, target.y + 0.5, target.z, 30, radius * 0.4, 0.4, radius * 0.4, 0.05);
        if (damage <= 0) return;
        DamageSource ds;
        if (magic) ds = sl.damageSources().indirectMagic(this, src);
        else if (src instanceof ServerPlayer p) ds = sl.damageSources().playerAttack(p);
        else ds = sl.damageSources().generic();
        AABB box = new AABB(target, target).inflate(radius);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box)) {
            if (e == src || e.distanceToSqr(target) > radius * radius) continue;
            DeusEvents.bypass(() -> e.hurt(ds, damage));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 256 * 256;
    }
}
