package com.example.mapa3d.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Información del mod y controles. */
public class InfoScreen extends ThemedScreen {
    public InfoScreen(Screen parent) {
        super(Text.translatable("mapa3d.info"), parent);
    }

    @Override
    protected void build() {}

    @Override
    protected void drawContent(DrawContext c, int mouseX, int mouseY) {
        c.drawTexture(LOGO, left + PANEL_W / 2 - 32, top + 36, 64, 64, 0, 0, 128, 128, 128, 128);
        for (int i = 1; i <= 6; i++) {
            c.drawCenteredTextWithShadow(textRenderer, Text.translatable("mapa3d.info." + i),
                    left + PANEL_W / 2, top + 96 + i * 12, i == 1 ? Theme.TEXT : Theme.MUTED);
        }
    }
}
