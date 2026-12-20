package com.schifta.blacklilysword.nanobos.client;

import com.schifta.blacklilysword.nanobos.NanoBosItem;
import com.schifta.blacklilysword.nanobos.NanoBosRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.HashMap;
import java.util.Map;

/**
 * Cliente do NanoBo's: predicates do modelo (forma e quadros da montagem), cor das células de energia, HUD
 * de energia/tempo do mecha, animações tocadas pelo servidor e o estado do mecha de cada jogador.
 *
 * API para a render layer do mecha (feita pela outra parte):
 *   NanoBosClient.mechaAmount(player, partialTick)  -> 0..1 (0 = sem mecha; sobe no crescer, desce no encolher)
 *   NanoBosClient.isMecha(player)
 *   NanoBosClient.cellColor(fraction, tintIndex)     -> cor ARGB das células (peito do mecha também usa 1..5)
 */
@EventBusSubscriber(modid = NanoBosRegistry.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class NanoBosClient {
    private NanoBosClient() {
    }

    static ResourceLocation rl(String p) {
        return ResourceLocation.fromNamespaceAndPath(NanoBosRegistry.MOD_ID, p);
    }

    /** Tiques por quadro da montagem (_m1, _m2, _m3). */
    public static final int MORPH_TICKS = 2;
    private static boolean animator;

    record Mecha(long start, long end, long done, int grow) {
    }

    private static final Map<Integer, Mecha> MECHAS = new HashMap<>();

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        animator = ModList.get().isLoaded("playeranimator");
        event.enqueueWork(() -> {
            if (animator) NanoBosAnimBridge.init();
            ItemProperties.register(NanoBosRegistry.NANOBOS.get(), rl("nanobos_form"), (stack, level, entity, seed) -> {
                // Segurando o botão direito (defesa) mostra o escudo.
                if (entity != null && entity.isUsingItem() && entity.getUseItem() == stack) return 1;
                return NanoBosItem.form(stack);
            });
            ItemProperties.register(NanoBosRegistry.NANOBOS.get(), rl("nanobos_morph"), (stack, level, entity, seed) -> {
                if (entity != null && entity.isUsingItem() && entity.getUseItem() == stack) return 0;
                Long at = stack.get(NanoBosRegistry.MORPH_AT.get());
                Level l = level != null ? level : (entity != null ? entity.level() : Minecraft.getInstance().level);
                if (at == null || l == null) return 0;
                long dt = l.getGameTime() - at;
                if (dt < 0 || dt >= 3L * MORPH_TICKS) return 0;
                return 1 + (int) (dt / MORPH_TICKS);    // 1, 2, 3
            });
        });
    }

    @SubscribeEvent
    public static void colors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> {
            if (tint < 1 || tint > 5) return 0xFFFFFFFF;
            return cellColor(NanoBosItem.energy(stack) / (double) NanoBosRegistry.MAX_ENERGY, tint);
        }, NanoBosRegistry.NANOBOS.get());
        event.register((stack, tint) -> {
            if (tint < 1 || tint > 5) return 0xFFFFFFFF;
            return cellColor(mechaTimeLeft(stack), tint);
        }, NanoBosRegistry.MECHA.get());
    }

    @SubscribeEvent
    public static void hud(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, rl("nanobos_hud"), NanoBosClient::drawHud);
    }

    /** Célula acesa (branco = cor da textura) ou apagada (cinza escuro). */
    public static int cellColor(double fraction, int tintIndex) {
        return fraction * 5.0 >= tintIndex - 0.01 ? 0xFFFFFFFF : 0xFF2A2A2A;
    }

    private static double mechaTimeLeft(ItemStack fists) {
        Long end = fists.get(NanoBosRegistry.MECHA_END.get());
        Level l = Minecraft.getInstance().level;
        if (end == null || l == null) return 0;
        double total = Math.max(1, com.schifta.blacklilysword.nanobos.NanoBosCfg.ticks("nanobos.mecha_seconds"));
        return Math.max(0, Math.min(1, (end - l.getGameTime()) / total));
    }

    // ---------------------------------------------------------------- estado do mecha
    static void setMecha(int entityId, long start, long end, long done, int grow) {
        if (done <= 0) MECHAS.remove(entityId);
        else MECHAS.put(entityId, new Mecha(start, end, done, grow));
    }

    public static boolean isMecha(Entity e) {
        return mechaAmount(e, 0) > 0;
    }

    public static float mechaAmount(Entity e, float partial) {
        Mecha m = MECHAS.get(e.getId());
        if (m == null) return 0;
        double now = e.level().getGameTime() + partial;
        if (now < m.start) return 0;
        if (now < m.start + m.grow) return (float) ((now - m.start) / m.grow);
        if (now < m.end) return 1;
        if (now < m.done) return (float) (1 - (now - m.end) / Math.max(1, m.done - m.end));
        MECHAS.remove(e.getId());
        return 0;
    }

    // ---------------------------------------------------------------- animações
    static void playAnim(int entityId, String anim) {
        if (!animator) return;
        Level l = Minecraft.getInstance().level;
        if (l == null) return;
        Entity e = l.getEntity(entityId);
        if (e instanceof AbstractClientPlayer p) NanoBosAnimBridge.play(p, anim);
    }

    // ---------------------------------------------------------------- HUD
    private static void drawHud(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || mc.options.hideGui) return;
        ItemStack s = p.getMainHandItem();
        double frac;
        Component label;
        boolean mecha = s.is(NanoBosRegistry.MECHA.get());
        if (s.is(NanoBosRegistry.NANOBOS.get())) {
            int e = NanoBosItem.energy(s);
            frac = e / (double) NanoBosRegistry.MAX_ENERGY;
            boolean sun = NanoBosItem.inSun(p);
            label = Component.translatable(frac >= 1 ? "hud.blacklilysword.nanobos_pronto" : "hud.blacklilysword.nanobos_energia",
                    (int) Math.round(frac * 100), sun ? "☀" : "☁");
        } else if (mecha) {
            frac = mechaTimeLeft(s);
            Long end = s.get(NanoBosRegistry.MECHA_END.get());
            long left = end == null || mc.level == null ? 0 : Math.max(0, (end - mc.level.getGameTime()) / 20);
            label = Component.translatable("hud.blacklilysword.nanobos_mecha", left);
        } else {
            return;
        }
        int w = g.guiWidth(), h = g.guiHeight();
        int x = w / 2 + 96, y = h - 20;
        for (int i = 0; i < 5; i++) {
            boolean lit = frac * 5.0 >= i + 1 - 0.01;
            int cx = x + i * 7;
            g.fill(cx - 1, y - 1, cx + 6, y + 11, 0xFF3A2A12);
            g.fill(cx, y, cx + 5, y + 10, lit ? (mecha ? 0xFF4FE0F0 : 0xFFFFB028) : 0xFF2A2A2A);
        }
        Font f = mc.font;
        g.drawString(f, label, x, y - 11, mecha ? 0x7FF0FF : 0xFFD27A, true);
    }
}
