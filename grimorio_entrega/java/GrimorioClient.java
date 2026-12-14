package com.schifta.blacklilysword.grimorio.client;

import com.schifta.blacklilysword.BlackLilySwordMod;
import com.schifta.blacklilysword.client.ModArmPoses;
import com.schifta.blacklilysword.grimorio.GrimorioEvents;
import com.schifta.blacklilysword.grimorio.GrimorioItem;
import com.schifta.blacklilysword.grimorio.GrimorioRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Cliente do Grimório: modelos por modo, pose dos braços, livro e astros no corpo, clique esquerdo e barra de carga. */
public final class GrimorioClient {

    private GrimorioClient() {
    }

    static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(BlackLilySwordMod.MOD_ID, path);
    }

    static final ModelResourceLocation[] BOOK = {
            ModelResourceLocation.standalone(rl("item/grimorio_aberto")),
            ModelResourceLocation.standalone(rl("item/grimorio_aberto_solar")),
            ModelResourceLocation.standalone(rl("item/grimorio_aberto_lunar"))};
    static final ModelResourceLocation SUN = ModelResourceLocation.standalone(rl("item/astro_sol"));
    static final ModelResourceLocation MOON = ModelResourceLocation.standalone(rl("item/astro_lua"));

    /** Jogadores com o grimório no inventário: id da entidade -> {modo, tique em que expira}. */
    static final java.util.Map<Integer, long[]> ASTROS = new java.util.HashMap<>();

    public static void onAstro(int entityId, int mode) {
        Minecraft mc = Minecraft.getInstance();
        long now = mc.level != null ? mc.level.getGameTime() : 0L;
        if (mode < 0) ASTROS.remove(entityId);
        else ASTROS.put(entityId, new long[]{mode, now + 100});
    }

    /** Eclipse visível: id da entidade -> {tique de início, tique de fim}. */
    static final java.util.Map<Integer, long[]> ECLIPSE = new java.util.HashMap<>();

    public static void onEclipse(int entityId, int ticks) {
        Minecraft mc = Minecraft.getInstance();
        long now = mc.level != null ? mc.level.getGameTime() : 0L;
        ECLIPSE.put(entityId, new long[]{now, now + ticks});
    }

    /** 0..1: quanto o Sol e a Lua já foram para a frente (sobe no início, desce no fim). */
    static float eclipseAmount(int entityId, float partial) {
        long[] e = ECLIPSE.get(entityId);
        Minecraft mc = Minecraft.getInstance();
        if (e == null || mc.level == null) return 0.0F;
        float t = mc.level.getGameTime() + partial;
        if (t > e[1] + 10) {
            ECLIPSE.remove(entityId);
            return 0.0F;
        }
        float in = Mth.clamp((t - e[0]) / 10.0F, 0.0F, 1.0F);
        float out = Mth.clamp((e[1] + 10 - t) / 10.0F, 0.0F, 1.0F);
        return Math.min(in, out);
    }

    /** Modo do grimório que esse jogador carrega (-1 = não carrega). O próprio jogador olha o inventário direto. */
    static int carriedMode(net.minecraft.world.entity.player.Player p) {
        Minecraft mc = Minecraft.getInstance();
        if (p == mc.player) {
            ItemStack s = GrimorioEvents.find(p);
            return s.isEmpty() ? -1 : GrimorioItem.mode(s);
        }
        if (p.getMainHandItem().getItem() instanceof GrimorioItem) return GrimorioItem.mode(p.getMainHandItem());
        long[] e = ASTROS.get(p.getId());
        long now = mc.level != null ? mc.level.getGameTime() : 0L;
        if (e == null || now > e[1]) return -1;
        return (int) e[0];
    }

    @EventBusSubscriber(modid = BlackLilySwordMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBus {
        private ModBus() {
        }

        @SubscribeEvent
        public static void setup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> ItemProperties.register(GrimorioRegistry.GRIMORIO.get(), rl("grimorio_mode"),
                    (stack, level, entity, seed) -> GrimorioItem.mode(stack) / 2.0F));
        }

        @SubscribeEvent
        public static void onRegisterModels(ModelEvent.RegisterAdditional event) {
            for (ModelResourceLocation m : BOOK) event.register(m);
            event.register(SUN);
            event.register(MOON);
        }

        @SubscribeEvent
        public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
            event.registerItem(new IClientItemExtensions() {
                @Override
                public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                    return hand == InteractionHand.MAIN_HAND ? ModArmPoses.GRIMORIO_HOLD.getValue() : null;
                }
            }, GrimorioRegistry.GRIMORIO.get());
        }

        @SubscribeEvent
        public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
            for (PlayerSkin.Model skin : event.getSkins()) {
                if (event.getSkin(skin) instanceof PlayerRenderer renderer) {
                    renderer.addLayer(new GrimorioLayer(renderer));
                }
            }
        }

        @SubscribeEvent
        public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
            event.registerAboveAll(rl("grimorio_charge"), GrimorioClient::renderHud);
        }
    }

    static int holdTicks;
    static final int RAY_DELAY = 8;

    @EventBusSubscriber(modid = BlackLilySwordMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static final class GameBus {
        private GameBus() {
        }

        /** Clique esquerdo segurado no Modo Solar: depois de RAY_DELAY tiques vira o Raio Solar. */
        @SubscribeEvent
        public static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            ItemStack s = mc.player.getMainHandItem();
            boolean solar = s.getItem() instanceof GrimorioItem && GrimorioItem.mode(s) == GrimorioItem.SOLAR;
            if (solar && mc.screen == null && mc.options.keyAttack.isDown() && !mc.player.isShiftKeyDown()) {
                holdTicks++;
                if (holdTicks >= RAY_DELAY && holdTicks % 3 == 0) {
                    PacketDistributor.sendToServer(new GrimorioEvents.RayPayload(true));
                }
            } else {
                holdTicks = 0;
            }
        }

        /** Clique esquerdo com o grimório: lança o ataque do modo em vez de bater. */
        @SubscribeEvent
        public static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
            if (!event.isAttack() || event.getHand() != InteractionHand.MAIN_HAND) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || !(mc.player.getMainHandItem().getItem() instanceof GrimorioItem)) return;
            event.setCanceled(true);
            event.setSwingHand(true);
            if (holdTicks >= RAY_DELAY) return;   // segurando no Solar: é o Raio Solar, não o corte
            PacketDistributor.sendToServer(new GrimorioEvents.CastPayload(mc.player.isShiftKeyDown()));
        }
    }

    /** Barra da Carga Celestial em cima da hotbar, com o nome do modo. */
    static void renderHud(GuiGraphics g, net.minecraft.client.DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        ItemStack stack = mc.player.getMainHandItem();
        if (!(stack.getItem() instanceof GrimorioItem)) return;
        int mode = GrimorioItem.mode(stack);
        int charge = GrimorioItem.charge(stack);
        int w = 82, h = 5;
        int x = g.guiWidth() / 2 - w / 2;
        int y = g.guiHeight() - 59;
        if (mc.player.isCreative()) y += 16;
        int col = mode == GrimorioItem.SOLAR ? 0xFFFFA030 : mode == GrimorioItem.LUNAR ? 0xFF80E0FF : 0xFFC890FF;
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xC0101018);
        g.fill(x, y, x + Math.round(w * charge / 100.0F), y + h, col);
        if (charge >= 100) {
            long t = mc.level != null ? mc.level.getGameTime() : 0L;
            int a = (int) (80 + 80 * Mth.sin(t * 0.3F));
            g.fill(x, y, x + w, y + h, (a << 24) | 0xFFFFFF);
        }
        Component label = Component.translatable("message.blacklilysword.grimorio_mode_" + GrimorioItem.modeKey(mode))
                .append(" " + charge + "%");
        g.drawCenteredString(mc.font, label, g.guiWidth() / 2, y - 10, col & 0xFFFFFF);
    }
}
