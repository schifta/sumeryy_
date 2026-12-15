package com.schifta.auroramagias.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.schifta.auroramagias.AuroraMagias;
import com.schifta.auroramagias.net.EstadoCliente;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Velas girando devagar em volta do Gusta: 1 a cada 20% de mana, sempre que o grimório estiver no inventário. */
@EventBusSubscriber(modid = AuroraMagias.MODID, value = Dist.CLIENT)
public final class VelasRender {
    private VelasRender() {
    }

    private static final ItemStack BASE = new ItemStack(Items.CANDLE);

    /** Desenha uma vela com o centro da base na origem. */
    static void desenhar(PoseStack pose, MultiBufferSource buf, boolean divida, int luz) {
        BakedModel m = Minecraft.getInstance().getModelManager().getModel(divida ? AuroraClient.VELA_DIVIDA : AuroraClient.VELA);
        pose.pushPose();
        pose.translate(0, 0.25, 0); // o ItemRenderer centraliza em (8,8,8)/16; a base da vela fica em y=4/16
        Minecraft.getInstance().getItemRenderer().render(BASE, ItemDisplayContext.NONE, false, pose, buf, luz, OverlayTexture.NO_OVERLAY, m);
        pose.popPose();
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || EstadoCliente.VELAS.isEmpty()) return;
        Camera cam = e.getCamera();
        Vec3 c = cam.getPosition();
        float pt = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        PoseStack pose = e.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        double tempo = mc.level.getGameTime() + pt;
        for (var entry : EstadoCliente.VELAS.entrySet()) {
            Entity ent = mc.level.getEntity(entry.getKey());
            if (!(ent instanceof Player p) || p.isInvisible() || p.isSpectator()) continue;
            int n = entry.getValue().velas();
            if (n <= 0) continue;
            boolean divida = entry.getValue().cheia();
            boolean euPrimeiraPessoa = p == mc.player && cam.getEntity() == p && !cam.isDetached();
            double x = Mth.lerp(pt, p.xo, p.getX()), y = Mth.lerp(pt, p.yo, p.getY()), z = Mth.lerp(pt, p.zo, p.getZ());
            double alt = euPrimeiraPessoa ? p.getBbHeight() * 0.55 : p.getBbHeight() * 0.78;
            double raio = euPrimeiraPessoa ? 1.15 : 0.95;
            for (int i = 0; i < n; i++) {
                double ang = tempo * 0.035 + i * (Math.PI * 2 / n);
                double sobe = Math.sin(tempo * 0.08 + i * 1.7) * 0.08;
                pose.pushPose();
                pose.translate(x + Math.cos(ang) * raio - c.x, y + alt + sobe - c.y, z + Math.sin(ang) * raio - c.z);
                pose.scale(0.55f, 0.55f, 0.55f);
                desenhar(pose, buf, divida, 0xF000F0);
                pose.popPose();
            }
        }
        buf.endBatch();
    }
}
