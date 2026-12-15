package com.schifta.blacklilysword.deus;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * A Própria Terra: o Deus pega uma pedra do chão, joga no próprio rosto, ela some ("teleporta para o mundo")
 * e cai do céu como meteoro onde ele está mirando. Dano e raio pela tela de ajuste; explosão sem quebrar blocos.
 */
public class PedraItem extends Item implements DeusWeapon {
    public static final int ANIM_TICKS = 32, FACE_TICK = 21;
    public static final double RANGE = 256.0;

    public PedraItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        if (!DeusSettings.isGod(player)) {
            player.displayClientMessage(Component.translatable("deus.blacklilysword.so_op"), true);
            return InteractionResultHolder.fail(stack);
        }
        ServerPlayer sp = (ServerPlayer) player;
        ServerLevel sl = sp.serverLevel();
        DeusNetwork.sendAnim(sp, "deus_pedra");
        sp.getCooldowns().addCooldown(this, ANIM_TICKS + 8);
        final float damage = DeusSettings.damage(stack);
        final boolean magic = DeusSettings.magic(stack);
        final int radius = DeusSettings.raioExplosao(stack);
        DeusEvents.schedule(sp, 8, () -> {
            BlockPos below = sp.blockPosition().below();
            sl.playSound(null, below, SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 0.9F, 0.9F);
            Vec3 h = sp.position().add(sp.getLookAngle().multiply(0.6, 0, 0.6));
            sl.sendParticles(ParticleTypes.POOF, h.x, h.y + 0.1, h.z, 6, 0.15, 0.05, 0.15, 0.01);
        });
        DeusEvents.schedule(sp, FACE_TICK, () -> {
            Vec3 eye = sp.getEyePosition();
            sl.sendParticles(ParticleTypes.REVERSE_PORTAL, eye.x, eye.y, eye.z, 40, 0.25, 0.25, 0.25, 0.08);
            sl.sendParticles(ParticleTypes.CLOUD, eye.x, eye.y, eye.z, 8, 0.2, 0.2, 0.2, 0.02);
            sl.playSound(null, sp.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 0.7F);
            Vec3 target = aim(sp);
            MeteorEntity.launch(sl, sp, target, damage, magic, radius);
        });
        return InteractionResultHolder.success(stack);
    }

    /** Ponto onde a mira acerta um bloco (até 256 blocos); se não acertar, o chão debaixo do fim da linha. */
    static Vec3 aim(ServerPlayer sp) {
        Vec3 eye = sp.getEyePosition();
        Vec3 end = eye.add(sp.getLookAngle().scale(RANGE));
        BlockHitResult hit = sp.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, sp));
        if (hit.getType() == HitResult.Type.BLOCK) return hit.getLocation();
        int y = sp.level().getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(end.x), (int) Math.floor(end.z));
        return new Vec3(end.x, y, end.z);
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
        tip.add(Component.translatable("deus.blacklilysword.tip.raio", DeusSettings.raioExplosao(stack)).withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("deus.blacklilysword.tip.pedra").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("deus.blacklilysword.tip.ajuste").withStyle(ChatFormatting.DARK_GRAY));
    }
}
