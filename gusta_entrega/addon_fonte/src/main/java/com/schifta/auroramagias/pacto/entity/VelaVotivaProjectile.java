package com.schifta.auroramagias.pacto.entity;

import com.schifta.auroramagias.PactoConfig;
import com.schifta.auroramagias.pacto.PactoRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Vela Votiva: uma das velas do Gusta, arremessada; explode em fogo azul ao tocar em algo. */
public class VelaVotivaProjectile extends Projectile {
    private float dano = 13f;
    private float raio = 3f;
    private int nivel = 1;
    private int vida = 0;

    public VelaVotivaProjectile(EntityType<? extends VelaVotivaProjectile> type, Level level) {
        super(type, level);
    }

    public static VelaVotivaProjectile criar(Level level, LivingEntity dono, float dano, float raio, int nivel) {
        VelaVotivaProjectile p = new VelaVotivaProjectile(PactoRegistry.VELA_VOTIVA.get(), level);
        p.setOwner(dono);
        p.dano = dano;
        p.raio = raio;
        p.nivel = nivel;
        Vec3 olhar = dono.getLookAngle();
        p.setPos(dono.getX() + olhar.x * 0.5, dono.getEyeY() + 0.3, dono.getZ() + olhar.z * 0.5);
        p.setDeltaMovement(olhar.scale(1.15).add(0, 0.12, 0));
        return p;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        if (++vida > 100) {
            if (level() instanceof ServerLevel sl) explodir(sl);
            return;
        }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            onHit(hit);
            if (isRemoved()) return;
        }
        Vec3 v = getDeltaMovement().add(0, -0.035, 0);
        setDeltaMovement(v);
        setPos(getX() + v.x, getY() + v.y, getZ() + v.z);
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.45, getZ(), 0, 0.01, 0);
            if (random.nextInt(2) == 0) level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.5, getZ(), 0, 0.02, 0);
        }
    }

    public int idade() {
        return vida;
    }

    @Override
    protected void onHitEntity(EntityHitResult r) {
        if (level() instanceof ServerLevel sl) explodir(sl);
    }

    @Override
    protected void onHitBlock(BlockHitResult r) {
        super.onHitBlock(r);
        if (level() instanceof ServerLevel sl) explodir(sl);
    }

    private void explodir(ServerLevel sl) {
        Entity dono = getOwner();
        AbstractSpell spell = PactoRegistry.VELA.get();
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(raio))) {
            if (e == dono || e.distanceToSqr(this) > raio * raio) continue;
            if (dono instanceof LivingEntity d) {
                if (DamageSources.applyDamage(e, dano, spell.getDamageSource(this, d))) {
                    e.addEffect(new MobEffectInstance(PactoRegistry.FOGO_ESPIRITUAL, PactoConfig.FOGO_DURACAO.get(), Math.max(0, nivel - 1)), d);
                }
            }
        }
        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.3, getZ(), 60, raio * 0.35, 0.4, raio * 0.35, 0.08);
        sl.sendParticles(ParticleTypes.SOUL, getX(), getY() + 0.3, getZ(), 12, raio * 0.3, 0.3, raio * 0.3, 0.04);
        sl.sendParticles(ParticleTypes.FLASH, getX(), getY() + 0.3, getZ(), 1, 0, 0, 0, 0);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.7f, 1.5f);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.2f, 0.8f);
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("dano", dano);
        tag.putFloat("raio", raio);
        tag.putInt("nivel", nivel);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        dano = tag.getFloat("dano");
        raio = tag.getFloat("raio");
        nivel = tag.getInt("nivel");
    }
}
