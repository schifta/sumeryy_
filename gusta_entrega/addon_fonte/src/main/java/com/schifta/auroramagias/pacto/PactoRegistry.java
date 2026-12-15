package com.schifta.auroramagias.pacto;

import com.mojang.serialization.Codec;
import com.schifta.auroramagias.AuroraMagias;
import com.schifta.auroramagias.pacto.entity.ChamaAlmaProjectile;
import com.schifta.auroramagias.pacto.entity.VelaVotivaProjectile;
import com.schifta.auroramagias.pacto.spells.*;
import io.redspace.ironsspellbooks.api.attribute.MagicPercentAttribute;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/** Tudo o que a escola Pacto registra. */
public final class PactoRegistry {
    private PactoRegistry() {
    }

    public static final ResourceLocation PACTO_RESOURCE = AuroraMagias.id("pacto");
    public static final ResourceKey<DamageType> PACTO_MAGIC = ResourceKey.create(Registries.DAMAGE_TYPE, AuroraMagias.id("pacto_magic"));
    public static final TagKey<Item> PACTO_FOCUS = TagKey.create(Registries.ITEM, AuroraMagias.id("pacto_focus"));
    /** Cor da escola (azul do fogo das almas). */
    public static final int COR = 0x4C9BFF;

    // ---------------------------------------------------------------- atributos
    private static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, AuroraMagias.MODID);
    public static final DeferredHolder<Attribute, Attribute> PACTO_SPELL_POWER = ATTRIBUTES.register("pacto_spell_power",
            () -> new MagicPercentAttribute("attribute.aurora_magias.pacto_spell_power", 1.0D, -100, 100).setSyncable(true));
    public static final DeferredHolder<Attribute, Attribute> PACTO_MAGIC_RESIST = ATTRIBUTES.register("pacto_magic_resist",
            () -> new MagicPercentAttribute("attribute.aurora_magias.pacto_magic_resist", 1.0D, -100, 100).setSyncable(true));

    // ---------------------------------------------------------------- escola
    private static final DeferredRegister<SchoolType> SCHOOLS = DeferredRegister.create(SchoolRegistry.SCHOOL_REGISTRY_KEY, AuroraMagias.MODID);
    public static final Supplier<SchoolType> PACTO = SCHOOLS.register("pacto", () -> new SchoolType(
            PACTO_RESOURCE,
            PACTO_FOCUS,
            Component.translatable("school.aurora_magias.pacto").withStyle(Style.EMPTY.withColor(COR)),
            PACTO_SPELL_POWER,
            PACTO_MAGIC_RESIST,
            SoundEvents.SOUL_ESCAPE,
            PACTO_MAGIC,
            false,   // não precisa aprender
            false)); // não aparece em loot

    // ---------------------------------------------------------------- magias
    private static final DeferredRegister<AbstractSpell> SPELLS = DeferredRegister.create(SpellRegistry.SPELL_REGISTRY_KEY, AuroraMagias.MODID);
    public static final Supplier<AbstractSpell> CORRENTES = SPELLS.register("correntes_do_pacto", CorrentesDoPactoSpell::new);
    public static final Supplier<AbstractSpell> ESCUDO = SPELLS.register("escudo_runico", EscudoRunicoSpell::new);
    public static final Supplier<AbstractSpell> VELA = SPELLS.register("vela_votiva", VelaVotivaSpell::new);
    public static final Supplier<AbstractSpell> PAGAMENTO = SPELLS.register("pagamento", PagamentoSpell::new);
    public static final Supplier<AbstractSpell> BRACO = SPELLS.register("braco_do_outro_lado", BracoDoOutroLadoSpell::new);
    public static final Supplier<AbstractSpell> PASSO = SPELLS.register("passo_pelo_veu", PassoPeloVeuSpell::new);
    public static final Supplier<AbstractSpell> OLHO = SPELLS.register("olho_do_veu", OlhoDoVeuSpell::new);
    public static final Supplier<AbstractSpell> COBRANCA = SPELLS.register("cobranca", CobrancaSpell::new);
    public static final Supplier<AbstractSpell> ABERTURA = SPELLS.register("abertura_do_veu", AberturaDoVeuSpell::new);

    // ---------------------------------------------------------------- efeitos
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, AuroraMagias.MODID);
    public static final DeferredHolder<MobEffect, MobEffect> FOGO_ESPIRITUAL = EFFECTS.register("fogo_espiritual", FogoEspiritualEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> MARCA_COBRANCA = EFFECTS.register("marca_cobranca", MarcaEffect::new);

    // ---------------------------------------------------------------- entidades
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, AuroraMagias.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<ChamaAlmaProjectile>> CHAMA_ALMA = ENTITIES.register("chama_alma",
            () -> EntityType.Builder.<ChamaAlmaProjectile>of(ChamaAlmaProjectile::new, MobCategory.MISC)
                    .sized(0.35f, 0.35f).clientTrackingRange(8).updateInterval(1).build("chama_alma"));
    public static final DeferredHolder<EntityType<?>, EntityType<VelaVotivaProjectile>> VELA_VOTIVA = ENTITIES.register("vela_votiva",
            () -> EntityType.Builder.<VelaVotivaProjectile>of(VelaVotivaProjectile::new, MobCategory.MISC)
                    .sized(0.3f, 0.5f).clientTrackingRange(8).updateInterval(1).build("vela_votiva"));

    // ---------------------------------------------------------------- dados no jogador
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, AuroraMagias.MODID);
    /** Dívida do pacto, 0 a 100. */
    public static final Supplier<AttachmentType<Float>> DIVIDA = ATTACHMENTS.register("divida",
            () -> AttachmentType.builder(() -> 0f).serialize(Codec.FLOAT).build());

    public static void register(IEventBus modBus) {
        ATTRIBUTES.register(modBus);
        SCHOOLS.register(modBus);
        SPELLS.register(modBus);
        EFFECTS.register(modBus);
        ENTITIES.register(modBus);
        ATTACHMENTS.register(modBus);
        modBus.addListener(PactoRegistry::addAttributes);
    }

    private static void addAttributes(EntityAttributeModificationEvent e) {
        e.getTypes().forEach(type -> {
            for (Holder<Attribute> a : new Holder[]{PACTO_SPELL_POWER, PACTO_MAGIC_RESIST}) {
                if (!e.has(type, a)) e.add(type, a);
            }
        });
    }

    public static SchoolType school() {
        return PACTO.get();
    }
}
