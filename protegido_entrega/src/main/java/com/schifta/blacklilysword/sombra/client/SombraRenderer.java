package com.schifta.blacklilysword.sombra.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.schifta.blacklilysword.BlackLilySwordMod;
import com.schifta.blacklilysword.config.WeaponConfig;
import com.schifta.blacklilysword.registry.ModItems;
import com.schifta.blacklilysword.sombra.SombraEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Desenha a sombra: o modelo de jogador com a skin do Schifta, escurecida e translúcida,
 * em pose de bloqueio com a Black Lily na mão direita.
 */
public class SombraRenderer extends EntityRenderer<SombraEntity> {

    private static final ResourceLocation SKIN =
            ResourceLocation.fromNamespaceAndPath(BlackLilySwordMod.MOD_ID, "textures/entity/sombra_schifta.png");

    private final PlayerModel<LivingEntity> wide;
    private final PlayerModel<LivingEntity> slim;
    private final ItemRenderer items;
    private ItemStack lily = ItemStack.EMPTY;

    public SombraRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.wide = new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false);
        this.slim = new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        this.items = ctx.getItemRenderer();
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(@NotNull SombraEntity e, float yaw, float partial, @NotNull PoseStack pose,
                       @NotNull MultiBufferSource buffers, int light) {
        PlayerModel<LivingEntity> model = WeaponConfig.get("sombra.slim") > 0 ? slim : wide;
        posar(model);

        pose.pushPose();
        // Mesma base do LivingEntityRenderer: gira para onde a sombra olha e vira o modelo de cabeça para cima.
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - e.getYRot()));
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);

        int a = Mth.clamp((int) (WeaponConfig.get("sombra.alpha") * 255), 0, 255);
        int c = Mth.clamp((int) (WeaponConfig.get("sombra.brightness") * 255), 0, 255);
        int color = FastColor.ARGB32.color(a, c, c, c);
        model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(SKIN)), light, OverlayTexture.NO_OVERLAY, color);

        // A Black Lily na mão direita (igual ao ItemInHandLayer do jogo).
        if (lily.isEmpty()) lily = new ItemStack(ModItems.BLACK_LILY_SWORD.get());
        pose.pushPose();
        model.translateToHand(HumanoidArm.RIGHT, pose);
        pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        pose.translate(1.0F / 16.0F, 0.125F, -0.625F);
        items.renderStatic(lily, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, light, OverlayTexture.NO_OVERLAY,
                pose, buffers, e.level(), e.getId());
        pose.popPose();

        pose.popPose();
        super.render(e, yaw, partial, pose, buffers, light);
    }

    /**
     * Pose de bloqueio: braço direito erguido à frente com a espada atravessada,
     * braço esquerdo apoiando, pernas abertas. Ângulos em radianos; ajustar depois do teste no jogo.
     */
    private static void posar(PlayerModel<LivingEntity> m) {
        m.setAllVisible(true);
        m.head.setRotation(0.15F, 0.0F, 0.0F);
        m.body.setRotation(0.1F, 0.0F, 0.0F);
        m.rightArm.setRotation(-1.35F, -0.45F, 0.0F);
        m.leftArm.setRotation(-1.0F, 0.55F, 0.0F);
        m.rightLeg.setRotation(0.35F, 0.0F, 0.08F);
        m.leftLeg.setRotation(-0.4F, 0.0F, -0.08F);
        m.hat.copyFrom(m.head);
        m.jacket.copyFrom(m.body);
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftSleeve.copyFrom(m.leftArm);
        m.rightPants.copyFrom(m.rightLeg);
        m.leftPants.copyFrom(m.leftLeg);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull SombraEntity e) {
        return SKIN;
    }
}
