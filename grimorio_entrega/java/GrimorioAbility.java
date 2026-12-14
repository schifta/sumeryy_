package com.schifta.blacklilysword.grimorio;

import com.schifta.blacklilysword.capy.CapyCompat;
import com.schifta.blacklilysword.config.WeaponConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Habilidades do Grimório dos Dois Céus. Os disparos são simulados no servidor (sem entidade): andam um pouco por
 * tique, soltam partículas e acertam quem cruzam.
 *  - Engrenagem Lunar: meia-lua de prata em linha reta; dano mágico + Lentidão; acerto dá Carga Celestial.
 *  - Bola de fogo (Normal): o Sol lança uma bolinha de fogo junto com a engrenagem, as duas mais fracas.
 *  - Corte de Chamas (Solar): parede vertical de fogo que avança e atravessa os inimigos.
 *  - Supremas (Carga Celestial cheia): Explosão de Criação (Solar), Bênção da Lua Nova (Lunar), as duas pela metade (Normal).
 */
public final class GrimorioAbility {

    private GrimorioAbility() {
    }

    enum Kind { GEAR, BOLT, SLASH }

    static final class Shot {
        final ServerLevel level;
        final UUID owner;
        final Kind kind;
        Vec3 pos;
        Vec3 dir;
        boolean boomerang;
        boolean returning;
        final double speed;
        int life;
        final float damage;
        final double slowTicks;
        final int slowLevel;
        final int fireSecs;
        final Set<Integer> hit = new HashSet<>();

        Shot(ServerLevel level, UUID owner, Kind kind, Vec3 pos, Vec3 dir, double speed, int life, float damage,
             double slowTicks, int slowLevel, int fireSecs) {
            this.level = level;
            this.owner = owner;
            this.kind = kind;
            this.pos = pos;
            this.dir = dir;
            this.speed = speed;
            this.life = life;
            this.damage = damage;
            this.slowTicks = slowTicks;
            this.slowLevel = slowLevel;
            this.fireSecs = fireSecs;
        }
    }

    static final List<Shot> SHOTS = new ArrayList<>();
    static final Map<UUID, Long> NEXT_CAST = new HashMap<>();

