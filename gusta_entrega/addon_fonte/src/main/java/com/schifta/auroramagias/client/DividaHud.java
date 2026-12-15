package com.schifta.auroramagias.client;

import com.schifta.auroramagias.gusta.GustaBook;
import com.schifta.auroramagias.net.EstadoCliente;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Barrinha da Dívida ao lado da hotbar (aparece com o grimório na mão ou com Dívida acima de zero). */
public final class DividaHud {
    private DividaHud() {
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        float d = EstadoCliente.divida;
        if (GustaBook.mao(mc.player) == null && d <= 0) return;
        int w = g.guiWidth(), h = g.guiHeight();
        int x = w / 2 + 98, y = h - 22, bw = 6, bh = 20;
        g.fill(x - 1, y - 1, x + bw + 1, y + bh + 1, 0xFF0A0610);
        g.fill(x, y, x + bw, y + bh, 0xFF231A2A);
        int cheio = Math.round(bh * Math.min(1f, d / 100f));
        boolean full = d >= 100f;
        boolean pisca = full && (mc.level != null && (mc.level.getGameTime() / 5) % 2 == 0);
        int cor = full ? (pisca ? 0xFFFF3030 : 0xFFA01010) : 0xFF4C9BFF;
        if (cheio > 0) g.fill(x, y + bh - cheio, x + bw, y + bh, cor);
        if (full) g.drawString(mc.font, Component.translatable("ui.aurora_magias.hud_divida_cheia"), x + bw + 4, y + 6, 0xFFFF5050, true);
    }
}
