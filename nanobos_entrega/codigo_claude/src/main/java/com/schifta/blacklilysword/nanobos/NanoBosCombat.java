package com.schifta.blacklilysword.nanobos;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Combate do NanoBo's (servidor): qual forma bate em cada golpe, efeito de cada forma, emperrar, defesa,
 * resistência do mecha e limpeza quando o jogador sai/morre/joga os punhos fora.
 *
 * Qual golpe do combo é: lê o contador do Better Combat (PlayerAttackProperties.getComboCount, por reflexão)
 * para bater junto com a animação; se não achar, usa um contador próprio.
 */
@EventBusSubscriber(modid = NanoBosRegistry.MOD_ID)
public final class NanoBosCombat {
    private NanoBosCombat() {
    }

    static final class Data {
        long lastHit = -1000;
        long countedAt = -1;
        int step;          // golpe que está batendo agora
        int ownCounter;    // contador próprio (sem Better Combat)
        long jamUntil;
    }

    private static final Map<UUID, Data> DATA = new HashMap<>();
    private static boolean inAoe;
    private static Method bcCombo;
    private static boolean bcChecked;

    private static Data data(Player p) {
        return DATA.computeIfAbsent(p.getUUID(), k -> new Data());
    }

    public static boolean isJammed(Player p) {
        Data d = DATA.get(p.getUUID());
        return d != null && p.level().getGameTime() < d.jamUntil;
    }

    public static long lastHit(Player p) {
        Data d = DATA.get(p.getUUID());
        return d == null ? -1000 : Math.max(d.lastHit, d.jamUntil);
    }

    public static void resetCombo(Player p) {
        Data d = DATA.get(p.getUUID());
        if (d != null) d.ownCounter = 0;
    }

    private static Integer bcComboCount(Player p) {
        if (!bcChecked) {
            bcChecked = true;
            try {
                bcCombo = p.getClass().getMethod("getComboCount");
            } catch (Exception ignored) {
                bcCombo = null;
            }
        }
        if (bcCombo == null) return null;
        try {
            return (Integer) bcCombo.invoke(p);
        } catch (Exception e) {
            return null;
        }
    }

