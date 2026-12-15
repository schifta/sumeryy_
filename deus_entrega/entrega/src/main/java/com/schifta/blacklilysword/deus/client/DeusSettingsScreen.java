package com.schifta.blacklilysword.deus.client;

import com.schifta.blacklilysword.deus.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;

/** Tela de ajuste das armas do Deus, no estilo das telas do Minecraft (barras de deslizar e botões). */
public class DeusSettingsScreen extends Screen {
    private final ItemStack stack;
    private final CompoundTag values = new CompoundTag();

    public DeusSettingsScreen(ItemStack stack) {
        super(stack.getHoverName());
        this.stack = stack;
    }

    @Override
    protected void init() {
        int w = 220, x = (width - w) / 2;
        int y = height / 2 - 70;
        if (stack.getItem() instanceof RelogioItem) {
            final int[] mode = {DeusSettings.mode(stack)};
            values.putInt(DeusSettings.MODO, mode[0]);
            addRenderableWidget(Button.builder(modeLabel(mode[0]), b -> {
                mode[0] = (mode[0] + 1) % 3;
                values.putInt(DeusSettings.MODO, mode[0]);
                b.setMessage(modeLabel(mode[0]));
            }).bounds(x, y, w, 20).build());
            y += 26;
            y = slider(x, y, w, DeusSettings.AREA, DeusSettings.AREA_MIN, DeusSettings.AREA_MAX, DeusSettings.area(stack),
                    v -> Component.translatable("deus.blacklilysword.tela.area", v));
            y = slider(x, y, w, DeusSettings.VOLTA, 1, DeusSettings.VOLTA_MAX, DeusSettings.volta(stack),
                    v -> Component.translatable("deus.blacklilysword.tela.volta", v));
            y = slider(x, y, w, DeusSettings.DURACAO, 1, DeusSettings.DURACAO_MAX, DeusSettings.duracao(stack),
                    v -> Component.translatable("deus.blacklilysword.tela.duracao", v));
        } else {
            y = slider(x, y, w, DeusSettings.DANO, 0, DeusSettings.DAMAGE_STEPS.length - 1, DeusSettings.damageIndex(stack),
                    v -> Component.translatable("deus.blacklilysword.tela.dano", DeusSettings.DAMAGE_STEPS[v]));
            final boolean[] magic = {DeusSettings.magic(stack)};
            values.putBoolean(DeusSettings.MAGICO, magic[0]);
            addRenderableWidget(Button.builder(typeLabel(magic[0]), b -> {
                magic[0] = !magic[0];
                values.putBoolean(DeusSettings.MAGICO, magic[0]);
                b.setMessage(typeLabel(magic[0]));
            }).bounds(x, y, w, 20).build());
            y += 26;
            if (stack.getItem() instanceof PedraItem) {
                y = slider(x, y, w, DeusSettings.RAIO_EXPLOSAO, 1, DeusSettings.RAIO_MAX, DeusSettings.raioExplosao(stack),
                        v -> Component.translatable("deus.blacklilysword.tela.raio", v));
            }
        }
        y += 8;
        addRenderableWidget(Button.builder(Component.translatable("deus.blacklilysword.tela.salvar"), b -> {
            PacketDistributor.sendToServer(new DeusNetwork.SettingsPayload(values.copy()));
            onClose();
        }).bounds(x, y, w / 2 - 2, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> onClose())
                .bounds(x + w / 2 + 2, y, w / 2 - 2, 20).build());
    }

    private static Component modeLabel(int mode) {
        return Component.translatable("deus.blacklilysword.tela.modo", RelogioItem.modeName(mode));
    }

    private static Component typeLabel(boolean magic) {
        return Component.translatable("deus.blacklilysword.tela.tipo",
                Component.translatable(magic ? "deus.blacklilysword.magico" : "deus.blacklilysword.fisico"));
    }

    /** Barra de valores inteiros de min a max; devolve o y da próxima linha. */
    private int slider(int x, int y, int w, String key, int min, int max, int current, IntFunction<Component> label) {
        values.putInt(key, current);
        IntConsumer save = v -> values.putInt(key, v);
        addRenderableWidget(new IntSlider(x, y, w, min, max, current, label, save));
        return y + 26;
    }

    @Override
    public void render(@NotNull GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        g.drawCenteredString(font, title, width / 2, height / 2 - 92, 0xFFD27F);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final class IntSlider extends AbstractSliderButton {
        private final int min, max;
        private final IntFunction<Component> label;
        private final IntConsumer save;

        IntSlider(int x, int y, int w, int min, int max, int current, IntFunction<Component> label, IntConsumer save) {
            super(x, y, w, 20, Component.empty(), max == min ? 0 : (current - min) / (double) (max - min));
            this.min = min;
            this.max = max;
            this.label = label;
            this.save = save;
            updateMessage();
        }

        private int intValue() {
            return Mth.clamp((int) Math.round(min + value * (max - min)), min, max);
        }

        @Override
        protected void updateMessage() {
            setMessage(label.apply(intValue()));
        }

        @Override
        protected void applyValue() {
            save.accept(intValue());
        }
    }
}
