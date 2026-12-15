package com.schifta.auroramagias.pacto.entity;

import com.schifta.auroramagias.PactoConfig;
import com.schifta.auroramagias.pacto.PactoDamage;
import com.schifta.auroramagias.pacto.PactoRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Chama das Almas: bola de fogo azul do ataque normal do grimório.
 * Parte do dano (30%) ignora armadura; deixa o alvo com fogo espiritual.
 */
public class ChamaAlmaProjectile extends Projectile {
    private float dano = 11f;
    private int nivel = 1;
    private int vida = 0;

    public ChamaAlmaProjectile(EntityType<? extends ChamaAlmaProjectile> type, Level level) {
        super(type, level);
        this.noPhysics = false;
    }

    public static ChamaAlmaProjectile criar(Level level, LivingEntity dono, float dano, int nivel) {
        ChamaAlmaProjectile p = new ChamaAlmaProjectile(PactoRegistry.CHAMA_ALMA.get(), level);
        p.setOwner(dono);
        p.dano = dano;
        p.nivel = nivel;
        Vec3 olhar = dono.getLookAngle();
        p.setPos(dono.getX() + olhar.x * 0.6, dono.getEyeY() - 0.25 + olhar.y * 0.6, dono.getZ() + olhar.z * 0.6);
        p.setDeltaMovement(olhar.scale(1.6));
        return p;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        if (++vida > 60) {
            discard();
            return;
        }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            onHit(hit);
            if (isRemoved()) return;
        }
        Vec3 v = getDeltaMovement();
        setPos(getX() + v.x, getY() + v.y, getZ() + v.z);
        ProjectileUtil.rotateTowardsMovement(this, 1.0f);
        if (level().isClientSide) {
            for (int i = 0; i < 3; i++) {
                level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX() - v.x * i / 3, getY() - v.y * i / 3, getZ() - v.z * i / 3,
                        random.nextGaussian() * 0.01, random.nextGaussian() * 0.01, random.nextGaussian() * 0.01);
            }
            if (random.nextInt(3) == 0) level().addParticle(ParticleTypes.SOUL, getX(), getY(), getZ(), 0, 0.02, 0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult r) {
        if (!(level() instanceof ServerLevel sl)) return;
        Entity alvo = r.getEntity();
        Entity dono = getOwner();
        float ignora = PactoConfig.CHAMA_IGNORA_ARMADURA.get().floatValue();
        // 70% normal (armadura conta) + 30% que fura armadura
        DamageSource normal = PactoDamage.de(sl, this, dono);
        alvo.hurt(normal, dano * (1 - ignora));
        if (ignora > 0 && alvo instanceof LivingEntity le && le.isAlive()) {
            le.invulnerableTime = 0;
            le.hurt(new DamageSource(sl.damageSources().magic().typeHolder(), this, dono), dano * ignora);
        }
        if (alvo instanceof LivingEntity le && le.isAlive()) {
            le.addEffect(new MobEffectInstance(PactoRegistry.FOGO_ESPIRITUAL, PactoConfig.FOGO_DURACAO.get(), Math.max(0, nivel - 1)),
                    dono instanceof LivingEntity d ? d : null);
        }
        explodir(sl);
    }

    @Override
    protected void onHitBlock(BlockHitResult r) {
        super.onHitBlock(r);
        if (level() instanceof ServerLevel sl) explodir(sl);
    }

    private void explodir(ServerLevel sl) {
        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 14, 0.15, 0.15, 0.15, 0.06);
        sl.sendParticles(ParticleTypes.SOUL, getX(), getY(), getZ(), 3, 0.1, 0.1, 0.1, 0.02);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 0.8f, 1.4f);
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("dano", dano);
        tag.putInt("nivel", nivel);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        dano = tag.getFloat("dano");
        nivel = tag.getInt("nivel");
    }

    @Override
    public boolean isOnFire() {
        return false;
    }
}
