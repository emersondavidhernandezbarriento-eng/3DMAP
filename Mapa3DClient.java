package com.example.mapa3d;

import com.example.mapa3d.config.MapConfig;
import com.example.mapa3d.ui.MapScreen;
import com.example.mapa3d.ui.MenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** Inicialización del cliente: configuración y registro de teclas. */
public class Mapa3DClient implements ClientModInitializer {
    public static KeyBinding openMap;
    public static KeyBinding openMenu;

    @Override
    public void onInitializeClient() {
        MapConfig.load();

        openMap = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mapa3d.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, "category.mapa3d"));
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mapa3d.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N, "category.mapa3d"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMap.wasPressed()) {
                if (client.player != null && client.currentScreen == null) client.setScreen(new MapScreen());
            }
            while (openMenu.wasPressed()) {
                if (client.player != null && client.currentScreen == null) client.setScreen(new MenuScreen(null));
            }
        });
    }
}
