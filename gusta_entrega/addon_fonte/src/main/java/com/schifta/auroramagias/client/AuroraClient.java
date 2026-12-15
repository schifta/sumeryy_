package com.schifta.auroramagias.client;

import com.schifta.auroramagias.AuroraMagias;
import com.schifta.auroramagias.gusta.GustaBook;
import com.schifta.auroramagias.net.EstadoCliente;
import com.schifta.auroramagias.pacto.PactoRegistry;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Registro do lado do cliente: desenhos das magias, velas, barra da Dívida e o "estado" do modelo do grimório. */
@EventBusSubscriber(modid = AuroraMagias.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class AuroraClient {
    private AuroraClient() {
    }

    public static final ModelResourceLocation VELA = ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath("blacklilysword", "item/vela_gusta"));
    public static final ModelResourceLocation VELA_DIVIDA = ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath("blacklilysword", "item/vela_gusta_divida"));

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(PactoRegistry.CHAMA_ALMA.get(), NoopRenderer::new);
        e.registerEntityRenderer(PactoRegistry.VELA_VOTIVA.get(), VelaVotivaRenderer::new);
    }

    @SubscribeEvent
    public static void modelos(ModelEvent.RegisterAdditional e) {
        e.register(VELA);
        e.register(VELA_DIVIDA);
    }

    @SubscribeEvent
    public static void hud(RegisterGuiLayersEvent e) {
        e.registerAbove(VanillaGuiLayers.HOTBAR, AuroraMagias.id("divida"), DividaHud::render);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> {
            Item livro = BuiltInRegistries.ITEM.getOptional(GustaBook.ITEM_ID).orElse(null);
            if (livro == null) return;
            // "vazio": 0 = mana cheia ... 1 = sem mana (vela do livro apagada)
            ItemProperties.register(livro, AuroraMagias.id("vazio"), (stack, level, entity, seed) -> {
                int velas = velas(entity);
                if (velas < 0) return 0f;
                return switch (velas) {
                    case 0 -> 1f;
                    case 1 -> 0.75f;
                    case 2 -> 0.5f;
                    case 3 -> 0.25f;
                    default -> 0f;
                };
            });
            ItemProperties.register(livro, AuroraMagias.id("divida"), (stack, level, entity, seed) -> {
                if (entity == null) return 0f;
                if (entity == Minecraft.getInstance().player) return EstadoCliente.divida >= 100f ? 1f : 0f;
                EstadoCliente.Velas v = EstadoCliente.VELAS.get(entity.getId());
                return v != null && v.cheia() ? 1f : 0f;
            });
        });
    }

    /** Velas (0-5) de quem segura; -1 se não dá para saber (chão, moldura...). */
    public static int velas(LivingEntity entity) {
        if (entity == null) return -1;
        if (entity == Minecraft.getInstance().player) {
            Player p = (Player) entity;
            double max = p.getAttributeValue(AttributeRegistry.MAX_MANA);
            if (max <= 0) return 0;
            return Math.max(0, Math.min(5, (int) Math.floor(ClientMagicData.getPlayerMana() / max * 5 + 1e-4)));
        }
        EstadoCliente.Velas v = EstadoCliente.VELAS.get(entity.getId());
        return v == null ? -1 : v.velas();
    }
}
