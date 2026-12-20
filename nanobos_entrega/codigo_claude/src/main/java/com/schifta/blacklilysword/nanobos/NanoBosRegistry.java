package com.schifta.blacklilysword.nanobos;

import com.mojang.serialization.Codec;
import com.schifta.blacklilysword.BlackLilySwordMod;
import com.schifta.blacklilysword.registry.ModDataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * NanoBo's, o bracelete do Lumen. Tudo registrado aqui; ligar ao mod com UMA linha no construtor do
 * BlackLilySwordMod: {@code com.schifta.blacklilysword.nanobos.NanoBosRegistry.register(modEventBus);}
 */
public final class NanoBosRegistry {
    private NanoBosRegistry() {
    }

    public static final String MOD_ID = BlackLilySwordMod.MOD_ID;
    /** Energia cheia (unidades internas; o HUD mostra em %). */
    public static final int MAX_ENERGY = 1000;

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MOD_ID);

    /** Forma mostrada agora (NanoForm). Sincronizada, não salva. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> FORM =
            COMPONENTS.registerComponentType("nanobos_form", b -> b.networkSynchronized(ByteBufCodecs.VAR_INT));
    /** Tique (gameTime) em que a forma atual começou a se montar: o cliente escolhe os quadros _m1.._m3. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> MORPH_AT =
            COMPONENTS.registerComponentType("nanobos_morph_at", b -> b.networkSynchronized(ByteBufCodecs.VAR_LONG));
    /** Energia do sol, 0..MAX_ENERGY. Salva e sincronizada. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ENERGY =
            COMPONENTS.registerComponentType("nanobos_energy", b -> b
                    .persistent(Codec.intRange(0, MAX_ENERGY)).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** Bracelete guardado dentro dos punhos do mecha (volta quando o mecha acaba). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> STORED =
            COMPONENTS.registerComponentType("nanobos_stored", b -> b
                    .persistent(ItemContainerContents.CODEC).networkSynchronized(ItemContainerContents.STREAM_CODEC));
    /** Fim do mecha (gameTime), para o HUD dos punhos. Sincronizado. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> MECHA_END =
            COMPONENTS.registerComponentType("nanobos_mecha_end", b -> b
                    .persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    public static final DeferredItem<NanoBosItem> NANOBOS = ITEMS.register("nanobos",
            () -> new NanoBosItem(props().component(ENERGY.get(), MAX_ENERGY)));

    /** Punhos do mecha: entram no lugar do bracelete durante os 60 s (o Better Combat usa outro combo). */
    public static final DeferredItem<NanoBosMechaItem> MECHA = ITEMS.register("nanobos_mecha",
            () -> new NanoBosMechaItem(props()));

    private static Item.Properties props() {
        return new Item.Properties()
                .stacksTo(1)
                .rarity(Rarity.EPIC)
                .component(DataComponents.UNBREAKABLE, new Unbreakable(true))
                .component(ModDataComponents.EDGE_LEVEL.get(), 1);
    }

    public static void register(IEventBus modBus) {
        COMPONENTS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(NanoBosRegistry::addCreative);
        modBus.addListener(NanoBosNetwork::register);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) event.accept(NANOBOS.get());
    }
}
