package com.schifta.blacklilysword.nanobos;

import com.schifta.blacklilysword.registry.ModDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Mecha (lado do servidor): gasta toda a energia, troca o bracelete pelos punhos, aumenta o jogador
 * (minecraft:generic.scale) aos poucos, dá resistência e dano, e no fim encolhe e devolve o bracelete.
 * O cliente recebe início/fim pelo MechaPayload (NanoBosClient.mechaAmount) para a render layer e o HUD.
 */
public final class NanoBosMecha {
    private NanoBosMecha() {
    }

    static final ResourceLocation SCALE_ID = id("nanobos_mecha_scale");
    static final ResourceLocation SPEED_ID = id("nanobos_mecha_speed");
    static final ResourceLocation STEP_ID = id("nanobos_mecha_step");
    static final ResourceLocation KNOCK_ID = id("nanobos_mecha_knockback");

    private static ResourceLocation id(String p) {
        return ResourceLocation.fromNamespaceAndPath(NanoBosRegistry.MOD_ID, p);
    }

    /** start = início do crescer; end = início do encolher; done = fim (devolve o bracelete). */
    record State(long start, long end, long done, int grow, int level) {
    }

    private static final Map<UUID, State> ACTIVE = new HashMap<>();

    public static boolean isActive(Player p) {
        return ACTIVE.containsKey(p.getUUID());
    }

    static State state(Player p) {
        return ACTIVE.get(p.getUUID());
    }

    public static int level(Player p) {
        State s = ACTIVE.get(p.getUUID());
        return s == null ? 1 : s.level;
    }

    /** 0..1: quanto do mecha está montado (sobe no crescer, desce no encolher). */
    public static double amount(State s, long now) {
        if (now < s.start) return 0;
        if (now < s.start + s.grow) return (now - s.start) / (double) s.grow;
        if (now < s.end) return 1;
        if (now < s.done) return 1 - (now - s.end) / (double) Math.max(1, s.done - s.end);
        return 0;
    }

    public static void start(ServerPlayer sp, ItemStack bracelet) {
        if (isActive(sp)) return;
        long now = sp.level().getGameTime();
        int grow = Math.max(1, NanoBosCfg.ticks("nanobos.mecha_grow_s"));
        int dur = Math.max(20, NanoBosCfg.ticks("nanobos.mecha_seconds"));
        int lv = NanoBosItem.getLevel(bracelet);
        State s = new State(now, now + grow + dur, now + grow + dur + grow, grow, lv);
        ACTIVE.put(sp.getUUID(), s);

        // Troca o bracelete (sem energia) pelos punhos, que guardam ele dentro.
        ItemStack stored = bracelet.copy();
        stored.set(NanoBosRegistry.ENERGY.get(), 0);
        stored.set(NanoBosRegistry.FORM.get(), NanoForm.BASE);
        ItemStack fists = new ItemStack(NanoBosRegistry.MECHA.get());
        fists.set(ModDataComponents.EDGE_LEVEL.get(), lv);
        fists.set(NanoBosRegistry.STORED.get(), ItemContainerContents.fromItems(List.of(stored)));
        fists.set(NanoBosRegistry.MECHA_END.get(), s.end);
        replace(sp, bracelet, fists);

        mod(sp, Attributes.MOVEMENT_SPEED, SPEED_ID, NanoBosCfg.get("nanobos.mecha_speed"), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        mod(sp, Attributes.STEP_HEIGHT, STEP_ID, NanoBosCfg.get("nanobos.mecha_step"), AttributeModifier.Operation.ADD_VALUE);
        mod(sp, Attributes.KNOCKBACK_RESISTANCE, KNOCK_ID, 1.0, AttributeModifier.Operation.ADD_VALUE);
        NanoBosNetwork.sendAnim(sp, NanoBosAnims.MECHA_CRESCER);
        NanoBosNetwork.sendMecha(sp, s.start, s.end, s.done, s.grow);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE.value(), SoundSource.PLAYERS, 1.2f, 0.6f);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 1.0f, 0.5f);
    }

    /** Chamado todo tique pelo NanoBosCombat. */
    static void tick(ServerPlayer sp) {
        State s = ACTIVE.get(sp.getUUID());
        if (s == null) return;
        long now = sp.level().getGameTime();
        double a = amount(s, now);
        mod(sp, Attributes.SCALE, SCALE_ID, (NanoBosCfg.get("nanobos.mecha_scale") - 1.0) * a, AttributeModifier.Operation.ADD_VALUE);
        if (now == s.end) NanoBosNetwork.sendAnim(sp, NanoBosAnims.MECHA_ENCOLHER);
        if ((now < s.start + s.grow || now >= s.end) && sp.level() instanceof ServerLevel sl && now % 2 == 0) {
            // faíscas dos nanobots montando/desmontando
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, sp.getX(), sp.getY() + sp.getBbHeight() * 0.5, sp.getZ(),
                    6, 0.5, sp.getBbHeight() * 0.4, 0.5, 0.05);
        }
        if (now >= s.done) stop(sp);
    }

    /** Fim normal ou forçado (morte, sair): tira os bônus e devolve o bracelete. */
    static void stop(ServerPlayer sp) {
        State s = ACTIVE.remove(sp.getUUID());
        for (var e : List.of(Attributes.SCALE, Attributes.MOVEMENT_SPEED, Attributes.STEP_HEIGHT, Attributes.KNOCKBACK_RESISTANCE)) {
            AttributeInstance inst = sp.getAttribute(e);
            if (inst != null) {
                inst.removeModifier(SCALE_ID);
                inst.removeModifier(SPEED_ID);
                inst.removeModifier(STEP_ID);
                inst.removeModifier(KNOCK_ID);
            }
        }
        if (s == null) return;
        Inventory inv = sp.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (st.getItem() instanceof NanoBosMechaItem) inv.setItem(i, unpack(st));
        }
        NanoBosNetwork.sendMecha(sp, 0, 0, 0, 0);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 1.0f, 0.6f);
    }

    /** Punhos -> bracelete guardado (ou um bracelete novo nível 1, se por algum motivo estiver vazio). */
    public static ItemStack unpack(ItemStack fists) {
        ItemContainerContents c = fists.get(NanoBosRegistry.STORED.get());
        if (c != null) {
            ItemStack b = c.copyOne();
            if (!b.isEmpty()) return b;
        }
        ItemStack b = new ItemStack(NanoBosRegistry.NANOBOS.get());
        b.set(NanoBosRegistry.ENERGY.get(), 0);
        return b;
    }

    private static void replace(ServerPlayer sp, ItemStack old, ItemStack now) {
        Inventory inv = sp.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i) == old) {
                inv.setItem(i, now);
                return;
            }
        }
        sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, now);
    }

    private static void mod(Player p, Holder<Attribute> attr, ResourceLocation id, double value, AttributeModifier.Operation op) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        AttributeModifier cur = inst.getModifier(id);
        if (cur != null && Math.abs(cur.amount() - value) < 1e-4) return;
        inst.addOrUpdateTransientModifier(new AttributeModifier(id, value, op));
    }
}
