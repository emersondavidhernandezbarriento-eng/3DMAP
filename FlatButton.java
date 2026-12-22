package com.example.mapa3d.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

/** Botón plano, redondeado y con animación al pasar el ratón. */
public class FlatButton extends ClickableWidget {
    private final Consumer<FlatButton> action;
    public int color;
    private float hover;

    public FlatButton(int x, int y, int w, int h, Text label, int color, Consumer<FlatButton> action) {
        super(x, y, w, h, label);
        this.color = color;
        this.action = action;
    }

    @Override
    protected void renderButton(DrawContext c, int mouseX, int mouseY, float delta) {
        hover += ((isHovered() ? 1f : 0f) - hover) * 0.25f;
        int base = Theme.lerp(color, 0xFFFFFFFF, hover * 0.22f);
        Theme.roundRect(c, getX(), getY(), width, height, 7, base, Theme.lerp(base, 0xFF000000, 0.25f));
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, getMessage(),
                getX() + width / 2, getY() + (height - 8) / 2, Theme.TEXT);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        action.accept(this);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
