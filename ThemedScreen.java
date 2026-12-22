package com.example.mapa3d.ui;

import com.example.mapa3d.Mapa3DMod;
import com.example.mapa3d.config.MapConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Base de los menús: fondo degradado, panel, logo y botón de volver. */
public abstract class ThemedScreen extends Screen {
    protected static final Identifier LOGO = Mapa3DMod.id("icon.png");
    protected static final int PANEL_W = 240, PANEL_H = 216;
    protected final Screen parent;
    protected int left, top;

    protected ThemedScreen(Text title, Screen parent) {
        super(title);
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - PANEL_W) / 2;
        top = (height - PANEL_H) / 2;
        build();
        addDrawableChild(new FlatButton(left + 20, top + PANEL_H - 28, PANEL_W - 40, 20,
                Text.translatable("mapa3d.back"), Theme.OFF, b -> close()));
    }

    /** Cada pantalla añade aquí sus botones. */
    protected abstract void build();

    /** Dibujo extra sobre el panel. */
    protected void drawContent(DrawContext c, int mouseX, int mouseY) {}

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fillGradient(0, 0, width, height, Theme.BG_TOP, Theme.BG_BOTTOM);
        Theme.roundRect(c, left, top, PANEL_W, PANEL_H, 12, Theme.PANEL, Theme.PANEL);
        c.drawTexture(LOGO, left + 12, top + 8, 24, 24, 0, 0, 128, 128, 128, 128);
        c.drawTextWithShadow(textRenderer, title, left + 44, top + 16, Theme.ACCENT);
        drawContent(c, mouseX, mouseY);
        super.render(c, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        MapConfig.save();
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
