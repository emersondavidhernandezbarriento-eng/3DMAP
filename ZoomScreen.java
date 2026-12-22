package com.example.mapa3d.ui;

import com.example.mapa3d.config.MapConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Zoom y radio del mapa. */
public class ZoomScreen extends ThemedScreen {
    public ZoomScreen(Screen parent) {
        super(Text.translatable("mapa3d.zoom"), parent);
    }

    @Override
    protected void build() {
        MapConfig c = MapConfig.get();
        step(left + 20, top + 62, "-", () -> c.zoom -= 1);
        step(left + PANEL_W - 60, top + 62, "+", () -> c.zoom += 1);
        step(left + 20, top + 122, "-", () -> c.radius -= 16);
        step(left + PANEL_W - 60, top + 122, "+", () -> c.radius += 16);
    }

    private void step(int x, int y, String sign, Runnable change) {
        addDrawableChild(new FlatButton(x, y, 40, 24, Text.literal(sign), Theme.BLUE, b -> {
            change.run();
            MapConfig.get().clamp();
        }));
    }

    @Override
    protected void drawContent(DrawContext c, int mouseX, int mouseY) {
        MapConfig cfg = MapConfig.get();
        int mid = left + PANEL_W / 2;
        c.drawCenteredTextWithShadow(textRenderer, Text.translatable("mapa3d.zoom.level"), mid, top + 46, Theme.MUTED);
        c.drawCenteredTextWithShadow(textRenderer, String.format("%.1fx", cfg.zoom), mid, top + 70, Theme.TEXT);
        c.drawCenteredTextWithShadow(textRenderer, Text.translatable("mapa3d.radius"), mid, top + 106, Theme.MUTED);
        c.drawCenteredTextWithShadow(textRenderer, String.valueOf(cfg.radius), mid, top + 130, Theme.TEXT);
    }
}
