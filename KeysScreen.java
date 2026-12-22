package com.example.mapa3d.ui;

import com.example.mapa3d.Mapa3DClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Cambiar teclas desde el menú propio (también aparecen en Controles). */
public class KeysScreen extends ThemedScreen {
    private KeyBinding waiting;
    private FlatButton waitingButton;

    public KeysScreen(Screen parent) {
        super(Text.translatable("mapa3d.keys"), parent);
    }

    @Override
    protected void build() {
        waiting = null;
        bind(0, Mapa3DClient.openMap);
        bind(1, Mapa3DClient.openMenu);
    }

    private void bind(int row, KeyBinding key) {
        addDrawableChild(new FlatButton(left + 20, top + 48 + row * 32, PANEL_W - 40, 24,
                label(key), Theme.VIOLET, b -> {
            waiting = key;
            waitingButton = b;
            b.setMessage(Text.translatable("mapa3d.keys.press"));
        }));
    }

    private Text label(KeyBinding key) {
        return Text.translatable(key.getTranslationKey()).append(": ").append(key.getBoundKeyLocalizedText());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waiting == null) return super.keyPressed(keyCode, scanCode, modifiers);
        if (keyCode != GLFW.GLFW_KEY_ESCAPE) { // Escape cancela
            waiting.setBoundKey(InputUtil.fromKeyCode(keyCode, scanCode));
            KeyBinding.updateKeysByCode();
            client.options.write();
        }
        waitingButton.setMessage(label(waiting));
        waiting = null;
        return true;
    }

    @Override
    protected void drawContent(DrawContext c, int mouseX, int mouseY) {
        c.drawCenteredTextWithShadow(textRenderer, Text.translatable("mapa3d.keys.hint"),
                left + PANEL_W / 2, top + 130, Theme.MUTED);
    }
}
