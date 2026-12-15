package com.schifta.auroramagias.pacto.spells;

import com.schifta.auroramagias.AuroraMagias;
import com.schifta.auroramagias.gusta.Divida;
import com.schifta.auroramagias.pacto.PactoRegistry;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.List;

/**
 * Base das magias do Pacto: escola, nível máximo 5 (= nível do grimório), sem pergaminho nem loot,
 * e a Dívida que cada magia acrescenta.
 */
public abstract class PactoSpell extends AbstractSpell {
    private final ResourceLocation id;
    private final DefaultConfig config;

    protected PactoSpell(String name, double cooldownSeconds, int baseMana, int manaPerLevel, int basePower, int powerPerLevel) {
        this.id = AuroraMagias.id(name);
        this.config = new DefaultConfig()
                .setMinRarity(SpellRarity.COMMON)
                .setSchoolResource(PactoRegistry.PACTO_RESOURCE)
                .setMaxLevel(5)
                .setCooldownSeconds(cooldownSeconds)
                .setAllowCrafting(false)
                .build();
        this.baseManaCost = baseMana;
        this.manaCostPerLevel = manaPerLevel;
        this.baseSpellPower = basePower;
        this.spellPowerPerLevel = powerPerLevel;
        this.castTime = 0;
    }

    @Override
    public ResourceLocation getSpellResource() {
        return id;
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return config;
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    @Override
    public boolean allowLooting() {
        return false;
    }

    /** Quanto de Dívida a magia soma (null = nada). */
    protected ModConfigSpec.IntValue divida() {
        return null;
    }

    protected void somaDivida(LivingEntity caster) {
        ModConfigSpec.IntValue d = divida();
        if (d != null && caster instanceof Player p) Divida.add(p, d.get());
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        List<MutableComponent> out = new ArrayList<>(info(spellLevel, caster));
        ModConfigSpec.IntValue d = divida();
        if (d != null && d.get() > 0) {
            out.add(Component.translatable("ui.aurora_magias.divida", d.get()));
        }
        return out;
    }

    protected List<MutableComponent> info(int spellLevel, LivingEntity caster) {
        return List.of();
    }

    protected static String fmt(double v) {
        return v == Math.floor(v) ? String.valueOf((int) v) : String.format(java.util.Locale.ROOT, "%.1f", v);
    }
}
