package com.schifta.blacklilysword.sombra;

import com.schifta.blacklilysword.BlackLilySwordMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Sombra do Schifta (efeito Protegido). Tudo registrado aqui; uma linha na classe do mod. */
public final class SombraRegistry {

    private SombraRegistry() {
    }

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, BlackLilySwordMod.MOD_ID);

    /** A sombra que aparece por 1-2 tiques e bloqueia o golpe. Só visual, não é salva no mundo. */
    public static final DeferredHolder<EntityType<?>, EntityType<SombraEntity>> SOMBRA = ENTITIES.register("sombra_schifta",
            () -> EntityType.Builder.<SombraEntity>of(SombraEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F)
                    .noSave()
                    .noSummon()
                    .fireImmune()
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .build("sombra_schifta"));

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
    }
}
