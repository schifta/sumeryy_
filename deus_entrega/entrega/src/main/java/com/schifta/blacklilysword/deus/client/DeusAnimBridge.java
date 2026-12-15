package com.schifta.blacklilysword.deus.client;

import com.schifta.blacklilysword.deus.DeusRegistry;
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

/**
 * Única classe do kit do Deus que toca o playerAnimator (só carregada se ele estiver instalado).
 * Camada 3000: ações (floreio, relógio, pedra), acima do Better Combat. Camada 1500: andar/parado com a bengala.
 */
final class DeusAnimBridge {
    private static final ResourceLocation ACTION = ResourceLocation.fromNamespaceAndPath(DeusRegistry.MOD_ID, "deus_action");
    private static final ResourceLocation IDLE = ResourceLocation.fromNamespaceAndPath(DeusRegistry.MOD_ID, "deus_idle");

    private DeusAnimBridge() {
    }

    static void init() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(ACTION, 3000, p -> new ModifierLayer<>());
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(IDLE, 1500, p -> new ModifierLayer<>());
    }

    static void playAction(AbstractClientPlayer p, String anim) {
        play(p, ACTION, anim, 3, true);
    }

    static void playIdle(AbstractClientPlayer p, String anim) {
        play(p, IDLE, anim, 6, false);
    }

    @SuppressWarnings("unchecked")
    private static void play(AbstractClientPlayer player, ResourceLocation layerId, String anim, int fade, boolean firstPerson) {
        IAnimation data = PlayerAnimationAccess.getPlayerAssociatedData(player).get(layerId);
        if (!(data instanceof ModifierLayer<?> raw)) return;
        ModifierLayer<IAnimation> layer = (ModifierLayer<IAnimation>) raw;
        if (anim.isEmpty()) {
            if (layer.getAnimation() != null) layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(fade, Ease.INOUTSINE), null);
            return;
        }
        IPlayable playable = PlayerAnimationRegistry.getAnimation(ResourceLocation.fromNamespaceAndPath(DeusRegistry.MOD_ID, anim));
        if (!(playable instanceof KeyframeAnimation keyframes)) return;
        KeyframeAnimationPlayer kp = new KeyframeAnimationPlayer(keyframes);
        // Andar/parado não mexe na primeira pessoa (vanilla); as ações aparecem nela.
        kp.setFirstPersonMode(firstPerson ? FirstPersonMode.THIRD_PERSON_MODEL : FirstPersonMode.VANILLA)
                .setFirstPersonConfiguration(new FirstPersonConfiguration(true, true, true, true));
        layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(fade, Ease.INOUTSINE), kp);
    }
}
