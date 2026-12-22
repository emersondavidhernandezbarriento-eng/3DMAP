package com.example.mapa3d.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Opciones guardadas en config/mapa3d.json */
public class MapConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mapa3d.json");
    private static MapConfig instance = new MapConfig();

    // Capas
    public boolean water = true;
    public boolean vegetation = true;
    public boolean entities = true;
    public boolean chunkGrid = false;
    public boolean relief = true;
    public boolean shading = true;
    // Vista
    public float zoom = 4f;   // píxeles por bloque
    public int radius = 64;   // bloques alrededor del centro

    public static MapConfig get() { return instance; }

    public void clamp() {
        zoom = Math.max(1f, Math.min(12f, zoom));
        radius = Math.max(32, Math.min(96, radius));
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                MapConfig loaded = GSON.fromJson(Files.readString(FILE), MapConfig.class);
                if (loaded != null) instance = loaded;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[mapa3d] Configuración inválida: " + e.getMessage());
        }
        instance.clamp();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[mapa3d] No se pudo guardar: " + e.getMessage());
        }
    }
}
