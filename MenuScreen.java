package com.example.mapa3d.ui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Menú principal del mod. */
public class MenuScreen extends ThemedScreen {
    public MenuScreen(Screen parent) {
        super(Text.translatable("mapa3d.menu"), parent);
    }

    @Override
    protected void build() {
        add(0, "mapa3d.layers", Theme.VIOLET, new LayersScreen(this));
        add(1, "mapa3d.zoom", Theme.BLUE, new ZoomScreen(this));
        add(2, "mapa3d.keys", Theme.TEAL, new KeysScreen(this));
        add(3, "mapa3d.info", Theme.PINK, new InfoScreen(this));
    }

    private void add(int row, String key, int color, Screen target) {
        addDrawableChild(new FlatButton(left + 20, top + 40 + row * 34, PANEL_W - 40, 26,
                Text.translatable(key), color, b -> client.setScreen(target)));
    }
}
