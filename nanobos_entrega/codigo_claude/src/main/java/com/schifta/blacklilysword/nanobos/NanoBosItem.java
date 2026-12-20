package com.schifta.blacklilysword.nanobos;

import com.schifta.blacklilysword.item.WeaponStats;
import com.schifta.blacklilysword.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * O bracelete. A cada golpe as placas viram uma forma (escudo, chave, escudo, pistão, bloco); parado ~3 s volta
 * ao bracelete. Segurar o botão direito = defesa com escudo. Agachado + botão direito com energia cheia = mecha.
 * A energia enche no sol (em qualquer lugar do inventário).
 */
public class NanoBosItem extends SwordItem {
    public static final int MAX_LEVEL = 5;

    public NanoBosItem(Properties p) {
        super(Tiers.NETHERITE, p);
    }

    public static int getLevel(ItemStack stack) {
        Integer level = stack.get(ModDataComponents.EDGE_LEVEL.get());
        return level == null ? 1 : Math.max(1, Math.min(MAX_LEVEL, level));
    }

    public static int energy(ItemStack stack) {
        Integer e = stack.get(NanoBosRegistry.ENERGY.get());
        return e == null ? 0 : e;
    }

    public static int form(ItemStack stack) {
        Integer f = stack.get(NanoBosRegistry.FORM.get());
        return f == null ? NanoForm.BASE : f;
    }

    public static void setForm(ItemStack stack, int form, long now) {
        if (form(stack) == form) return;
        stack.set(NanoBosRegistry.FORM.get(), form);
        stack.set(NanoBosRegistry.MORPH_AT.get(), now);
    }

    static ItemAttributeModifiers build(int level, double damageMult) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID,
                        NanoBosCfg.lvl("nanobos.damage", level) * damageMult - 1.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID,
                        NanoBosCfg.lvl("nanobos.speed", level) - 4.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public @NotNull ItemAttributeModifiers getDefaultAttributeModifiers(@NotNull ItemStack stack) {
        return build(getLevel(stack), 1.0);
    }

    @Override
    public boolean isDamageable(@NotNull ItemStack stack) {
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(@NotNull ItemStack oldStack, @NotNull ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    // ---------------------------------------------------------------- defesa e mecha (botão direito)
    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (NanoBosCombat.isJammed(player)) return InteractionResultHolder.fail(stack);
        if (player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND) {
            if (energy(stack) >= NanoBosRegistry.MAX_ENERGY) {
                if (player instanceof ServerPlayer sp) NanoBosMecha.start(sp, stack);
                return InteractionResultHolder.success(stack);
            }
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("nanobos.blacklilysword.sem_energia",
                    energy(stack) * 100 / NanoBosRegistry.MAX_ENERGY).withStyle(ChatFormatting.GOLD), true);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        return 72000;
    }

    @Override
    public boolean canPerformAction(@NotNull ItemStack stack, @NotNull ItemAbility ability) {
        return ability == ItemAbilities.SHIELD_BLOCK || super.canPerformAction(stack, ability);
    }

    // ---------------------------------------------------------------- tique: sol, volta ao bracelete
    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof Player p)) return;
        long now = level.getGameTime();
        WeaponStats.sync(stack, build(getLevel(stack), 1.0));
        // Energia: só com o sol batendo (dia, sem chuva, céu aberto em cima da cabeça).
        if (now % 20 == 0 && energy(stack) < NanoBosRegistry.MAX_ENERGY && inSun(p)) {
            double fill = Math.max(1, NanoBosCfg.get("nanobos.energy_fill_s"));
            int gain = (int) Math.ceil(NanoBosRegistry.MAX_ENERGY / fill);
            stack.set(NanoBosRegistry.ENERGY.get(), Math.min(NanoBosRegistry.MAX_ENERGY, energy(stack) + gain));
        }
        // Forma: defesa mostra o escudo (o cliente já troca pelo predicate); emperrado fica até destravar;
        // depois de ~3 s sem golpear volta ao bracelete.
        int f = form(stack);
        if (f == NanoForm.EMPERRADO) {
            if (!NanoBosCombat.isJammed(p)) setForm(stack, NanoForm.BASE, now);
        } else if (f != NanoForm.BASE && now - NanoBosCombat.lastHit(p) > NanoBosCfg.ticks("nanobos.idle_reset")) {
            setForm(stack, NanoForm.BASE, now);
            NanoBosCombat.resetCombo(p);
            if (selected) NanoBosNetwork.sendAnim(p, NanoBosAnims.DESMONTAR);
        }
    }

    public static boolean inSun(Player p) {
        Level l = p.level();
        return l.isDay() && !l.isRaining() && l.canSeeSky(BlockPos.containing(p.getEyePosition()));
    }

    private static String n(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(Math.round(v * 10.0) / 10.0);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        int lvl = getLevel(stack);
        tooltip.add(Component.translatable("tooltip.blacklilysword.nanobos_lore").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.blacklilysword.nanobos_level", lvl, MAX_LEVEL).withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
        tooltip.add(Component.translatable("tooltip.blacklilysword.nanobos_combo").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.blacklilysword.nanobos_defesa",
                n(NanoBosCfg.lvl("nanobos.block_reduction", lvl) * 100)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.blacklilysword.nanobos_energia",
                energy(stack) * 100 / NanoBosRegistry.MAX_ENERGY, n(NanoBosCfg.get("nanobos.energy_fill_s") / 60.0)).withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.blacklilysword.nanobos_mecha",
                n(NanoBosCfg.get("nanobos.mecha_seconds"))).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.blacklilysword.nanobos_emperra",
                n(NanoBosCfg.get("nanobos.jam_chance") * 100)).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
