package com.schifta.blacklilysword.sombra;

import com.schifta.blacklilysword.config.WeaponConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/**
 * A sombra em si: fica parada onde nasceu, olhando para o atacante, e some sozinha depois de
 * "sombra.ticks" tiques. Não tem física, não é atingível e não é salva.
 */
public class SombraEntity extends Entity {

    private int life;

    public SombraEntity(EntityType<? extends SombraEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && ++life > (int) WeaponConfig.get("sombra.ticks")) {
            discard();
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 64 * 64;
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
    }
}
