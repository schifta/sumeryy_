package com.schifta.blacklilysword.sombra.client;

import com.schifta.blacklilysword.BlackLilySwordMod;
import com.schifta.blacklilysword.sombra.SombraRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = BlackLilySwordMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SombraClient {

    private SombraClient() {
    }

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SombraRegistry.SOMBRA.get(), SombraRenderer::new);
    }
}
