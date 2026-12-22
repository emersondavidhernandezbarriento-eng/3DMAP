package com.example.mapa3d.ui;

import com.example.mapa3d.Mapa3DClient;
import com.example.mapa3d.config.MapConfig;
import com.example.mapa3d.map.MapRenderer;
import com.example.mapa3d.map.MapSnapshot;
import com.example.mapa3d.net.TeleportHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

/** Pantalla del mapa: render, cámara, clics y teletransporte. */
public class MapScreen extends Screen {
    private static final int MARGIN = 12, HEADER = 34;
    private final MapRenderer renderer = new MapRenderer();
    private MapSnapshot snapshot;
    private int ticks;

    public MapScreen() {
        super(Text.translatable("mapa3d.title"));
    }

    @Override
    protected void init() {
        addDrawableChild(new FlatButton(width - MARGIN - 70, 8, 70, 20,
                Text.translatable("mapa3d.menu.button"), Theme.VIOLET, b -> client.setScreen(new MenuScreen(this))));
        addDrawableChild(new FlatButton(width - MARGIN - 146, 8, 70, 20,
                Text.translatable("mapa3d.center"), Theme.TEAL, b -> {
            renderer.panX = renderer.panZ = 0;
            refresh();
        }));
        refresh();
    }

    /** Vuelve a leer el mundo. */
    private void refresh() {
        if (client == null || client.world == null || client.player == null) return;
        snapshot = MapSnapshot.capture(client.world, client.player.getBlockX(),
                client.player.getBlockZ(), client.player.getBlockY());
    }

    @Override
    public void tick() {
        if (++ticks % 10 == 0) refresh(); // dos veces por segundo
    }

    private boolean inMap(double mx, double my) {
        return mx >= MARGIN && mx < width - MARGIN && my >= HEADER && my < height - MARGIN;
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fillGradient(0, 0, width, height, Theme.BG_TOP, Theme.BG_BOTTOM);
        c.drawTexture(ThemedScreen.LOGO, MARGIN, 7, 22, 22, 0, 0, 128, 128, 128, 128);
        c.drawTextWithShadow(textRenderer, title, MARGIN + 28, 14, Theme.ACCENT);
        Theme.roundRect(c, MARGIN - 2, HEADER - 2, width - 2 * MARGIN + 4, height - HEADER - MARGIN + 4,
                8, Theme.PANEL, Theme.PANEL);

        BlockPos hovered = null;
        if (snapshot != null && client.player != null) {
            c.enableScissor(MARGIN, HEADER, width - MARGIN, height - MARGIN);
            renderer.render(c, snapshot, width / 2, (HEADER + height - MARGIN) / 2, client.player.getBlockY());
            renderer.renderMarkers(c, client.world.getEntities(), client.player);
            if (inMap(mouseX, mouseY)) hovered = renderer.pick(mouseX, mouseY);
            c.disableScissor();
        }
        super.render(c, mouseX, mouseY, delta);
        if (hovered != null) {
            c.drawTooltip(textRenderer, Text.literal(
                    "X " + hovered.getX() + "  Y " + hovered.getY() + "  Z " + hovered.getZ()), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && inMap(mouseX, mouseY)) {
            BlockPos target = renderer.pick(mouseX, mouseY);
            if (target != null) {
                teleport(target);
                return true;
            }
        }
        return false;
    }

    private void teleport(BlockPos target) {
        if (ClientPlayNetworking.canSend(TeleportHandler.PACKET)) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeBlockPos(target);
            ClientPlayNetworking.send(TeleportHandler.PACKET, buf);
        } else {
            // Servidor sin el mod: usa /tp (requiere permisos)
            client.player.networkHandler.sendChatCommand(
                    "tp @s " + target.getX() + " " + (target.getY() + 1) + " " + target.getZ());
        }
        close();
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) { // botón derecho: girar e inclinar
            renderer.yaw += (float) dx * 0.01f;
            renderer.pitch = Math.max(0.4f, Math.min(1.55f, renderer.pitch + (float) dy * 0.01f));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        MapConfig.get().zoom += (float) amount * 0.5f;
        MapConfig.get().clamp();
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (Mapa3DClient.openMap.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        // Flechas: desplazar la vista según el giro actual
        float sx = keyCode == GLFW.GLFW_KEY_RIGHT ? 4 : keyCode == GLFW.GLFW_KEY_LEFT ? -4 : 0;
        float sz = keyCode == GLFW.GLFW_KEY_DOWN ? 4 : keyCode == GLFW.GLFW_KEY_UP ? -4 : 0;
        if (sx != 0 || sz != 0) {
            float sin = (float) Math.sin(renderer.yaw), cos = (float) Math.cos(renderer.yaw);
            renderer.panX += sx * cos + sz * sin;
            renderer.panZ += -sx * sin + sz * cos;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        MapConfig.save();
        super.close();
    }

    @Override
    public boolean shouldPause() { return false; }
}
