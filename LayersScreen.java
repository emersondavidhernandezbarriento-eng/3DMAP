package com.example.mapa3d.ui;

import com.example.mapa3d.config.MapConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

/** Activar y desactivar capas. */
public class LayersScreen extends ThemedScreen {
    public LayersScreen(Screen parent) {
        super(Text.translatable("mapa3d.layers"), parent);
    }

    @Override
    protected void build() {
        MapConfig c = MapConfig.get();
        toggle(0, "water", () -> c.water, () -> c.water = !c.water);
        toggle(1, "vegetation", () -> c.vegetation, () -> c.vegetation = !c.vegetation);
        toggle(2, "entities", () -> c.entities, () -> c.entities = !c.entities);
        toggle(3, "grid", () -> c.chunkGrid, () -> c.chunkGrid = !c.chunkGrid);
        toggle(4, "relief", () -> c.relief, () -> c.relief = !c.relief);
        toggle(5, "shading", () -> c.shading, () -> c.shading = !c.shading);
    }

    private void toggle(int row, String name, BooleanSupplier value, Runnable flip) {
        addDrawableChild(new FlatButton(left + 20, top + 38 + row * 24, PANEL_W - 40, 20,
                label(name, value.getAsBoolean()), value.getAsBoolean() ? Theme.TEAL : Theme.OFF, b -> {
            flip.run();
            b.setMessage(label(name, value.getAsBoolean()));
            b.color = value.getAsBoolean() ? Theme.TEAL : Theme.OFF;
        }));
    }

    private Text label(String name, boolean on) {
        return Text.translatable("mapa3d.layer." + name)
                .append(": ").append(Text.translatable(on ? "mapa3d.on" : "mapa3d.off"));
    }
}
