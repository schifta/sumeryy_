package com.schifta.blacklilysword.deus;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Kit do Deus (ferramentas de moderador, só OP usa): Cetro do Firmamento (bengala), Relógio do Criador e
 * A Própria Terra (pedra que vira meteoro). Ligado ao mod por uma linha no construtor do BlackLilySwordMod:
 * {@code com.schifta.blacklilysword.deus.DeusRegistry.register(modEventBus);}
 */
public final class DeusRegistry {
    public static final String MOD_ID = "blacklilysword";

    private DeusRegistry() {
    }

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);

    public static final DeferredItem<BengalaItem> BENGALA = ITEMS.register("deus_bengala",
            () -> new BengalaItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredItem<RelogioItem> RELOGIO = ITEMS.register("deus_relogio",
            () -> new RelogioItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredItem<PedraItem> PEDRA = ITEMS.register("deus_pedra",
            () -> new PedraItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final DeferredHolder<EntityType<?>, EntityType<MeteorEntity>> METEORO = ENTITIES.register("deus_meteoro",
            () -> EntityType.Builder.<MeteorEntity>of(MeteorEntity::new, MobCategory.MISC)
                    .sized(2.0F, 2.0F).clientTrackingRange(16).updateInterval(1).noSave().build("deus_meteoro"));

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        modBus.addListener(DeusRegistry::addCreative);
        modBus.addListener(DeusNetwork::register);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(BENGALA.get());
            event.accept(RELOGIO.get());
            event.accept(PEDRA.get());
        }
    }
}
