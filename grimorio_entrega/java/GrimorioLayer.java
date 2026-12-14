package com.schifta.blacklilysword.grimorio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.schifta.blacklilysword.config.WeaponConfig;
import com.schifta.blacklilysword.grimorio.GrimorioItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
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

import java.util.HashMap;
import java.util.Map;

/**
 * Livro aberto preso ao torso (só com o grimório na mão) e o Sol e a Lua acima dos ombros, que aparecem sempre que
 * o dono tem o grimório no inventário. O astro do modo ativo cresce devagar. Animação só por transformação
 * (o Sol gira, a Lua balança, os dois flutuam e orbitam de leve): nada de textura animada.
 */
public class GrimorioLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    private static final Map<Integer, float[]> SCALES = new HashMap<>();

    public GrimorioLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    private static BakedModel model(ModelResourceLocation id) {
        return Minecraft.getInstance().getModelManager().getModel(id);
    }

    private static void draw(BakedModel m, ItemStack stack, PoseStack ps, MultiBufferSource buffer, int light) {
        Minecraft.getInstance().getItemRenderer().renderModelLists(m, stack, light, OverlayTexture.NO_OVERLAY, ps,
                buffer.getBuffer(Sheets.translucentItemSheet()));
    }

    @Override
    public void render(@NotNull PoseStack ps, @NotNull MultiBufferSource buffer, int light, @NotNull AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (player.isInvisible()) return;
        int mode = GrimorioClient.carriedMode(player);
        if (mode < 0) {
            SCALES.remove(player.getId());
            return;
        }
        ItemStack held = player.getMainHandItem();
        boolean holding = held.getItem() instanceof GrimorioItem;
        float astro = (float) WeaponConfig.get("grimorio.astro_scale");

        ps.pushPose();
        getParentModel().body.translateAndRotate(ps);
        ps.mulPose(Axis.XP.rotationDegrees(180.0F));     // y para cima, frente do corpo = +z

        if (holding) {
            float bookScale = (float) WeaponConfig.get("grimorio.book_scale");
            float bob = Mth.sin(ageInTicks * 0.08F) * 0.35F;
            ps.pushPose();
            ps.translate(0.0F, ((float) WeaponConfig.get("grimorio.book_up") + bob) / 16.0F,
                    (float) WeaponConfig.get("grimorio.book_forward") / 16.0F);
            ps.mulPose(Axis.XP.rotationDegrees(-12.0F));
            ps.mulPose(Axis.YP.rotationDegrees(180.0F));
            ps.scale(bookScale, bookScale, bookScale);
            ps.translate(-8.0F / 16.0F, -8.0F / 16.0F, -7.6F / 16.0F);
            draw(model(GrimorioClient.BOOK[mode]), held, ps, buffer, light);
            ps.popPose();
        }

        float tSun = mode == GrimorioItem.SOLAR ? 1.6F : mode == GrimorioItem.LUNAR ? 0.55F : 1.0F;
        float tMoon = mode == GrimorioItem.LUNAR ? 1.6F : mode == GrimorioItem.SOLAR ? 0.55F : 1.0F;
        float[] cur = SCALES.computeIfAbsent(player.getId(), k -> new float[]{tSun, tMoon});
        cur[0] += (tSun - cur[0]) * 0.08F;
        cur[1] += (tMoon - cur[1]) * 0.08F;
        int full = LightTexture.FULL_BRIGHT;
        // Sol: gira devagar no próprio eixo. Lua: balança como um pêndulo.
        float sunSpin = (ageInTicks * 2.0F) % 360.0F;
        float moonRock = Mth.sin(ageInTicks * 0.07F) * 14.0F;
        // Eclipse: os dois vão para a frente do Pietro, alinhados: Sol atrás, Lua na frente
        float ec = GrimorioClient.eclipseAmount(player.getId(), partialTick);
        drawAstro(GrimorioClient.SUN, held, ps, buffer, full, -1, Mth.lerp(ec, cur[0], 1.3F), astro, ageInTicks, 0.0F,
                Mth.lerp(ec, 15.0F, 0.0F), sunSpin * (1 + ec * 3), ec, 16.0F);
        drawAstro(GrimorioClient.MOON, held, ps, buffer, full, 1, Mth.lerp(ec, cur[1], 1.1F), astro, ageInTicks, 2.1F,
                Mth.lerp(ec, -15.0F, 0.0F), moonRock * (1 - ec), ec, 26.0F);
        ps.popPose();
    }

    private static void drawAstro(ModelResourceLocation id, ItemStack stack, PoseStack ps, MultiBufferSource buffer, int light,
                                  int side, float s, float base, float age, float phase, float yaw, float roll, float ec, float frontZ) {
        float bob = Mth.sin(age * 0.1F + phase) * 0.8F * (1 - ec);
        float orbitX = Mth.cos(age * 0.045F + phase) * 0.7F * (1 - ec);
        float orbitZ = Mth.sin(age * 0.045F + phase) * 0.7F * (1 - ec);
        float x = Mth.lerp(ec, side * (8.0F + 4.5F * s), 0.0F) + orbitX;
        float y = Mth.lerp(ec, 7.0F + 4.0F * s, 9.0F) + bob;
        float z = Mth.lerp(ec, 1.0F, frontZ) + orbitZ;
        ps.pushPose();
        ps.translate(x / 16.0F, y / 16.0F, z / 16.0F);
        ps.mulPose(Axis.YP.rotationDegrees(yaw + Mth.sin(age * 0.05F + phase) * 8.0F));
        ps.mulPose(Axis.ZP.rotationDegrees(roll));
        float k = s * base;
        ps.scale(k, k, k);
        ps.translate(-0.5F, -0.5F, -0.5F);
        draw(model(id), stack, ps, buffer, light);
        ps.popPose();
    }
}
