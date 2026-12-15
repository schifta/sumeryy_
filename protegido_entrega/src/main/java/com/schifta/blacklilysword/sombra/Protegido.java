package com.schifta.blacklilysword.sombra;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.schifta.blacklilysword.BlackLilySwordMod;
import com.schifta.blacklilysword.config.WeaponConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.Collection;

/**
 * "Protegido": marca escondida (sem ícone) que um admin dá com /protegido.
 * Quando o jogador marcado levaria um golpe FATAL vindo de um mob ou jogador, o golpe é anulado,
 * a sombra do Schifta aparece por um instante entre ele e o atacante, e a marca some (1 uso).
 *
 *   /protegido <jogadores>             protege até ser usado
 *   /protegido <jogadores> <segundos>  protege até ser usado ou o tempo acabar
 *   /protegido remover <jogadores>     tira a proteção
 */
@EventBusSubscriber(modid = BlackLilySwordMod.MOD_ID)
public final class Protegido {

    private Protegido() {
    }

    /** Guardado nos dados do jogador: tempo de jogo em que a proteção acaba (Long.MAX_VALUE = até usar). */
    private static final String TAG = "blacklilysword_protegido_ate";

    // ------------------------------------------------------------------ comando

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("protegido")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("remover")
                        .then(Commands.argument("jogadores", EntityArgument.players())
                                .executes(c -> remove(c.getSource(), EntityArgument.getPlayers(c, "jogadores")))))
                .then(Commands.argument("jogadores", EntityArgument.players())
                        .executes(c -> give(c, -1))
                        .then(Commands.argument("segundos", IntegerArgumentType.integer(1, 7 * 24 * 3600))
                                .executes(c -> give(c, IntegerArgumentType.getInteger(c, "segundos"))))));
    }

    private static int give(CommandContext<CommandSourceStack> c, int seconds) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(c, "jogadores");
        for (ServerPlayer p : players) {
            long until = seconds < 0 ? Long.MAX_VALUE : p.level().getGameTime() + seconds * 20L;
            p.getPersistentData().putLong(TAG, until);
        }
        String quanto = seconds < 0 ? "até ser usado" : "por " + seconds + " s ou até ser usado";
        // Só quem deu o comando vê a mensagem (o protegido não fica sabendo).
        c.getSource().sendSuccess(() -> Component.literal("Protegido " + quanto + ": " + names(players)), false);
        return players.size();
    }

    private static int remove(CommandSourceStack src, Collection<ServerPlayer> players) {
        for (ServerPlayer p : players) p.getPersistentData().remove(TAG);
        src.sendSuccess(() -> Component.literal("Proteção removida: " + names(players)), false);
        return players.size();
    }

    private static String names(Collection<ServerPlayer> players) {
        StringBuilder sb = new StringBuilder();
        for (ServerPlayer p : players) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(p.getGameProfile().getName());
        }
        return sb.toString();
    }

    /** Pode ser usado por outras partes do mod (ex.: um boss, um evento). */
    public static boolean isProtected(Player p) {
        long until = p.getPersistentData().getLong(TAG);
        if (until == 0L) return false;
        if (p.level().getGameTime() > until) {
            p.getPersistentData().remove(TAG);
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------------ o bloqueio

    /**
     * Pre = último momento antes da vida cair, já com armadura, encantamentos e efeitos descontados.
     * LOWEST para enxergar o valor final depois dos outros mods.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // A absorção (corações amarelos) só é descontada DEPOIS deste evento, então entra na conta aqui.
        if (event.getNewDamage() < player.getHealth() + player.getAbsorptionAmount()) return; // não é fatal
        DamageSource src = event.getSource();
        Entity attacker = src.getEntity();
        if (!(attacker instanceof LivingEntity) || attacker == player) return; // só mob ou jogador
        if (!isProtected(player)) return;

        event.setNewDamage(0.0F);
        player.getPersistentData().remove(TAG);                     // 1 uso
        spawnShadow((ServerLevel) player.level(), player, src.getDirectEntity() != null ? src.getDirectEntity() : attacker);
    }

    private static void spawnShadow(ServerLevel level, ServerPlayer player, Entity from) {
        Vec3 p = player.position();
        Vec3 d = new Vec3(from.getX() - p.x, 0, from.getZ() - p.z);
        if (d.lengthSqr() < 1.0E-4) d = player.getLookAngle().multiply(1, 0, 1);
        d = d.normalize();
        Vec3 at = p.add(d.scale(WeaponConfig.get("sombra.distance")));
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F;

        SombraEntity s = new SombraEntity(SombraRegistry.SOMBRA.get(), level);
        s.moveTo(at.x, at.y, at.z, yaw, 0.0F);
        s.setYHeadRot(yaw);
        level.addFreshEntity(s);

        if (WeaponConfig.get("sombra.effects") > 0) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 1.0, at.z, 8, 0.25, 0.5, 0.25, 0.01);
            level.sendParticles(ParticleTypes.SMOKE, at.x, at.y + 1.0, at.z, 14, 0.3, 0.6, 0.3, 0.02);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.35F, 0.6F);
        }
    }
}
