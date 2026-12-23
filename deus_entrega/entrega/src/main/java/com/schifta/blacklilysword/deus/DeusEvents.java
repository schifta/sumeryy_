package com.schifta.blacklilysword.deus;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.*;

/** Lado do servidor do kit do Deus: ações com atraso, marcas da bengala, dano ajustável e o relógio no colete. */
@EventBusSubscriber(modid = DeusRegistry.MOD_ID)
public final class DeusEvents {
    private DeusEvents() {
    }

    // ---------------- ações com atraso (sincronizadas com as animações) ----------------
    private record Pending(UUID player, long due, Runnable action) {
    }

    private static final List<Pending> PENDING = new ArrayList<>();
    private static long serverTick;

    public static void schedule(ServerPlayer player, int delay, Runnable action) {
        PENDING.add(new Pending(player.getUUID(), serverTick + delay, action));
    }

    // ---------------- dano direto (sem passar pela troca de dano da bengala) ----------------
    private static final ThreadLocal<Boolean> BYPASS = ThreadLocal.withInitial(() -> false);

    public static void bypass(Runnable r) {
        boolean old = BYPASS.get();
        BYPASS.set(true);
        try {
            r.run();
        } finally {
            BYPASS.set(old);
        }
    }

    // ---------------- marcas da bengala ----------------
    private static final Map<UUID, LinkedHashSet<UUID>> MARKS = new HashMap<>();
    private static final Map<UUID, Vec3> LAST_POS = new HashMap<>();
    private static final Map<UUID, ResourceKey<Level>> LAST_DIM = new HashMap<>();
    private static final double TELEPORT_JUMP = 10.0;

    static void toggleMark(ServerPlayer owner, ServerPlayer target) {
        Set<UUID> set = MARKS.computeIfAbsent(owner.getUUID(), k -> new LinkedHashSet<>());
        boolean added = set.add(target.getUUID());
        if (!added) set.remove(target.getUUID());
        owner.displayClientMessage(Component.translatable(added ? "deus.blacklilysword.marcado" : "deus.blacklilysword.desmarcado",
                target.getDisplayName(), set.size()).withStyle(added ? ChatFormatting.GOLD : ChatFormatting.GRAY), true);
        owner.serverLevel().playSound(null, target.blockPosition(), added ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.AMETHYST_BLOCK_BREAK,
                SoundSource.PLAYERS, 1.0F, added ? 1.5F : 0.8F);
        owner.serverLevel().sendParticles(owner, ParticleTypes.END_ROD, true, target.getX(), target.getY() + 1, target.getZ(),
                20, 0.4, 0.8, 0.4, 0.02);
    }

    static void clearMarks(ServerPlayer owner) {
        Set<UUID> set = MARKS.remove(owner.getUUID());
        int n = set == null ? 0 : set.size();
        owner.displayClientMessage(Component.translatable("deus.blacklilysword.desmarcou_todos", n).withStyle(ChatFormatting.GRAY), true);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        if (sp.isNoGravity() && !TimeZones.isFrozen(sp)) sp.setNoGravity(false);
        UUID id = sp.getUUID();
        Vec3 pos = sp.position();
        ResourceKey<Level> dim = sp.level().dimension();
        Vec3 last = LAST_POS.put(id, pos);
        ResourceKey<Level> lastDim = LAST_DIM.put(id, dim);
        Set<UUID> marks = MARKS.get(id);
        if (marks == null || marks.isEmpty()) return;
        if (last != null && (dim != lastDim || last.distanceToSqr(pos) > TELEPORT_JUMP * TELEPORT_JUMP)) {
            bringMarked(sp, marks);
        }
        if (sp.tickCount % 10 == 0) showMarks(sp, marks);
    }

