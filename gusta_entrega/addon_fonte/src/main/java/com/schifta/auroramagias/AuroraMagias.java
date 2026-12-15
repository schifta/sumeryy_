package com.schifta.auroramagias;

import com.mojang.logging.LogUtils;
import com.schifta.auroramagias.gusta.GustaEvents;
import com.schifta.auroramagias.net.AuroraNet;
import com.schifta.auroramagias.pacto.PactoRegistry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * Magias de Aurora: escolas e magias novas para o Iron's Spells.
 * Primeira escola: Pacto, usada pelo grimório do Gusta (item do mod blacklilysword).
 */
@Mod(AuroraMagias.MODID)
public class AuroraMagias {
    public static final String MODID = "aurora_magias";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AuroraMagias(IEventBus modBus, ModContainer container) {
        PactoRegistry.register(modBus);
        modBus.addListener(AuroraNet::register);
        container.registerConfig(ModConfig.Type.SERVER, PactoConfig.SPEC, "aurora_magias-server.toml");
        GustaEvents.register(NeoForge.EVENT_BUS);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
