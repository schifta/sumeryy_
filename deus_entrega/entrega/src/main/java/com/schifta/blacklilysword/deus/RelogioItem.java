package com.schifta.blacklilysword.deus;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Relógio do Criador: relógio de bolso de ouro preso ao colete por uma corrente (sempre visível com o item no
 * inventário). Na mão: direito usa (tira do bolso, ajusta, e o efeito sai no meio da animação),
 * shift + direito troca o modo (parar, acelerar, voltar).
 */
public class RelogioItem extends Item implements DeusWeapon {
    /** Duração da animação e o tique em que o efeito acontece. */
    public static final int ANIM_TICKS = 60, EFFECT_TICK = 34;

    public RelogioItem(Properties props) {
        super(props);
    }

    public static Component modeName(int mode) {
        return Component.translatable("deus.blacklilysword.modo." + mode);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        if (!DeusSettings.isGod(player)) {
            player.displayClientMessage(Component.translatable("deus.blacklilysword.so_op"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (player.isShiftKeyDown()) {
            int mode = (DeusSettings.mode(stack) + 1) % 3;
            DeusSettings.setInt(stack, DeusSettings.MODO, mode);
            player.displayClientMessage(Component.translatable("deus.blacklilysword.modo_atual", modeName(mode))
                    .withStyle(ChatFormatting.GOLD), true);
            level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5F, 1.6F);
            return InteractionResultHolder.success(stack);
        }
        DeusNetwork.sendAnim(player, "deus_relogio");
        player.getCooldowns().addCooldown(this, ANIM_TICKS);
        final int mode = DeusSettings.mode(stack), area = DeusSettings.area(stack);
        final int volta = DeusSettings.volta(stack), duracao = DeusSettings.duracao(stack);
        ServerPlayer sp = (ServerPlayer) player;
        DeusEvents.schedule(sp, 12, () -> level.playSound(null, sp.blockPosition(), SoundEvents.CHAIN_STEP,
                SoundSource.PLAYERS, 0.8F, 1.4F));
        DeusEvents.schedule(sp, 24, () -> level.playSound(null, sp.blockPosition(), SoundEvents.LODESTONE_COMPASS_LOCK,
                SoundSource.PLAYERS, 0.8F, 1.8F));
        DeusEvents.schedule(sp, EFFECT_TICK, () -> TimeZones.start(sp, mode, area, volta, duracao));
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("deus.blacklilysword.modo_atual", modeName(DeusSettings.mode(stack))).withStyle(ChatFormatting.GOLD));
        tip.add(Component.translatable("deus.blacklilysword.tip.relogio_area", DeusSettings.area(stack),
                DeusSettings.volta(stack), DeusSettings.duracao(stack)).withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("deus.blacklilysword.tip.relogio1").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("deus.blacklilysword.tip.ajuste").withStyle(ChatFormatting.DARK_GRAY));
    }
}
