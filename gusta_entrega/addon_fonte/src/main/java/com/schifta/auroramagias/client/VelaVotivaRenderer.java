package com.schifta.auroramagias.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.schifta.auroramagias.pacto.entity.VelaVotivaProjectile;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

/** A Vela Votiva voando, girando no ar. */
public class VelaVotivaRenderer extends EntityRenderer<VelaVotivaProjectile> {
    public VelaVotivaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(VelaVotivaProjectile e, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees((e.idade() + partial) * 25f));
        pose.mulPose(Axis.ZP.rotationDegrees((e.idade() + partial) * 18f));
        pose.scale(0.9f, 0.9f, 0.9f);
        VelasRender.desenhar(pose, buf, false, 0xF000F0);
        pose.popPose();
        super.render(e, yaw, partial, pose, buf, light);
    }

    @Override
    public ResourceLocation getTextureLocation(VelaVotivaProjectile e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
