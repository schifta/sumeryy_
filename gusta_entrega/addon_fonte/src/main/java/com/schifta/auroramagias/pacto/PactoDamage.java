package com.schifta.auroramagias.pacto;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/** Fontes de dano do Pacto fora das magias (Chama das Almas, fogo espiritual, cobrança do livro). */
public final class PactoDamage {
    private PactoDamage() {
    }

    public static DamageSource de(ServerLevel level, @Nullable Entity direto, @Nullable Entity dono) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(PactoRegistry.PACTO_MAGIC), direto, dono);
    }

    public static DamageSource semDono(ServerLevel level) {
        return de(level, null, null);
    }
}
