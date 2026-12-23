package com.schifta.blacklilysword.deus;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.*;

/**
 * Os três poderes do Relógio do Criador, sempre numa área (esfera) fixa no ponto onde o Deus estava:
 * PARAR (tudo congela, inclusive jogadores e projéteis, menos o Deus), ACELERAR (só andar mais rápido,
 * plantações crescem e filhotes crescem; não acelera pavio de creeper nem ataque) e VOLTAR (quem está na
 * área rebobina até onde estava N segundos antes; só a posição, a vida não volta).
 */
public final class TimeZones {
    private TimeZones() {
    }

    private static final ResourceLocation FAST_ID = ResourceLocation.fromNamespaceAndPath(DeusRegistry.MOD_ID, "deus_acelerar");
    private static final double FAST_SPEED = 1.5;   // +150% de velocidade de movimento
    private static final int HISTORY_RADIUS = 64, HISTORY_EVERY = 2, HISTORY_KEEP = (DeusSettings.VOLTA_MAX + 2) * 20;

    private static final class Zone {
        UUID owner;
        ResourceKey<Level> dim;
        Vec3 center;
        int radius, mode, ticksLeft, total;
        final Map<Integer, Frozen> frozen = new HashMap<>();
        final Set<Integer> fast = new HashSet<>();
        final List<Rewind> rewinds = new ArrayList<>();
    }

    private record Frozen(Entity entity, Vec3 pos, float yRot, float xRot, Vec3 motion, boolean noGravity, boolean noAi) {
    }

    private record Snap(long time, ResourceKey<Level> dim, double x, double y, double z, float yRot, float xRot) {
    }

    private static final class Rewind {
        LivingEntity entity;
        List<Snap> path;   // do mais novo para o mais velho
        boolean noAi;
    }

    private static final List<Zone> ZONES = new ArrayList<>();
    private static final Set<Integer> FROZEN_IDS = new HashSet<>();
    private static final Map<UUID, ArrayDeque<Snap>> HISTORY = new HashMap<>();

    public static boolean isFrozen(Entity e) {
        return FROZEN_IDS.contains(e.getId());
    }

    // ------------------------------------------------------------------
    static void start(ServerPlayer owner, int mode, int radius, int volta, int duracao) {
        ServerLevel level = owner.serverLevel();
        Zone z = new Zone();
        z.owner = owner.getUUID();
        z.dim = level.dimension();
        z.center = owner.position();
        z.radius = radius;
        z.mode = mode;
        if (mode == DeusSettings.MODE_BACK) {
            z.total = Mth.clamp(volta * 4, 20, 60);
            long now = level.getGameTime();
            for (LivingEntity e : inside(level, z)) {
                if (e.getUUID().equals(z.owner)) continue;
                ArrayDeque<Snap> h = HISTORY.get(e.getUUID());
                if (h == null || h.isEmpty()) continue;
                List<Snap> path = new ArrayList<>();
                Iterator<Snap> it = h.descendingIterator();
                while (it.hasNext()) {
                    Snap s = it.next();
                    if (s.dim() != z.dim) break;
                    path.add(s);
                    if (now - s.time() >= volta * 20L) break;
                }
                if (path.size() < 2) continue;
                Rewind r = new Rewind();
                r.entity = e;
                r.path = path;
                if (e instanceof Mob m) {
                    r.noAi = m.isNoAi();
                    m.setNoAi(true);
                }
                z.rewinds.add(r);
            }
            level.playSound(null, owner.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.5F, 0.6F);
        } else {
            z.total = duracao * 20;
            level.playSound(null, owner.blockPosition(), mode == DeusSettings.MODE_STOP ? SoundEvents.BEACON_POWER_SELECT
                    : SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.5F, mode == DeusSettings.MODE_STOP ? 0.5F : 1.6F);
        }
        z.ticksLeft = z.total;
        ZONES.add(z);
        owner.displayClientMessage(Component.translatable("deus.blacklilysword.relogio_usou." + mode, radius,
                mode == DeusSettings.MODE_BACK ? volta : duracao), true);
    }

