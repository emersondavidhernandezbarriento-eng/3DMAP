package com.example.mapa3d.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Paleta y primitivas de dibujo de la interfaz propia. */
public final class Theme {
    public static final int BG_TOP = 0xFF1B1446, BG_BOTTOM = 0xFF0B2B3F;
    public static final int PANEL = 0xE6191933;
    public static final int TEXT = 0xFFF4F4FF, MUTED = 0xFFA9B0D6, ACCENT = 0xFF5EF2D6;
    public static final int VIOLET = 0xFF7C5CFF, PINK = 0xFFFF5CA8, TEAL = 0xFF14B8A6,
            BLUE = 0xFF3B82F6, OFF = 0xFF3A3D5C;

    private Theme() {}

    public static int lerp(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int ca = (a >>> shift) & 255, cb = (b >>> shift) & 255;
            out |= ((int) (ca + (cb - ca) * t)) << shift;
        }
        return out;
    }

    /**
     * Rectángulo redondeado con degradado horizontal-vertical.
     * Se dibuja en píxeles reales (no en unidades de GUI) para que los bordes queden lisos.
     */
    public static void roundRect(DrawContext c, int x, int y, int w, int h, int radius, int top, int bottom) {
        float s = (float) MinecraftClient.getInstance().getWindow().getScaleFactor();
        int pw = Math.round(w * s), ph = Math.round(h * s);
        int r = Math.min(Math.round(radius * s), Math.min(pw, ph) / 2);
        c.getMatrices().push();
        c.getMatrices().translate(x, y, 0);
        c.getMatrices().scale(1f / s, 1f / s, 1f);
        for (int row = 0; row < ph; row++) {
            int inset = 0;
            int edge = Math.min(row, ph - 1 - row);
            if (edge < r) {
                double d = r - edge - 0.5;
                inset = (int) Math.round(r - Math.sqrt(r * r - d * d));
            }
            c.fill(inset, row, pw - inset, row + 1, lerp(top, bottom, row / (float) Math.max(1, ph - 1)));
        }
        c.getMatrices().pop();
    }
}
