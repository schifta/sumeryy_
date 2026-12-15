package com.schifta.auroramagias.client;

import com.schifta.auroramagias.AuroraMagias;
import com.schifta.auroramagias.gusta.GustaBook;
import com.schifta.auroramagias.net.AtaquePayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Botão esquerdo com o grimório na mão principal = Chama das Almas (segurar continua atirando). */
@EventBusSubscriber(modid = AuroraMagias.MODID, value = Dist.CLIENT)
public final class ClientInput {
    private ClientInput() {
    }

    private static int espera = 0;

    @SubscribeEvent
    public static void clique(InputEvent.InteractionKeyMappingTriggered e) {
        Minecraft mc = Minecraft.getInstance();
        if (!e.isAttack() || mc.player == null || !GustaBook.is(mc.player.getMainHandItem())) return;
        e.setCanceled(true);
        e.setSwingHand(false);
        if (espera <= 0) {
            PacketDistributor.sendToServer(new AtaquePayload());
            espera = 4;
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (espera > 0) espera--;
        if (mc.player == null || mc.screen != null || !GustaBook.is(mc.player.getMainHandItem())) return;
        if (mc.options.keyAttack.isDown() && espera <= 0) {
            PacketDistributor.sendToServer(new AtaquePayload());
            espera = 4; // o servidor controla o ritmo de verdade (0,7 s)
        }
    }
}
