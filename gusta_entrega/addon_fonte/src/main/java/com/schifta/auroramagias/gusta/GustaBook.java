package com.schifta.auroramagias.gusta;

import com.schifta.auroramagias.PactoConfig;
import com.schifta.auroramagias.pacto.PactoRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** O grimório do Gusta é um item do blacklilysword: aqui ele é achado pelo id, sem depender do código daquele mod. */
public final class GustaBook {
    private GustaBook() {
    }

    public static final ResourceLocation ITEM_ID = ResourceLocation.fromNamespaceAndPath("blacklilysword", "grimorio_gusta");
    /** Nível das armas do blacklilysword (1-5), o mesmo da Bigorna/Mesa de Ritual. */
    public static final ResourceLocation NIVEL_ID = ResourceLocation.fromNamespaceAndPath("blacklilysword", "edge_level");

    private static Item item;
    private static DataComponentType<?> nivelTipo;
    private static boolean procurouNivel;

    public static boolean is(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (item == null) {
            item = BuiltInRegistries.ITEM.getOptional(ITEM_ID).orElse(null);
            if (item == null) return false;
        }
        return stack.is(item);
    }

    public static int nivel(ItemStack stack) {
        if (!procurouNivel) {
            procurouNivel = true;
            nivelTipo = BuiltInRegistries.DATA_COMPONENT_TYPE.get(NIVEL_ID);
        }
        if (nivelTipo == null) return 1;
        Object v = stack.get(nivelTipo);
        return v instanceof Integer i ? Math.max(1, Math.min(5, i)) : 1;
    }

    /** Mão em que está o grimório (principal primeiro), ou null. */
    @Nullable
    public static InteractionHand mao(Player p) {
        if (is(p.getMainHandItem())) return InteractionHand.MAIN_HAND;
        if (is(p.getOffhandItem())) return InteractionHand.OFF_HAND;
        return null;
    }

    /** Grimório em qualquer lugar do inventário (para as velas). */
    public static boolean noInventario(Player p) {
        if (mao(p) != null) return true;
        for (ItemStack s : p.getInventory().items) if (is(s)) return true;
        return false;
    }

    public record Pagina(Supplier<AbstractSpell> spell, ModConfigSpec.IntValue nivel) {
    }

    /** Ordem das magias na roda. */
    public static List<Pagina> paginas() {
        return List.of(
                new Pagina(PactoRegistry.CORRENTES, PactoConfig.NV_CORRENTES),
                new Pagina(PactoRegistry.ESCUDO, PactoConfig.NV_ESCUDO),
                new Pagina(PactoRegistry.VELA, PactoConfig.NV_VELA),
                new Pagina(PactoRegistry.PAGAMENTO, PactoConfig.NV_PAGAMENTO),
                new Pagina(PactoRegistry.BRACO, PactoConfig.NV_BRACO),
                new Pagina(PactoRegistry.PASSO, PactoConfig.NV_PASSO),
                new Pagina(PactoRegistry.OLHO, PactoConfig.NV_OLHO),
                new Pagina(PactoRegistry.COBRANCA, PactoConfig.NV_COBRANCA),
                new Pagina(PactoRegistry.ABERTURA, PactoConfig.NV_ABERTURA));
    }

    public static List<AbstractSpell> liberadas(int nivelLivro) {
        List<AbstractSpell> out = new ArrayList<>();
        for (Pagina p : paginas()) if (nivelLivro >= p.nivel().get()) out.add(p.spell().get());
        return out;
    }
}