    private static void bringMarked(ServerPlayer owner, Set<UUID> marks) {
        MinecraftServer server = owner.getServer();
        if (server == null) return;
        ServerLevel to = owner.serverLevel();
        int i = 0, n = marks.size();
        for (UUID u : marks) {
            ServerPlayer t = server.getPlayerList().getPlayer(u);
            if (t == null || !t.isAlive() || t == owner) continue;
            double a = (Math.PI * 2 * i++) / Math.max(1, n);
            double x = owner.getX() + Math.cos(a) * 1.5, z = owner.getZ() + Math.sin(a) * 1.5;
            t.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL, t.getX(), t.getY() + 1, t.getZ(), 30, 0.3, 0.8, 0.3, 0.05);
            t.teleportTo(to, x, owner.getY(), z, t.getYRot(), t.getXRot());
            to.sendParticles(ParticleTypes.END_ROD, x, owner.getY() + 1, z, 25, 0.3, 0.8, 0.3, 0.03);
            LAST_POS.put(u, t.position());
            LAST_DIM.put(u, to.dimension());
        }
        to.playSound(null, owner.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    private static void showMarks(ServerPlayer owner, Set<UUID> marks) {
        MinecraftServer server = owner.getServer();
        if (server == null) return;
        for (UUID u : marks) {
            ServerPlayer t = server.getPlayerList().getPlayer(u);
            if (t == null || t.level() != owner.level()) continue;
            owner.serverLevel().sendParticles(owner, ParticleTypes.END_ROD, true, t.getX(), t.getY() + t.getBbHeight() + 0.5, t.getZ(),
                    2, 0.15, 0.1, 0.15, 0.0);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        // Renascer não é teleporte: não leva os marcados.
        LAST_POS.put(event.getEntity().getUUID(), event.getEntity().position());
        LAST_DIM.put(event.getEntity().getUUID(), event.getEntity().level().dimension());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        // Conserta quem ficou "voando" pela versão antiga do Parar o Tempo (NoGravity salvo no jogador).
        event.getEntity().setNoGravity(false);
    }

    @SubscribeEvent
    public static void onServerStopping(net.neoforged.neoforge.event.server.ServerStoppingEvent event) {
        TimeZones.releaseAll(event.getServer());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        TimeZones.releasePlayer(event.getEntity());
        UUID id = event.getEntity().getUUID();
        LAST_POS.remove(id);
        LAST_DIM.remove(id);
    }

    // ---------------- dano ajustável da bengala ----------------
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (BYPASS.get()) return;
        DamageSource src = event.getSource();
        // Quem está com o tempo parado não ataca.
        if (src.getEntity() instanceof LivingEntity att && TimeZones.isFrozen(att)) {
            event.setCanceled(true);
            return;
        }
        if (!(src.getEntity() instanceof Player p) || src.getDirectEntity() != p) return;
        if (src.is(DamageTypeTags.IS_PROJECTILE) || src.is(DamageTypeTags.IS_EXPLOSION)) return;
        ItemStack held = p.getMainHandItem();
        if (!(held.getItem() instanceof BengalaItem)) return;
        if (!DeusSettings.isGod(p)) {
            event.setCanceled(true);
            return;
        }
        float dmg = DeusSettings.damage(held);
        if (dmg <= 0) {
            event.setCanceled(true);
            return;
        }
        if (DeusSettings.magic(held)) {
            event.setCanceled(true);
            LivingEntity target = event.getEntity();
            DamageSource magic = p.damageSources().indirectMagic(p, p);
            bypass(() -> target.hurt(magic, dmg));
        } else {
            event.setAmount(dmg);
        }
    }

    // ---------------- tique do servidor ----------------
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        serverTick++;
        MinecraftServer server = event.getServer();
        if (!PENDING.isEmpty()) {
            List<Pending> due = new ArrayList<>();
            PENDING.removeIf(p -> {
                if (p.due() > serverTick) return false;
                due.add(p);
                return true;
            });
            for (Pending p : due) {
                ServerPlayer sp = server.getPlayerList().getPlayer(p.player());
                if (sp != null && sp.isAlive()) p.action().run();
            }
        }
        TimeZones.tick(server);
        if (serverTick % 20 == 0) {
            for (ServerLevel level : server.getAllLevels()) {
                List<Integer> ids = new ArrayList<>();
                for (ServerPlayer sp : level.players()) {
                    if (carriesClock(sp)) ids.add(sp.getId());
                }
                DeusNetwork.sendCarriers(level, ids);
            }
        }
    }

    public static boolean carriesClock(Player p) {
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof RelogioItem) return true;
        for (ItemStack s : p.getInventory().offhand) if (s.getItem() instanceof RelogioItem) return true;
        return false;
    }

    static boolean isEntityGone(Entity e) {
        return e == null || e.isRemoved();
    }
}
