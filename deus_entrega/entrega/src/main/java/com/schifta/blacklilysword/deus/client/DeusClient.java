package com.schifta.blacklilysword.deus.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.schifta.blacklilysword.deus.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Cliente do kit do Deus: tecla da tela de ajuste, animações de andar/parado com a bengala, o giro da bengala
 * (desenhado pelo BengalaRenderer), o relógio no colete (RelogioLayer) e o meteoro.
 */
public final class DeusClient {
    private DeusClient() {
    }

    static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(DeusRegistry.MOD_ID, path);
    }

    public static final ModelResourceLocation BENGALA_INNER = ModelResourceLocation.standalone(rl("item/deus_bengala_inner"));
    public static final ModelResourceLocation RELOGIO_COLETE = ModelResourceLocation.standalone(rl("item/deus_relogio_colete"));
    public static final ModelResourceLocation CORRENTE_ELO = ModelResourceLocation.standalone(rl("item/deus_corrente_elo"));

    public static final KeyMapping AJUSTE = new KeyMapping("key.blacklilysword.deus_ajuste", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_J, "key.categories.blacklilysword.deus");

    // Animações: nomes, durações e janelas (em tiques) usadas pelo giro e pelos modelos escondidos.
    static final String FLOREIO = "deus_bengala_floreio", ANDAR = "deus_bengala_andar", PARADO = "deus_bengala_parado";
    static final String RELOGIO = "deus_relogio", PEDRA = "deus_pedra";
    static final int PARADO_LOOP = 120, PARADO_DELAY = 60;
    static final int WATCH_IN_HAND_FROM = 9, WATCH_IN_HAND_TO = 52;

    private static boolean animator;
    private static boolean keyWasDown;
    /** /deus_ajuste no chat: abre a tela no próximo tique (depois que o chat fecha). */
    private static boolean pendingOpen;

    /** Estado por jogador (id da entidade). */
    static final class State {
        String action = "";
        long actionStart;
        String idle = "";
        long idleStart;
        int still;
        double lx, lz;
    }

    private static final Map<Integer, State> STATES = new HashMap<>();
    private static final Set<Integer> CARRIERS = new HashSet<>();
    /** Entidade sendo desenhada agora (para o giro da bengala saber de quem é a mão). */
    static Entity rendering;

    static State state(int id) {
        return STATES.computeIfAbsent(id, k -> new State());
    }

    static long now() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0 : mc.level.getGameTime();
    }

    static float partial() {
        return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }

    static void onActionAnim(int entityId, String anim) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        State s = state(entityId);
        s.action = anim;
        s.actionStart = now();
        if (animator && mc.level.getEntity(entityId) instanceof AbstractClientPlayer p) DeusAnimBridge.playAction(p, anim);
    }

    static void setCarriers(List<Integer> ids) {
        CARRIERS.clear();
        CARRIERS.addAll(ids);
    }

    static boolean carriesClock(Player p) {
        if (p == Minecraft.getInstance().player) return DeusEvents.carriesClock(p);
        return CARRIERS.contains(p.getId());
    }

    /** Tique atual da ação (ou -1 se não estiver tocando essa animação). */
    static float actionTime(Entity e, String anim, int length) {
        State s = STATES.get(e.getId());
        if (s == null || !anim.equals(s.action)) return -1;
        float t = now() - s.actionStart + partial();
        return t <= length ? t : -1;
    }

    /** Relógio na mão durante a animação (aparece na mão, some do colete). */
    static boolean watchInHand(Entity e) {
        float t = actionTime(e, RELOGIO, RelogioItem.ANIM_TICKS);
        return t >= WATCH_IN_HAND_FROM && t <= WATCH_IN_HAND_TO;
    }

    /** Ângulo do giro da bengala (graus) para quem está segurando. */
    static float spinAngle(Entity e) {
        if (e == null) return 0;
        State s = STATES.get(e.getId());
        if (s != null && PARADO.equals(s.idle)) {
            float u = ((now() - s.idleStart) + partial()) % PARADO_LOOP;
            if (u >= 64 && u <= 96) return 720F * ease((u - 64) / 32F);
        }
        return 0;
    }

    /** Floreio: quanto a bengala está levitando (0 = na mão, 1 = flutuando) e o giro (graus). Null fora do floreio. */
    static float[] floreio(Entity e) {
        if (e == null) return null;
        float t = actionTime(e, FLOREIO, BengalaItem.FLOREIO_TICKS);
        if (t < 8 || t > 56) return null;
        float lev = t < 16 ? ease((t - 8) / 8F) : t > 48 ? 1 - ease((t - 48) / 8F) : 1F;
        float spin = t < 16 ? 0 : t > 48 ? 360F : 360F * ease((t - 16) / 32F);
        float bob = (float) Math.sin(t * 0.35F) * 0.8F * lev;
        return new float[]{lev, spin, bob};
    }

    private static float ease(float x) {
        x = Math.max(0, Math.min(1, x));
        return (float) (-(Math.cos(Math.PI * x) - 1) / 2);
    }

    // ------------------------------------------------------------------ barramento do mod
    @EventBusSubscriber(modid = DeusRegistry.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        private ModBus() {
        }

        @SubscribeEvent
        public static void setup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                if (ModList.get().isLoaded("playeranimator")) {
                    animator = true;
                    DeusAnimBridge.init();
                }
                // 1 = relógio guardado no bolso (some da mão em terceira pessoa)
                ItemProperties.register(DeusRegistry.RELOGIO.get(), rl("deus_bolso"),
                        (stack, level, entity, seed) -> entity != null && !watchInHand(entity) ? 1F : 0F);
                // 1 = a pedra já foi jogada no rosto (some da mão)
                ItemProperties.register(DeusRegistry.PEDRA.get(), rl("deus_lancada"),
                        (stack, level, entity, seed) -> entity != null
                                && actionTime(entity, PEDRA, PedraItem.ANIM_TICKS) >= PedraItem.FACE_TICK ? 1F : 0F);
            });
        }

        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent event) {
            event.register(AJUSTE);
        }

        @SubscribeEvent
        public static void models(ModelEvent.RegisterAdditional event) {
            event.register(BENGALA_INNER);
            event.register(RELOGIO_COLETE);
            event.register(CORRENTE_ELO);
        }

        @SubscribeEvent
        public static void layers(EntityRenderersEvent.AddLayers event) {
            for (PlayerSkin.Model skin : event.getSkins()) {
                if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new RelogioLayer(renderer));
            }
        }

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(DeusRegistry.METEORO.get(), MeteorRenderer::new);
        }

        @SubscribeEvent
        public static void extensions(RegisterClientExtensionsEvent event) {
            event.registerItem(new IClientItemExtensions() {
                private BengalaRenderer renderer;

                @Override
                public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    if (renderer == null) renderer = new BengalaRenderer();
                    return renderer;
                }
            }, DeusRegistry.BENGALA.get());
        }
    }

    // ------------------------------------------------------------------ barramento do jogo
    @EventBusSubscriber(modid = DeusRegistry.MOD_ID, value = Dist.CLIENT)
    public static final class GameBus {
        private GameBus() {
        }

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) {
                STATES.clear();
                return;
            }
            // Lê a tecla direto do teclado: funciona mesmo se outro mod usar a mesma tecla (conflito em Controles).
            boolean down = false;
            InputConstants.Key key = AJUSTE.getKey();
            if (key.getType() == InputConstants.Type.KEYSYM && key.getValue() != GLFW.GLFW_KEY_UNKNOWN) {
                down = InputConstants.isKeyDown(mc.getWindow().getWindow(), key.getValue());
            }
            if (pendingOpen && mc.screen == null) {
                pendingOpen = false;
                openSettings(mc);
            }
            boolean clicked = AJUSTE.consumeClick();
            if ((down && !keyWasDown) || (clicked && !down)) openSettings(mc);
            keyWasDown = down;
            while (AJUSTE.consumeClick()) { }
            if (!animator) return;
            long now = now();
            for (AbstractClientPlayer p : mc.level.players()) {
                State s = state(p.getId());
                double dx = p.getX() - s.lx, dz = p.getZ() - s.lz;
                s.lx = p.getX();
                s.lz = p.getZ();
                boolean holding = p.getMainHandItem().getItem() instanceof BengalaItem;
                boolean moving = dx * dx + dz * dz > 0.0004;
                s.still = moving ? 0 : s.still + 1;
                String want = "";
                if (holding && !p.isSwimming() && !p.isFallFlying() && !p.isPassenger() && p.onGround() && !p.isShiftKeyDown()) {
                    if (moving && !p.isSprinting()) want = ANDAR;
                    else if (!moving && s.still > PARADO_DELAY) want = PARADO;
                }
                if (!want.equals(s.idle)) {
                    s.idle = want;
                    s.idleStart = now;
                    DeusAnimBridge.playIdle(p, want);
                }
            }
            STATES.keySet().removeIf(id -> mc.level.getEntity(id) == null);
        }

        private static void openSettings(Minecraft mc) {
            if (mc.screen != null) return;
            ItemStack held = mc.player.getMainHandItem();
            if (!(held.getItem() instanceof DeusWeapon)) {
                mc.player.displayClientMessage(Component.translatable("deus.blacklilysword.segure_arma"), true);
                return;
            }
            if (!DeusSettings.isGod(mc.player)) {
                mc.player.displayClientMessage(Component.translatable("deus.blacklilysword.so_op"), true);
                return;
            }
            mc.setScreen(new DeusSettingsScreen(held.copy()));
        }

        @SubscribeEvent
        public static void commands(RegisterClientCommandsEvent event) {
            event.getDispatcher().register(net.minecraft.commands.Commands.literal("deus_ajuste").executes(c -> {
                pendingOpen = true;
                return 1;
            }));
        }

        @SubscribeEvent
        public static void preLiving(RenderLivingEvent.Pre<?, ?> event) {
            rendering = event.getEntity();
        }

        @SubscribeEvent
        public static void postLiving(RenderLivingEvent.Post<?, ?> event) {
            rendering = null;
        }

        @SubscribeEvent
        public static void hand(RenderHandEvent event) {
            rendering = Minecraft.getInstance().player;
        }
    }

    static boolean isLiving(Entity e) {
        return e instanceof LivingEntity;
    }
}
