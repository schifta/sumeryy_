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

    public BengalaRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext ctx, @NotNull PoseStack ps,
                             @NotNull MultiBufferSource buffer, int light, int overlay) {
        BakedModel inner = Minecraft.getInstance().getModelManager().getModel(DeusClient.BENGALA_INNER);
        float angle = ctx.firstPerson() || ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND ? DeusClient.spinAngle(DeusClient.rendering) : 0F;
        ps.pushPose();
        if (angle != 0F) {
            ps.translate(GRIP_X / 16F, GRIP_Y / 16F, GRIP_Z / 16F);
            ps.mulPose(Axis.ZP.rotationDegrees(angle));
            ps.translate(-GRIP_X / 16F, -GRIP_Y / 16F, -GRIP_Z / 16F);
        }
        Minecraft.getInstance().getItemRenderer().renderModelLists(inner, stack, light, overlay, ps,
                buffer.getBuffer(Sheets.translucentItemSheet()));
        ps.popPose();
    }
}