    // ---------------------------------------------------------------- golpe
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        Player p = event.getEntity();
        if (p.level().isClientSide) return;
        ItemStack stack = p.getMainHandItem();
        boolean bracelet = stack.getItem() instanceof NanoBosItem;
        boolean mecha = stack.getItem() instanceof NanoBosMechaItem;
        if (!bracelet && !mecha) return;
        Data d = data(p);
        long now = p.level().getGameTime();
        if (isJammed(p)) {
            event.setCanceled(true);
            return;
        }
        if (d.countedAt == now) return;            // mesmo golpe acertando outro alvo
        d.countedAt = now;
        d.lastHit = now;
        int steps = mecha ? NanoForm.MECHA_STEPS : NanoForm.COMBO.length;
        Integer bc = bcComboCount(p);
        int raw = bc != null ? bc + (int) NanoBosCfg.get("nanobos.bc_offset") : d.ownCounter++;
        d.step = Math.floorMod(raw, steps);
        if (bracelet) {
            // 0,5% (config) de emperrar: o golpe falha, trava ~1 s e o jogador dá uns tapas no bracelete.
            if (p.getRandom().nextDouble() < NanoBosCfg.get("nanobos.jam_chance")) {
                event.setCanceled(true);
                d.jamUntil = now + NanoBosCfg.ticks("nanobos.jam_seconds");
                NanoBosItem.setForm(stack, NanoForm.EMPERRADO, now);
                NanoBosNetwork.sendAnim(p, NanoBosAnims.EMPERROU);
                p.level().playSound(null, p.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 0.8f, 1.6f);
                if (p.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.SMOKE, p.getX(), p.getY() + 1.2, p.getZ(), 10, 0.3, 0.2, 0.3, 0.02);
                }
                return;
            }
            NanoBosItem.setForm(stack, NanoForm.COMBO[d.step], now);
        }
    }

    @SubscribeEvent
    public static void onIncoming(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        // Mecha aguenta muito mais.
        if (victim instanceof Player vp && NanoBosMecha.isActive(vp)) {
            double r = NanoBosCfg.lvl("nanobos.mecha_resist", NanoBosMecha.level(vp));
            event.setAmount((float) (event.getAmount() * (1.0 - Math.max(0, Math.min(0.95, r)))));
        }
        if (inAoe) return;
        Entity src = event.getSource().getEntity();
        if (!(src instanceof Player p) || event.getSource().getDirectEntity() != p || p.level().isClientSide) return;
        ItemStack stack = p.getMainHandItem();
        Data d = DATA.get(p.getUUID());
        if (d == null || d.countedAt != p.level().getGameTime()) return;
        if (stack.getItem() instanceof NanoBosItem) braceletHit(p, victim, d.step, event.getAmount());
        else if (stack.getItem() instanceof NanoBosMechaItem) mechaHit(p, victim, d.step, event.getAmount());
    }

    private static void braceletHit(Player p, LivingEntity target, int step, float amount) {
        int form = NanoForm.COMBO[step];
        switch (form) {
            case NanoForm.ESCUDO -> {
                double k = NanoBosCfg.get("nanobos.knock_shield") * (step == 2 ? 1.6 : 1.0);
                push(p, target, k);
                int t = NanoBosCfg.ticks("nanobos.shield_resist_s");
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, step == 2 ? t : t / 2, 0, false, false, true));
                sound(p, SoundEvents.SHIELD_BLOCK, 0.9f);
            }
            case NanoForm.CHAVE -> sound(p, SoundEvents.ANVIL_LAND, 1.8f);
            case NanoForm.PISTAO -> {
                push(p, target, NanoBosCfg.get("nanobos.knock_pistao"));
                sound(p, SoundEvents.PISTON_EXTEND, 1.2f);
            }
            case NanoForm.BLOCO -> {
                aoe(p, target, NanoBosCfg.get("nanobos.bloco_radius"), amount * (float) NanoBosCfg.get("nanobos.bloco_ratio"));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1));
                sound(p, SoundEvents.ANVIL_LAND, 0.6f);
            }
            default -> {
            }
        }
    }

    private static void mechaHit(Player p, LivingEntity target, int step, float amount) {
        switch (step) {
            case NanoForm.MECHA_ESCUDO -> {
                push(p, target, NanoBosCfg.get("nanobos.knock_pistao"));
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, NanoBosCfg.ticks("nanobos.shield_resist_s"), 1, false, false, true));
                sound(p, SoundEvents.SHIELD_BLOCK, 0.6f);
            }
            case NanoForm.MECHA_DUPLO -> {
                aoe(p, target, NanoBosCfg.get("nanobos.mecha_radius"), amount * 0.6f);
                push(p, target, 1.0);
                sound(p, SoundEvents.GENERIC_EXPLODE.value(), 1.4f);
            }
            default -> sound(p, SoundEvents.IRON_GOLEM_ATTACK, 0.8f);
        }
    }

    private static void push(Player p, LivingEntity target, double strength) {
        if (strength <= 0) return;
        target.knockback(strength, Math.sin(Math.toRadians(p.getYRot())), -Math.cos(Math.toRadians(p.getYRot())));
        target.hurtMarked = true;
    }

    private static void aoe(Player p, LivingEntity main, double radius, float dmg) {
        if (radius <= 0 || dmg <= 0) return;
        inAoe = true;
        try {
            for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, main.getBoundingBox().inflate(radius))) {
                if (e == p || e == main || e instanceof Player || !e.isAlive()) continue;
                if (e instanceof OwnableEntity o && o.getOwnerUUID() != null) continue;
                e.hurt(p.damageSources().playerAttack(p), dmg);
            }
        } finally {
            inAoe = false;
        }
        if (p.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.EXPLOSION, main.getX(), main.getY() + 0.3, main.getZ(), 1, 0, 0, 0, 0);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, main.getX(), main.getY() + 0.5, main.getZ(), 20, radius * 0.4, 0.2, radius * 0.4, 0.1);
        }
    }

    private static void sound(Player p, net.minecraft.sounds.SoundEvent s, float pitch) {
        p.level().playSound(null, p.blockPosition(), s, SoundSource.PLAYERS, 0.8f, pitch);
    }

    // ---------------------------------------------------------------- defesa (segurar botão direito)
    @SubscribeEvent
    public static void onShield(LivingShieldBlockEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;
        ItemStack using = p.getUseItem();
        double red;
        if (using.getItem() instanceof NanoBosItem) red = NanoBosCfg.lvl("nanobos.block_reduction", NanoBosItem.getLevel(using));
        else if (using.getItem() instanceof NanoBosMechaItem) red = NanoBosCfg.get("nanobos.mecha_block_reduction");
        else return;
        event.setBlockedDamage((float) (event.getOriginalBlockedDamage() * Math.max(0, Math.min(1, red))));
    }

    // ---------------------------------------------------------------- mecha: tique e limpeza
    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer sp) NanoBosMecha.tick(sp);
    }

    @SubscribeEvent
    public static void onTrack(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof Player target && event.getEntity() instanceof ServerPlayer viewer) {
            NanoBosMecha.State s = NanoBosMecha.state(target);
            if (s != null) NanoBosNetwork.sendMechaTo(viewer, target, s.start(), s.end(), s.done(), s.grow());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) NanoBosMecha.stop(sp);
        DATA.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && NanoBosMecha.isActive(sp)) NanoBosMecha.stop(sp);
    }

    @SubscribeEvent
    public static void onToss(ItemTossEvent event) {
        ItemEntity ie = event.getEntity();
        if (ie.getItem().getItem() instanceof NanoBosMechaItem) {
            ie.setItem(NanoBosMecha.unpack(ie.getItem()));
            if (event.getPlayer() instanceof ServerPlayer sp && NanoBosMecha.isActive(sp)) NanoBosMecha.stop(sp);
        }
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        for (ItemEntity ie : event.getDrops()) {
            if (ie.getItem().getItem() instanceof NanoBosMechaItem) ie.setItem(NanoBosMecha.unpack(ie.getItem()));
        }
    }
}
