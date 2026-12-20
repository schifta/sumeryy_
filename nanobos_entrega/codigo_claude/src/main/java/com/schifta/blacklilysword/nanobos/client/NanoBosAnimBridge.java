package com.schifta.blacklilysword.nanobos.client;

import com.schifta.blacklilysword.nanobos.NanoBosRegistry;
import dev.kosmx.playerAnim.api.IPlayable;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

/** Única classe do NanoBo's que toca o playerAnimator (camada 3000, acima do Better Combat). */
final class NanoBosAnimBridge {
    private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath(NanoBosRegistry.MOD_ID, "nanobos_action");

    private NanoBosAnimBridge() {
    }

    static void init() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER, 3000, p -> new ModifierLayer<>());
    }

    @SuppressWarnings("unchecked")
    static void play(AbstractClientPlayer player, String anim) {
        IAnimation data = PlayerAnimationAccess.getPlayerAssociatedData(player).get(LAYER);
        if (!(data instanceof ModifierLayer<?> raw)) return;
        ModifierLayer<IAnimation> layer = (ModifierLayer<IAnimation>) raw;
        if (anim.isEmpty()) {
            if (layer.getAnimation() != null) layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(4, Ease.INOUTSINE), null);
            return;
        }
        IPlayable playable = PlayerAnimationRegistry.getAnimation(ResourceLocation.fromNamespaceAndPath(NanoBosRegistry.MOD_ID, anim));
        if (!(playable instanceof KeyframeAnimation keyframes)) return;   // animação ainda não existe: ignora
        KeyframeAnimationPlayer kp = new KeyframeAnimationPlayer(keyframes);
        kp.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL)
                .setFirstPersonConfiguration(new FirstPersonConfiguration(true, true, true, true));
        layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(3, Ease.INOUTSINE), kp);
    }
}