    static final DustParticleOptions SILVER = new DustParticleOptions(new Vector3f(0.82F, 0.88F, 1.0F), 1.2F);
    static final DustParticleOptions CYAN = new DustParticleOptions(new Vector3f(0.47F, 0.88F, 1.0F), 0.9F);
    static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1.0F, 0.72F, 0.2F), 1.4F);

    public static boolean holds(Player p) {
        return p.getMainHandItem().getItem() instanceof GrimorioItem;
    }

    // ------------------------------------------------------------------ clique esquerdo
    public static void cast(ServerPlayer sp, boolean ultimate) {
        ItemStack stack = sp.getMainHandItem();
        if (!(stack.getItem() instanceof GrimorioItem)) return;
        ServerLevel level = sp.serverLevel();
        long now = level.getGameTime();
        int lvl = GrimorioItem.getLevel(stack);
        int mode = GrimorioItem.mode(stack);
        if (ultimate) {
            if (GrimorioItem.charge(stack) < 100) {
                sp.displayClientMessage(Component.translatable("message.blacklilysword.grimorio_not_full", GrimorioItem.charge(stack))
                        .withStyle(ChatFormatting.GRAY), true);
                return;
            }
            GrimorioItem.setCharge(stack, 0);
            if (mode == GrimorioItem.SOLAR) blast(sp, lvl, 1.0);
            else if (mode == GrimorioItem.LUNAR) blessing(sp, 1.0);
            else startEclipse(sp);
            NEXT_CAST.put(sp.getUUID(), now + 10);
            return;
        }
        Long next = NEXT_CAST.get(sp.getUUID());
        if (next != null && now < next) return;
        NEXT_CAST.put(sp.getUUID(), now + Math.max(2, WeaponConfig.lvlTicks("grimorio.cast_cd", lvl)));

        Vec3 look = sp.getLookAngle();
        Vec3 eye = sp.getEyePosition().add(look.scale(0.6)).add(0, -0.25, 0);
        double ratio = WeaponConfig.get("grimorio.normal_ratio");
        int slowTicks = WeaponConfig.ticks("grimorio.slow_time");
        double speed = WeaponConfig.get("grimorio.gear_speed");
        int life = (int) Math.ceil(WeaponConfig.get("grimorio.gear_range") / speed);
        float gear = (float) WeaponConfig.lvl("grimorio.gear_damage", lvl);
        float slash = (float) WeaponConfig.lvl("grimorio.slash_damage", lvl);
        int fire = (int) WeaponConfig.get("grimorio.slash_fire");
        switch (mode) {
            case GrimorioItem.SOLAR -> {
                double sr = WeaponConfig.get("grimorio.slash_range");
                Vec3 flat = new Vec3(look.x, 0, look.z);
                if (flat.lengthSqr() < 1e-4) flat = Vec3.directionFromRotation(0, sp.getYRot());
                flat = flat.normalize();
                SHOTS.add(new Shot(level, sp.getUUID(), Kind.SLASH, sp.position().add(flat.scale(0.8)), flat, 0.9,
                        (int) Math.ceil(sr / 0.9), slash, 0, 0, fire));
                level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0F, 0.8F);
                level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.8F, 0.7F);
            }
            case GrimorioItem.LUNAR -> {
                Shot g = new Shot(level, sp.getUUID(), Kind.GEAR, eye, look, speed, life, gear, slowTicks, 1, 0);
                g.boomerang = WeaponConfig.get("grimorio.gear_return") >= 1;
                SHOTS.add(g);
                level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 1.4F);
            }
            default -> {
                Vec3 side = look.cross(new Vec3(0, 1, 0));
                side = side.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : side.normalize();
                SHOTS.add(new Shot(level, sp.getUUID(), Kind.GEAR, eye.add(side.scale(0.35)), look, speed, life,
                        (float) (gear * ratio), slowTicks / 2.0, 0, 0));
                SHOTS.add(new Shot(level, sp.getUUID(), Kind.BOLT, eye.add(side.scale(-0.35)).add(0, 0.25, 0), look, speed * 1.1, life,
                        (float) (slash * ratio), 0, 0, Math.max(1, fire / 2)));
                level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.7F, 1.5F);
                level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.5F, 1.4F);
            }
        }
    }

    // ------------------------------------------------------------------ disparos
    public static void tickShots() {
        Iterator<Shot> it = SHOTS.iterator();
        while (it.hasNext()) {
            Shot s = it.next();
            if (!stepShot(s)) it.remove();
        }
    }

    private static boolean turnBack(Shot s) {
        if (!s.boomerang || s.returning) return false;
        s.returning = true;
        s.life = 80;
        s.hit.clear();     // na volta acerta de novo
        return true;
    }

    private static boolean stepShot(Shot s) {
        ServerPlayer owner = s.level.getServer().getPlayerList().getPlayer(s.owner);
        if (owner == null || owner.level() != s.level) return false;
        if (s.life-- <= 0 && !turnBack(s)) return false;
        if (s.returning) {
            Vec3 to = owner.getEyePosition().add(0, -0.3, 0).subtract(s.pos);
            if (to.length() < 1.2) return false;
            s.dir = to.normalize();
        }
        int steps = 3;
        for (int i = 0; i < steps; i++) {
            Vec3 next = s.pos.add(s.dir.scale(s.speed / steps));
            if (s.kind != Kind.SLASH) {
                var hit = s.level.clip(new ClipContext(s.pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
                if (hit.getType() != HitResult.Type.MISS && !s.returning) {
                    burst(s, hit.getLocation());
                    if (turnBack(s)) break;
                    return false;
                }
            } else if (!s.level.getBlockState(net.minecraft.core.BlockPos.containing(next.add(0, 0.6, 0))).getCollisionShape(s.level,
                    net.minecraft.core.BlockPos.containing(next.add(0, 0.6, 0))).isEmpty()) {
                return false; // a parede de fogo para numa parede de verdade
            }
            s.pos = next;
            AABB box = s.kind == Kind.SLASH
                    ? new AABB(s.pos.x - 0.9, s.pos.y, s.pos.z - 0.9, s.pos.x + 0.9, s.pos.y + 3.0, s.pos.z + 0.9)
                    : new AABB(s.pos, s.pos).inflate(s.kind == Kind.GEAR ? 0.55 : 0.4);
            for (Entity e : s.level.getEntities(owner, box, x -> x instanceof LivingEntity le && le.isAlive() && !x.isSpectator())) {
                LivingEntity le = (LivingEntity) e;
                if (s.hit.contains(le.getId())) continue;
                if (le instanceof Player p && CapyCompat.isAlly(owner, p)) continue;
                s.hit.add(le.getId());
                hitTarget(owner, s, le);
                if (s.kind != Kind.SLASH && !s.boomerang) {
                    burst(s, s.pos);
                    return false;
                }
            }
        }
        trail(s);
        return true;
    }

    private static void hitTarget(ServerPlayer owner, Shot s, LivingEntity le) {
        le.invulnerableTime = 0;
        le.hurt(owner.damageSources().indirectMagic(owner, owner), s.damage);
        if (s.slowTicks > 0) le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, (int) s.slowTicks, s.slowLevel), owner);
        if (s.fireSecs > 0) le.igniteForSeconds(s.fireSecs);
        if (s.kind == Kind.SLASH) {
            Vec3 push = s.dir.scale(0.4);
            le.push(push.x, 0.15, push.z);
        }
        ItemStack stack = owner.getMainHandItem();
        if (stack.getItem() instanceof GrimorioItem) {
            GrimorioItem.addCharge(stack, (int) WeaponConfig.get("grimorio.charge_per_hit"));
        }
    }

    private static void trail(Shot s) {
        ServerLevel l = s.level;
        Vec3 p = s.pos;
        switch (s.kind) {
            case GEAR -> {
                // meia-lua de prata girando, de frente para onde vai
                Vec3 up = new Vec3(0, 1, 0);
                Vec3 side = s.dir.cross(up);
                side = side.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : side.normalize();
                Vec3 up2 = side.cross(s.dir).normalize();
                double spin = s.life * 0.9;
                for (int k = 0; k < 7; k++) {
                    double a = spin + (k - 3) * 0.32;
                    Vec3 q = p.add(side.scale(Math.cos(a) * 0.45)).add(up2.scale(Math.sin(a) * 0.45));
                    l.sendParticles(k % 2 == 0 ? SILVER : CYAN, q.x, q.y, q.z, 1, 0, 0, 0, 0);
                }
                l.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
            }
            case BOLT -> {
                l.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 3, 0.08, 0.08, 0.08, 0.01);
                l.sendParticles(GOLD, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0);
            }
            case SLASH -> {
                Vec3 side = s.dir.cross(new Vec3(0, 1, 0)).normalize();
                for (int k = 0; k < 9; k++) {
                    double y = k * 0.35;
                    double off = Math.sin(y * 1.4 + s.life * 0.5) * 0.15;
                    Vec3 q = p.add(side.scale(off)).add(0, y, 0);
                    l.sendParticles(ParticleTypes.FLAME, q.x, q.y, q.z, 1, 0.05, 0.05, 0.05, 0.01);
                    if (k % 2 == 0) l.sendParticles(GOLD, q.x, q.y, q.z, 1, 0.08, 0.05, 0.08, 0);
                }
                if (s.life % 3 == 0) l.sendParticles(ParticleTypes.LAVA, p.x, p.y + 0.2, p.z, 1, 0.2, 0, 0.2, 0);
            }
        }
    }

    private static void burst(Shot s, Vec3 at) {
        if (s.kind == Kind.GEAR) {
            s.level.sendParticles(SILVER, at.x, at.y, at.z, 14, 0.25, 0.25, 0.25, 0.02);
            s.level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 4, 0.1, 0.1, 0.1, 0.05);
            s.level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.PLAYERS, 0.8F, 1.3F);
        } else {
            s.level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 12, 0.2, 0.2, 0.2, 0.04);
            s.level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 4, 0.1, 0.1, 0.1, 0.01);
            s.level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.5F, 1.4F);
        }
    }

    // ------------------------------------------------------------------ supremas
    /** Explosão de Criação: onda dourada; dano de fogo massivo, empurra e incendeia; aliados ganham Regeneração. */
    static void blast(ServerPlayer sp, int lvl, double k) {
        ServerLevel level = sp.serverLevel();
        double r = WeaponConfig.get("grimorio.blast_radius") * (k < 1 ? 0.75 : 1.0);
        float dmg = (float) (WeaponConfig.lvl("grimorio.blast_damage", lvl) * k);
        double push = WeaponConfig.get("grimorio.blast_push");
        Vec3 c = sp.position().add(0, 1, 0);
        for (LivingEntity le : level.getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(r), e -> e != sp && e.isAlive())) {
            if (le.distanceToSqr(sp) > r * r) continue;
            if (le instanceof Player p && CapyCompat.isAlly(sp, p)) {
                le.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0), sp);
                continue;
            }
            le.invulnerableTime = 0;
            le.hurt(sp.damageSources().indirectMagic(sp, sp), dmg);
            le.igniteForSeconds(4);
            Vec3 d = le.position().subtract(sp.position());
            d = new Vec3(d.x, 0, d.z);
            if (d.lengthSqr() < 1e-4) d = new Vec3(0, 0, 1);
            d = d.normalize().scale(push);
            le.push(d.x, 0.35 + push * 0.15, d.z);
            le.hurtMarked = true;
        }
        sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0), sp);
        for (int ring = 1; ring <= 4; ring++) {
            double rr = r * ring / 4.0;
            int n = (int) (rr * 10);
            for (int i = 0; i < n; i++) {
                double a = 2 * Math.PI * i / n;
                double x = c.x + Math.cos(a) * rr, z = c.z + Math.sin(a) * rr;
                level.sendParticles(ring % 2 == 0 ? (ParticleOptions) GOLD : (ParticleOptions) ParticleTypes.FLAME, x, sp.getY() + 0.3, z, 1, 0, 0.05, 0, 0.02);
            }
        }
        level.sendParticles(ParticleTypes.FLASH, c.x, c.y, c.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 1, 0, 0, 0, 0);
        level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.2F, 0.8F);
        level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 1.3F);
    }

    /** Bênção da Lua Nova: aura prateada que cura uma fração da vida máxima do Pietro e dos aliados em volta. */
    static void blessing(ServerPlayer sp, double k) {
        ServerLevel level = sp.serverLevel();
        double r = WeaponConfig.get("grimorio.bless_radius");
        double frac = WeaponConfig.get("grimorio.bless_heal") * k;
        List<LivingEntity> targets = new ArrayList<>();
        targets.add(sp);
        for (Player p : level.getEntitiesOfClass(Player.class, sp.getBoundingBox().inflate(r), p -> p != sp && p.isAlive())) {
            if (p.distanceToSqr(sp) <= r * r && CapyCompat.isAlly(sp, p)) targets.add(p);
        }
        for (LivingEntity le : targets) {
            le.heal((float) (le.getMaxHealth() * frac));
            level.sendParticles(SILVER, le.getX(), le.getY() + 1, le.getZ(), 20, 0.4, 0.6, 0.4, 0.01);
            level.sendParticles(ParticleTypes.END_ROD, le.getX(), le.getY() + 1, le.getZ(), 6, 0.3, 0.5, 0.3, 0.02);
        }
        int n = (int) (r * 10);
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            level.sendParticles(CYAN, sp.getX() + Math.cos(a) * r, sp.getY() + 0.2, sp.getZ() + Math.sin(a) * r, 1, 0, 0.05, 0, 0);
        }
        level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.2F, 0.7F);
        level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8F, 1.6F);
    }

    // ------------------------------------------------------------------ feixes: Eclipse (Ultra Raio) e Raio Solar
    static final class Beam {
        final boolean eclipse;
        final long start;
        long end;
        long lastPing;

        Beam(boolean eclipse, long start, long end) {
            this.eclipse = eclipse;
            this.start = start;
            this.end = end;
            this.lastPing = start;
        }
    }

    static final Map<UUID, Beam> BEAMS = new HashMap<>();

    /** Eclipse: o Sol e a Lua se alinham na frente do Pietro (Sol atrás, Lua na frente) e soltam o Ultra Raio. */
    static void startEclipse(ServerPlayer sp) {
        long now = sp.serverLevel().getGameTime();
        int charge = WeaponConfig.ticks("grimorio.eclipse_charge_time");
        int fire = WeaponConfig.ticks("grimorio.eclipse_time");
        BEAMS.put(sp.getUUID(), new Beam(true, now, now + charge + fire));
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(sp,
                new GrimorioEvents.EclipsePayload(sp.getId(), charge + fire));
        sp.serverLevel().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.5F, 0.6F);
        sp.serverLevel().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.5F, 0.5F);
    }

    /** Clique esquerdo segurado no Modo Solar: mantém o Raio Solar aceso enquanto chegam pings. */
    public static void pingRay(ServerPlayer sp) {
        ItemStack stack = sp.getMainHandItem();
        if (!(stack.getItem() instanceof GrimorioItem) || GrimorioItem.mode(stack) != GrimorioItem.SOLAR) return;
        if (GrimorioItem.charge(stack) <= 0) {
            sp.displayClientMessage(Component.translatable("message.blacklilysword.grimorio_no_charge").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        long now = sp.serverLevel().getGameTime();
        Beam b = BEAMS.get(sp.getUUID());
        if (b != null && b.eclipse) return;
        if (b == null) {
            b = new Beam(false, now, Long.MAX_VALUE);
            BEAMS.put(sp.getUUID(), b);
            sp.serverLevel().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0F, 0.6F);
        }
        b.lastPing = now;
    }

    public static boolean beaming(Player p) {
        return BEAMS.containsKey(p.getUUID());
    }

    public static void tickBeams(net.minecraft.server.MinecraftServer server) {
        Iterator<Map.Entry<UUID, Beam>> it = BEAMS.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            ServerPlayer sp = server.getPlayerList().getPlayer(en.getKey());
            Beam b = en.getValue();
            if (sp == null || !sp.isAlive()) {
                it.remove();
                continue;
            }
            long now = sp.serverLevel().getGameTime();
            ItemStack stack = sp.getMainHandItem();
            if (b.eclipse) {
                if (now >= b.end) {
                    it.remove();
                    continue;
                }
                long chargeEnd = b.start + WeaponConfig.ticks("grimorio.eclipse_charge_time");
                if (now < chargeEnd) {
                    eclipseCharge(sp, (now - b.start) / (float) Math.max(1, chargeEnd - b.start));
                } else {
                    if (now == chargeEnd) {
                        sp.serverLevel().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.2F, 1.4F);
                        sp.serverLevel().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.5F, 0.5F);
                    }
                    int lvl = stack.getItem() instanceof GrimorioItem ? GrimorioItem.getLevel(stack) : 1;
                    beam(sp, true, WeaponConfig.get("grimorio.eclipse_range"), WeaponConfig.get("grimorio.eclipse_radius"),
                            (float) WeaponConfig.lvl("grimorio.eclipse_damage", lvl), now);
                }
                continue;
            }
            // Raio Solar
            if (!(stack.getItem() instanceof GrimorioItem) || GrimorioItem.mode(stack) != GrimorioItem.SOLAR
                    || now - b.lastPing > 6 || GrimorioItem.charge(stack) <= 0) {
                it.remove();
                continue;
            }
            if ((now - b.start) % 4 == 0) GrimorioItem.addCharge(stack, -(int) WeaponConfig.get("grimorio.ray_cost"));
            beam(sp, false, WeaponConfig.get("grimorio.ray_range"), WeaponConfig.get("grimorio.ray_radius"),
                    (float) WeaponConfig.lvl("grimorio.ray_damage", GrimorioItem.getLevel(stack)), now);
        }
    }

    /** Energia juntando entre o Sol e a Lua na frente do Pietro. */
    private static void eclipseCharge(ServerPlayer sp, float t) {
        ServerLevel l = sp.serverLevel();
        Vec3 look = sp.getLookAngle();
        Vec3 c = sp.getEyePosition().add(look.scale(1.6));
        int n = 6;
        for (int i = 0; i < n; i++) {
            double a = sp.tickCount * 0.4 + i * Math.PI * 2 / n;
            double r = 1.6 * (1 - t) + 0.2;
            Vec3 side = look.cross(new Vec3(0, 1, 0));
            side = side.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : side.normalize();
            Vec3 up = side.cross(look).normalize();
            Vec3 q = c.add(side.scale(Math.cos(a) * r)).add(up.scale(Math.sin(a) * r));
            l.sendParticles(i % 2 == 0 ? GOLD : SILVER, q.x, q.y, q.z, 1, 0, 0, 0, 0);
        }
        l.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 1, 0.05, 0.05, 0.05, 0.01);
    }

    /** Feixe reto do peito/olhos na direção do olhar; para no primeiro bloco. Dano a cada 4 tiques. */
    private static void beam(ServerPlayer sp, boolean eclipse, double range, double radius, float damage, long now) {
        ServerLevel l = sp.serverLevel();
        Vec3 look = sp.getLookAngle();
        Vec3 from = sp.getEyePosition().add(look.scale(eclipse ? 2.2 : 0.9)).add(0, eclipse ? 0 : -0.25, 0);
        Vec3 to = from.add(look.scale(range));
        var hit = l.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp));
        if (hit.getType() != HitResult.Type.MISS) to = hit.getLocation();
        double len = to.subtract(from).length();
        Vec3 side = look.cross(new Vec3(0, 1, 0));
        side = side.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : side.normalize();
        Vec3 up = side.cross(look).normalize();
        for (double d = 0; d < len; d += eclipse ? 0.45 : 0.6) {
            Vec3 q = from.add(look.scale(d));
            if (eclipse) {
                // núcleo dourado do Sol com anel prateado da Lua girando em volta
                l.sendParticles(GOLD, q.x, q.y, q.z, 1, 0.08, 0.08, 0.08, 0);
                double a = d * 1.3 + now * 0.6;
                Vec3 r = q.add(side.scale(Math.cos(a) * radius * 0.8)).add(up.scale(Math.sin(a) * radius * 0.8));
                l.sendParticles(SILVER, r.x, r.y, r.z, 1, 0, 0, 0, 0);
                if (((int) (d * 2)) % 3 == 0) l.sendParticles(ParticleTypes.END_ROD, q.x, q.y, q.z, 1, 0.15, 0.15, 0.15, 0.01);
            } else {
                l.sendParticles(ParticleTypes.FLAME, q.x, q.y, q.z, 1, 0.06, 0.06, 0.06, 0.005);
                if (((int) (d * 2)) % 2 == 0) l.sendParticles(GOLD, q.x, q.y, q.z, 1, 0.05, 0.05, 0.05, 0);
            }
        }
        if (hit.getType() != HitResult.Type.MISS && now % 3 == 0) {
            l.sendParticles(eclipse ? ParticleTypes.FLASH : ParticleTypes.LAVA, to.x, to.y, to.z, 1, 0.1, 0.1, 0.1, 0);
        }
        if (now % 4 != 0) return;
        AABB box = new AABB(from, to).inflate(radius + 1);
        for (LivingEntity le : l.getEntitiesOfClass(LivingEntity.class, box, e -> e != sp && e.isAlive() && !e.isSpectator())) {
            if (le instanceof Player p && CapyCompat.isAlly(sp, p)) continue;
            Vec3 c = le.getBoundingBox().getCenter();
            double t = Math.max(0, Math.min(len, c.subtract(from).dot(look)));
            Vec3 near = from.add(look.scale(t));
            if (c.distanceTo(near) > radius + le.getBbWidth() / 2) continue;
            le.invulnerableTime = 0;
            le.hurt(sp.damageSources().indirectMagic(sp, sp), damage);
            le.igniteForSeconds(eclipse ? 5 : 3);
            if (eclipse) le.push(look.x * 0.3, 0.05, look.z * 0.3);
        }
    }

    // ------------------------------------------------------------------ Escudo Lunar
    static final Map<UUID, Long> SHIELD_READY = new HashMap<>();

    /** A Lua intercepta um projétil. Devolve true se bloqueou. */
    public static boolean tryShield(ServerPlayer sp, Entity projectile) {
        ItemStack stack = GrimorioEvents.find(sp);
        if (stack.isEmpty()) return false;
        int mode = GrimorioItem.mode(stack);
        double cd = mode == GrimorioItem.LUNAR ? WeaponConfig.get("grimorio.shield_cd")
                : mode == GrimorioItem.NORMAL ? WeaponConfig.get("grimorio.shield_cd_normal") : 0;
        if (cd <= 0) return false;
        long now = sp.serverLevel().getGameTime();
        Long ready = SHIELD_READY.get(sp.getUUID());
        if (ready != null && now < ready) return false;
        SHIELD_READY.put(sp.getUUID(), now + Math.round(cd * 20));
        Vec3 at = projectile.position();
        ServerLevel l = sp.serverLevel();
        l.sendParticles(SILVER, at.x, at.y, at.z, 18, 0.3, 0.3, 0.3, 0.02);
        l.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 5, 0.2, 0.2, 0.2, 0.04);
        l.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 1.2F, 1.6F);
        l.playSound(null, at.x, at.y, at.z, SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.6F, 1.4F);
        projectile.discard();
        return true;
    }

    // ------------------------------------------------------------------ passivas (por tique do jogador)
    public static void tickPlayer(ServerPlayer sp) {
        if (!holds(sp)) return;
        ItemStack stack = sp.getMainHandItem();
        int mode = GrimorioItem.mode(stack);
        int t = sp.tickCount;
        if (t % 20 == 0) GrimorioItem.addCharge(stack, (int) WeaponConfig.get("grimorio.charge_per_sec"));
        if (GrimorioItem.charge(stack) >= 100 && t % 10 == 0) {
            sp.serverLevel().sendParticles(mode == GrimorioItem.LUNAR ? CYAN : GOLD, sp.getX(), sp.getY() + 1.4, sp.getZ(),
                    2, 0.4, 0.3, 0.4, 0);
        }
        switch (mode) {
            case GrimorioItem.SOLAR -> {
                if (t % 20 == 0) sp.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, true));
            }
            case GrimorioItem.LUNAR -> {
                if (t % 40 == 0) lunarAura(sp);
            }
            default -> {
                if (WeaponConfig.get("grimorio.normal_regen") >= 1 && t % 100 == 0) {
                    sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 50, 0, true, false, true));
                }
            }
        }
    }

    static void lunarAura(ServerPlayer sp) {
        double r = WeaponConfig.get("grimorio.aura_radius");
        int regen = (int) WeaponConfig.get("grimorio.aura_regen_level") - 1;
        int absorb = (int) WeaponConfig.get("grimorio.aura_absorb_level") - 1;
        List<Player> list = new ArrayList<>();
        list.add(sp);
        for (Player p : sp.serverLevel().getEntitiesOfClass(Player.class, sp.getBoundingBox().inflate(r), p -> p != sp && p.isAlive())) {
            if (p.distanceToSqr(sp) <= r * r && CapyCompat.isAlly(sp, p)) list.add(p);
        }
        for (Player p : list) {
            if (regen >= 0) p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, regen, true, true, true), sp);
            if (absorb >= 0 && !p.hasEffect(MobEffects.ABSORPTION)) {
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, absorb, true, true, true), sp);
            }
        }
    }

    public static void modeChanged(ServerPlayer sp, int mode) {
        ServerLevel l = sp.serverLevel();
        var opt = mode == GrimorioItem.SOLAR ? GOLD : mode == GrimorioItem.LUNAR ? SILVER : CYAN;
        l.sendParticles(opt, sp.getX(), sp.getY() + 1.3, sp.getZ(), 16, 0.5, 0.4, 0.5, 0.01);
    }

    public static void forget(Player p) {
        NEXT_CAST.remove(p.getUUID());
        BEAMS.remove(p.getUUID());
        SHIELD_READY.remove(p.getUUID());
        SHOTS.removeIf(s -> s.owner.equals(p.getUUID()));
    }
}
