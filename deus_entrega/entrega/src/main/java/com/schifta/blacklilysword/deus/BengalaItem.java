package com.schifta.blacklilysword.deus;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Cetro do Firmamento: bengala preta com ouro e o globo no topo.
 * Shift + direito num jogador marca/desmarca; todo teleporte do dono leva os marcados junto.
 * Shift + direito no ar desmarca todos. Direito sozinho = floreio (a bengala levita na frente da mão e gira devagar).
 * Dano: o valor da barra da tela de ajuste (físico ou mágico), trocado no DeusEvents.
 */
public class BengalaItem extends Item implements DeusWeapon {
    public static final int FLOREIO_TICKS = 60;

    public BengalaItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!player.isShiftKeyDown() || !(target instanceof Player)) return InteractionResult.PASS;
        if (player.level().isClientSide) return InteractionResult.SUCCESS;
        if (!DeusSettings.isGod(player)) {
            player.displayClientMessage(Component.translatable("deus.blacklilysword.so_op"), true);
            return InteractionResult.FAIL;
        }
        DeusEvents.toggleMark((ServerPlayer) player, (ServerPlayer) target);
        return InteractionResult.SUCCESS;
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
            DeusEvents.clearMarks((ServerPlayer) player);
            return InteractionResultHolder.success(stack);
        }
        DeusNetwork.sendAnim(player, "deus_bengala_floreio");
        player.getCooldowns().addCooldown(this, FLOREIO_TICKS);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !player.isCreative();
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("deus.blacklilysword.tip.dano", DeusSettings.DAMAGE_STEPS[DeusSettings.damageIndex(stack)],
                Component.translatable(DeusSettings.magic(stack) ? "deus.blacklilysword.magico" : "deus.blacklilysword.fisico"))
                .withStyle(ChatFormatting.GOLD));
        tip.add(Component.translatable("deus.blacklilysword.tip.bengala1").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("deus.blacklilysword.tip.bengala2").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("deus.blacklilysword.tip.ajuste").withStyle(ChatFormatting.DARK_GRAY));
    }
}
