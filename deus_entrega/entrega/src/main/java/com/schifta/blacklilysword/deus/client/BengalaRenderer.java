package com.schifta.blacklilysword.deus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Desenha a bengala (modelo deus_bengala_inner) e, na mão, gira ela pelo cabo durante o floreio e no
 * "parado" (o ponto de giro é onde a mão segura, logo abaixo do globo).
 */
public class BengalaRenderer extends BlockEntityWithoutLevelRenderer {
    /** Ponto da pegada no modelo (em pixels). */
    private static final float GRIP_X = 8F, GRIP_Y = 13F, GRIP_Z = 8F;
    /** Meio da bengala (eixo do giro quando levita) e quanto ela sobe/avança (pixels do modelo). */
    private static final float MID_Y = 3F, LEV_UP = 19F, LEV_FORWARD = 3F;

    public BengalaRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext ctx, @NotNull PoseStack ps,
                             @NotNull MultiBufferSource buffer, int light, int overlay) {
        BakedModel inner = Minecraft.getInstance().getModelManager().getModel(DeusClient.BENGALA_INNER);
        boolean inHand = ctx.firstPerson() || ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
        float angle = inHand ? DeusClient.spinAngle(DeusClient.rendering) : 0F;
        float[] fl = inHand ? DeusClient.floreio(DeusClient.rendering) : null;
        ps.pushPose();
        if (fl != null && ctx.firstPerson()) {
            // Primeira pessoa: a bengala já fica em pé na tela; só sobe um pouco e gira no próprio eixo.
            float lev = fl[0];
            ps.translate(GRIP_X / 16F, (GRIP_Y + (6F + fl[2]) * lev) / 16F, GRIP_Z / 16F);
            ps.mulPose(Axis.YP.rotationDegrees(fl[1]));
            ps.translate(-GRIP_X / 16F, -GRIP_Y / 16F, -GRIP_Z / 16F);
        } else if (fl != null) {
            // Levita na frente da mão: sobe (z do item = para cima com o braço esticado), fica em pé e gira no
            // próprio eixo, como o globo girando.
            float lev = fl[0];
            float cy = GRIP_Y + (MID_Y - GRIP_Y) * lev;
            ps.translate(GRIP_X / 16F, (GRIP_Y - LEV_FORWARD * lev) / 16F, (GRIP_Z + (LEV_UP + fl[2]) * lev) / 16F);
            ps.mulPose(Axis.ZP.rotationDegrees(fl[1]));
            ps.mulPose(Axis.XP.rotationDegrees(90F * lev));
            ps.translate(-GRIP_X / 16F, -cy / 16F, -GRIP_Z / 16F);
        } else if (angle != 0F) {
            ps.translate(GRIP_X / 16F, GRIP_Y / 16F, GRIP_Z / 16F);
            ps.mulPose(Axis.ZP.rotationDegrees(angle));
            ps.translate(-GRIP_X / 16F, -GRIP_Y / 16F, -GRIP_Z / 16F);
        }
        Minecraft.getInstance().getItemRenderer().renderModelLists(inner, stack, light, overlay, ps,
                buffer.getBuffer(Sheets.translucentItemSheet()));
        ps.popPose();
    }
}
