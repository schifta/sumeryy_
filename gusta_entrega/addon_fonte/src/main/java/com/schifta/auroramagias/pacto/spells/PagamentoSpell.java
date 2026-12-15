package com.schifta.auroramagias.pacto.spells;

import com.schifta.auroramagias.PactoConfig;
import com.schifta.auroramagias.pacto.PactoDamage;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.joml.Vector3f;

import java.util.List;
import java.util.Optional;

/** Pagamento: troca um pouco de vida por mana (e enche a Dívida). Não gasta mana. */
public class PagamentoSpell extends PactoSpell {
    private static final DustParticleOptions SANGUE = new DustParticleOptions(new Vector3f(0.55f, 0.05f, 0.1f), 1.0f);

    public PagamentoSpell() {
        super("pagamento", 20, 0, 0, 1, 0);
    }

    public static float custoVida() {
        return 0.20f;
    }

    public static float ganhoMana(int nivel) {
        return 0.25f + 0.05f * (nivel - 1); // 25% -> 45% da mana máxima
    }

    @Override
    protected ModConfigSpec.IntValue divida() {
        return PactoConfig.DIVIDA_PAGAMENTO;
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(SoundEvents.SOUL_ESCAPE.value());
    }

    @Override
    public AnimationHolder getCastStartAnimation() {
        return SpellAnimations.SELF_CAST_ANIMATION;
    }

    @Override
    public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData data) {
        float custo = entity.getMaxHealth() * custoVida();
        if (entity.getHealth() <= custo + 1) {
            if (entity instanceof ServerPlayer sp) {
                sp.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("ui.aurora_magias.pagamento_sem_vida").withStyle(ChatFormatting.RED)));
            }
            return false;
        }
        return true;
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData data) {
        if (level instanceof ServerLevel sl) {
            float custo = caster.getMaxHealth() * custoVida();
            caster.invulnerableTime = 0;
            caster.hurt(PactoDamage.de(sl, null, null), custo);
            float max = (float) caster.getAttributeValue(AttributeRegistry.MAX_MANA);
            data.addMana(max * ganhoMana(spellLevel));
            if (caster instanceof ServerPlayer sp) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new io.redspace.ironsspellbooks.network.SyncManaPacket(data));
            sl.sendParticles(SANGUE, caster.getX(), caster.getY() + 1, caster.getZ(), 30, 0.4, 0.6, 0.4, 0.02);
            sl.sendParticles(ParticleTypes.SOUL, caster.getX(), caster.getY() + 1, caster.getZ(), 10, 0.3, 0.5, 0.3, 0.03);
            somaDivida(caster);
        }
        super.onCast(level, spellLevel, caster, source, data);
    }

    @Override
    protected List<MutableComponent> info(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.aurora_magias.custo_vida", Math.round(custoVida() * 100)),
                Component.translatable("ui.aurora_magias.ganho_mana", Math.round(ganhoMana(spellLevel) * 100)));
    }
}