    private static List<LivingEntity> inside(ServerLevel level, Zone z) {
        AABB box = new AABB(z.center, z.center).inflate(z.radius);
        double r2 = (double) z.radius * z.radius;
        return level.getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && e.distanceToSqr(z.center) <= r2);
    }

    // ------------------------------------------------------------------
    static void tick(MinecraftServer server) {
        recordHistory(server);
        Iterator<Zone> it = ZONES.iterator();
        while (it.hasNext()) {
            Zone z = it.next();
            ServerLevel level = server.getLevel(z.dim);
            if (level == null) {
                it.remove();
                continue;
            }
            switch (z.mode) {
                case DeusSettings.MODE_STOP -> tickStop(level, z);
                case DeusSettings.MODE_FAST -> tickFast(level, z);
                default -> tickBack(level, z);
            }
            if (z.mode != DeusSettings.MODE_BACK && level.getGameTime() % 4 == 0) ring(level, z);
            if (--z.ticksLeft <= 0) {
                end(level, z);
                it.remove();
            }
        }
    }

    private static void ring(ServerLevel level, Zone z) {
        ParticleOptions p = z.mode == DeusSettings.MODE_STOP
                ? new DustParticleOptions(new Vector3f(0.85F, 0.9F, 1.0F), 1.6F)
                : new DustParticleOptions(new Vector3f(1.0F, 0.8F, 0.2F), 1.6F);
        int n = Mth.clamp(z.radius * 4, 24, 160);
        double phase = level.getGameTime() * 0.03;
        for (int i = 0; i < n; i++) {
            double a = phase + Math.PI * 2 * i / n;
            level.sendParticles(p, z.center.x + Math.cos(a) * z.radius, z.center.y + 0.2, z.center.z + Math.sin(a) * z.radius,
                    1, 0, 0, 0, 0);
        }
    }

    // ---------------- PARAR ----------------
    private static void tickStop(ServerLevel level, Zone z) {
        AABB box = new AABB(z.center, z.center).inflate(z.radius);
        double r2 = (double) z.radius * z.radius;
        for (Entity e : level.getEntities((Entity) null, box, e -> e.isAlive() && e.distanceToSqr(z.center) <= r2)) {
            if (e.getUUID().equals(z.owner) || e instanceof MeteorEntity) continue;
            if (!z.frozen.containsKey(e.getId())) {
                // Já congelado por outra área: guarda os valores ORIGINAIS dela, não os de congelado.
                Frozen prev = findFrozen(e.getId());
                boolean noAi = prev != null ? prev.noAi() : e instanceof Mob m && m.isNoAi();
                boolean noGrav = prev != null ? prev.noGravity() : e.isNoGravity();
                Vec3 motion = prev != null ? prev.motion() : e.getDeltaMovement();
                z.frozen.put(e.getId(), new Frozen(e, e.position(), e.getYRot(), e.getXRot(), motion, noGrav, noAi));
                FROZEN_IDS.add(e.getId());
                if (e instanceof Mob m) m.setNoAi(true);
                // Jogador NÃO usa NoGravity (fica salvo no jogador e ele voaria depois); ele é segurado pelo teleporte.
                if (!(e instanceof Player)) e.setNoGravity(true);
            }
        }
        for (Frozen f : z.frozen.values()) {
            Entity e = f.entity();
            if (e.isRemoved()) continue;
            e.setDeltaMovement(Vec3.ZERO);
            if (e instanceof PrimedTnt tnt) tnt.setFuse(tnt.getFuse() + 1);
            if (e.position().distanceToSqr(f.pos()) > 1.0E-4) {
                if (e instanceof ServerPlayer sp) sp.connection.teleport(f.pos().x, f.pos().y, f.pos().z, sp.getYRot(), sp.getXRot());
                else e.teleportTo(f.pos().x, f.pos().y, f.pos().z);
            }
            if (e instanceof LivingEntity le && !(e instanceof ServerPlayer)) {
                le.setYRot(f.yRot());
                le.setYHeadRot(f.yRot());
                le.setXRot(f.xRot());
            }
            if (level.getGameTime() % 10 == 0) {
                level.sendParticles(new DustParticleOptions(new Vector3f(0.85F, 0.9F, 1.0F), 0.8F),
                        e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ(), 2, e.getBbWidth() * 0.4, e.getBbHeight() * 0.3, e.getBbWidth() * 0.4, 0);
            }
        }
    }

    // ---------------- ACELERAR ----------------
    private static void tickFast(ServerLevel level, Zone z) {
        Set<Integer> now = new HashSet<>();
        for (LivingEntity e : inside(level, z)) {
            if (e.getUUID().equals(z.owner)) continue;
            now.add(e.getId());
            AttributeInstance speed = e.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null && !speed.hasModifier(FAST_ID)) {
                speed.addTransientModifier(new AttributeModifier(FAST_ID, FAST_SPEED, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
            if (e instanceof AgeableMob am && am.getAge() != 0) {
                am.setAge(am.getAge() < 0 ? Math.min(0, am.getAge() + 19) : Math.max(0, am.getAge() - 19));
            }
            if (level.getGameTime() % 3 == 0 && e.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
                level.sendParticles(ParticleTypes.CLOUD, e.getX(), e.getY() + 0.1, e.getZ(), 1, 0.1, 0, 0.1, 0);
            }
        }
        for (Integer id : z.fast) {
            if (!now.contains(id)) removeFast(level.getEntity(id));
        }
        z.fast.clear();
        z.fast.addAll(now);
        growPlants(level, z);
    }

    private static void removeFast(Entity e) {
        if (e instanceof LivingEntity le) {
            AttributeInstance speed = le.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) speed.removeModifier(FAST_ID);
        }
    }

    private static void growPlants(ServerLevel level, Zone z) {
        int r = z.radius;
        int tries = Mth.clamp(r * r / 2, 16, 900);
        int dy = Math.min(r, 8);
        var rand = level.getRandom();
        for (int i = 0; i < tries; i++) {
            double a = rand.nextDouble() * Math.PI * 2, d = Math.sqrt(rand.nextDouble()) * r;
            BlockPos pos = BlockPos.containing(z.center.x + Math.cos(a) * d, z.center.y + rand.nextInt(dy * 2 + 1) - dy,
                    z.center.z + Math.sin(a) * d);
            if (!level.isLoaded(pos)) continue;
            BlockState s = level.getBlockState(pos);
            if (!s.isRandomlyTicking()) continue;
            boolean plant = s.is(BlockTags.CROPS) || s.is(BlockTags.SAPLINGS) || s.getBlock() instanceof BonemealableBlock
                    || s.getBlock() instanceof SugarCaneBlock || s.getBlock() instanceof CactusBlock || s.getBlock() instanceof NetherWartBlock;
            if (!plant) continue;
            s.randomTick(level, pos, rand);
            if (rand.nextInt(6) == 0) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 1, 0.2, 0.2, 0.2, 0);
            }
        }
    }

    // ---------------- VOLTAR ----------------
    private static void tickBack(ServerLevel level, Zone z) {
        int k = z.total - z.ticksLeft + 1;            // 1..total
        float t = Mth.clamp(k / (float) z.total, 0, 1);
        for (Rewind r : z.rewinds) {
            LivingEntity e = r.entity;
            if (e.isRemoved() || e.level() != level) continue;
            int idx = Math.round(t * (r.path.size() - 1));
            Snap s = r.path.get(idx);
            e.setDeltaMovement(Vec3.ZERO);
            e.fallDistance = 0;
            if (e instanceof ServerPlayer sp) sp.connection.teleport(s.x(), s.y(), s.z(), s.yRot(), s.xRot());
            else {
                e.teleportTo(s.x(), s.y(), s.z());
                e.setYRot(s.yRot());
                e.setYHeadRot(s.yRot());
                e.setXRot(s.xRot());
            }
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ(),
                    3, e.getBbWidth() * 0.4, e.getBbHeight() * 0.3, e.getBbWidth() * 0.4, 0.01);
        }
        if (k % 6 == 0) {
            level.playSound(null, BlockPos.containing(z.center), SoundEvents.CHAIN_STEP, SoundSource.PLAYERS, 0.7F, 0.5F + t);
        }
    }

    // ------------------------------------------------------------------
    private static Frozen findFrozen(int id) {
        for (Zone o : ZONES) {
            Frozen f = o.frozen.get(id);
            if (f != null) return f;
        }
        return null;
    }

    private static boolean frozenElsewhere(Zone z, int id) {
        for (Zone o : ZONES) if (o != z && o.frozen.containsKey(id)) return true;
        return false;
    }

    /** Solta tudo que estiver congelado (servidor desligando, etc.). */
    static void releaseAll(MinecraftServer server) {
        for (Zone z : new ArrayList<>(ZONES)) {
            ServerLevel level = server.getLevel(z.dim);
            ZONES.remove(z);
            if (level != null) end(level, z);
        }
        FROZEN_IDS.clear();
    }

    /** Solta um jogador antes de ele sair do servidor, para nada congelado ficar salvo nele. */
    static void releasePlayer(Player p) {
        FROZEN_IDS.remove(p.getId());
        for (Zone z : ZONES) z.frozen.remove(p.getId());
        p.setNoGravity(false);
    }

    private static void end(ServerLevel level, Zone z) {
        for (Frozen f : z.frozen.values()) {
            Entity e = f.entity();
            if (frozenElsewhere(z, e.getId())) continue;   // outra área ainda segura essa entidade
            FROZEN_IDS.remove(e.getId());
            if (e.isRemoved()) continue;
            e.setNoGravity(e instanceof Player ? false : f.noGravity());
            if (e instanceof Mob m) m.setNoAi(f.noAi());
            if (!(e instanceof LivingEntity)) e.setDeltaMovement(f.motion());   // flechas e afins seguem o voo
        }
        for (Integer id : z.fast) removeFast(level.getEntity(id));
        for (Rewind r : z.rewinds) {
            if (r.entity instanceof Mob m && !m.isRemoved()) m.setNoAi(r.noAi);
        }
        if (z.mode != DeusSettings.MODE_BACK) {
            level.playSound(null, BlockPos.containing(z.center), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.2F, 1.2F);
        }
    }

    // ---------------- histórico (para voltar o tempo) ----------------
    private static void recordHistory(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            long now = level.getGameTime();
            if (now % HISTORY_EVERY != 0) continue;
            Set<LivingEntity> seen = new HashSet<>();
            for (ServerPlayer sp : level.players()) {
                if (!DeusSettings.isGod(sp) || !DeusEvents.carriesClock(sp)) continue;
                AABB box = sp.getBoundingBox().inflate(HISTORY_RADIUS);
                seen.addAll(level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive));
            }
            for (LivingEntity e : seen) {
                if (isFrozen(e)) continue;
                ArrayDeque<Snap> h = HISTORY.computeIfAbsent(e.getUUID(), k -> new ArrayDeque<>());
                h.addLast(new Snap(now, level.dimension(), e.getX(), e.getY(), e.getZ(), e.getYRot(), e.getXRot()));
                while (!h.isEmpty() && now - h.peekFirst().time() > HISTORY_KEEP) h.removeFirst();
            }
            if (now % 200 == 0) {
                HISTORY.values().removeIf(h -> h.isEmpty() || now - h.peekLast().time() > HISTORY_KEEP);
            }
        }
    }
}
