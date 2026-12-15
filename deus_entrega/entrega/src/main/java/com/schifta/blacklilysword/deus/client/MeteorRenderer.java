package com.schifta.blacklilysword.deus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.schifta.blacklilysword.deus.DeusRegistry;
import com.schifta.blacklilysword.deus.MeteorEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.InventoryMenu;
import org.jetbrains.annotations.NotNull;

/** O meteoro é a própria pedra, grande, girando e brilhando enquanto cai. */
public class MeteorRenderer extends EntityRenderer<MeteorEntity> {
    private final ItemRenderer items;
    private ItemStack stack;

    public MeteorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.items = ctx.getItemRenderer();
    }

    @Override
    public void render(@NotNull MeteorEntity e, float yaw, float partial, @NotNull PoseStack ps, @NotNull MultiBufferSource buffer, int light) {
        if (stack == null) stack = new ItemStack(DeusRegistry.PEDRA.get());
        float t = e.tickCount + partial;
        ps.pushPose();
        ps.translate(0, 1.0, 0);
        ps.mulPose(Axis.YP.rotationDegrees(e.spinOffset() + t * 9F));
        ps.mulPose(Axis.XP.rotationDegrees(t * 14F));
        ps.scale(4.5F, 4.5F, 4.5F);
        items.renderStatic(stack, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ps, buffer, e.level(), e.getId());
        ps.popPose();
        super.render(e, yaw, partial, ps, buffer, light);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull MeteorEntity e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
