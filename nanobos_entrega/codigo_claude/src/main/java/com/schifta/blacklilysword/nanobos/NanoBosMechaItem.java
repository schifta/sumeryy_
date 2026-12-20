package com.schifta.blacklilysword.nanobos;

import com.schifta.blacklilysword.item.WeaponStats;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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
 * Punhos do mecha. Ficam no lugar do bracelete enquanto o mecha dura (o bracelete vai guardado dentro, no
 * componente nanobos_stored) e se desfazem sozinhos de volta no bracelete quando o mecha acaba, se o jogador
 * sair, morrer ou jogar o item fora. Dano = dano do bracelete x nanobos.mecha_damage_mult.
 * Botão direito = escudo-torre (defesa).
 */
public class NanoBosMechaItem extends SwordItem {

    public NanoBosMechaItem(Properties p) {
        super(Tiers.NETHERITE, p);
    }

    @Override
    public @NotNull ItemAttributeModifiers getDefaultAttributeModifiers(@NotNull ItemStack stack) {
        int lv = NanoBosItem.getLevel(stack);
        return NanoBosItem.build(lv, NanoBosCfg.lvl("nanobos.mecha_damage_mult", lv));
    }

    @Override
    public boolean isDamageable(@NotNull ItemStack stack) {
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(@NotNull ItemStack oldStack, @NotNull ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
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

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof ServerPlayer sp)) return;
        if (!NanoBosMecha.isActive(sp)) {
            // Sobrou de um mecha que acabou (relogou, crash, baú...): vira o bracelete de novo.
            sp.getInventory().setItem(slot, NanoBosMecha.unpack(stack));
            return;
        }
        WeaponStats.sync(stack, getDefaultAttributeModifiers(stack));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.blacklilysword.nanobos_mecha_item").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
