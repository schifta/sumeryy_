package com.schifta.blacklilysword.deus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Relógio do Criador sempre à vista: relógio de bolso no bolso esquerdo do colete, com a corrente de ouro presa
 * no botão do meio. Aparece com o relógio em qualquer lugar do inventário; some do colete enquanto está na mão
 * durante a animação de usar.
 */
public class RelogioLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    // Posições em pixels no espaço do tronco (origem no pescoço, y para baixo, frente = -z).
    private static final float POCKET_X = 2.4F, POCKET_Y = 8.7F, FRONT_Z = -2.55F;   // bolso esquerdo do colete do CPM do Deus (x 1.45..3.35, y 8.6, frente -2.4)
    private static final float BUTTON_X = 0.4F, BUTTON_Y = 7.7F;   // botão do meio do colete (y 7.3..8.14)
    private static final float WATCH_SCALE = 0.19F, LINK_SCALE = 0.045F;
    private static final int LINKS = 10;

    public RelogioLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    private static void draw(ModelResourceLocation id, PoseStack ps, MultiBufferSource buffer, int light) {
        BakedModel m = Minecraft.getInstance().getModelManager().getModel(id);
        Minecraft.getInstance().getItemRenderer().renderModelLists(m, ItemStack.EMPTY, light, OverlayTexture.NO_OVERLAY, ps,
                buffer.getBuffer(Sheets.translucentItemSheet()));
    }

    @Override
    public void render(@NotNull PoseStack ps, @NotNull MultiBufferSource buffer, int light, @NotNull AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (player.isInvisible() || !DeusClient.carriesClock(player) || DeusClient.watchInHand(player)) return;
        ps.pushPose();
        getParentModel().body.translateAndRotate(ps);

        // relógio no bolso (metade de cima para fora), mostrador para a frente
        float sway = Mth.sin(ageInTicks * 0.09F) * 2.0F * Math.min(1F, limbSwingAmount * 2F);
        ps.pushPose();
        ps.translate(POCKET_X / 16F, POCKET_Y / 16F, FRONT_Z / 16F);
        ps.mulPose(Axis.YP.rotationDegrees(180F));
        ps.mulPose(Axis.ZP.rotationDegrees(180F + sway));    // y do modelo para cima
        ps.scale(WATCH_SCALE, WATCH_SCALE, WATCH_SCALE);
        ps.translate(-0.5F, -0.5F, -0.5F);
        draw(DeusClient.RELOGIO_COLETE, ps, buffer, light);
        ps.popPose();

        // corrente: curva caída do botão até o relógio
        float ax = BUTTON_X, ay = BUTTON_Y, bx = POCKET_X - 0.2F, by = POCKET_Y - 1.1F;
        float cx = (ax + bx) / 2F, cy = Math.max(ay, by) + 1.4F + sway * 0.1F;
        for (int i = 0; i <= LINKS; i++) {
            float t = i / (float) LINKS, u = 1 - t;
            float x = u * u * ax + 2 * u * t * cx + t * t * bx;
            float y = u * u * ay + 2 * u * t * cy + t * t * by;
            ps.pushPose();
            ps.translate(x / 16F, y / 16F, (FRONT_Z - 0.05F) / 16F);
            ps.mulPose(Axis.ZP.rotationDegrees(i % 2 == 0 ? 0F : 45F));
            ps.scale(LINK_SCALE, LINK_SCALE, LINK_SCALE);
            ps.translate(-0.5F, -0.5F, -0.5F);
            draw(DeusClient.CORRENTE_ELO, ps, buffer, light);
            ps.popPose();
        }
        ps.popPose();
    }
}
