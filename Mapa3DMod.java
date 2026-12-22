package com.example.mapa3d;

import com.example.mapa3d.net.TeleportHandler;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

/** Clase principal: se ejecuta en cliente y en servidor. */
public class Mapa3DMod implements ModInitializer {
    public static final String MOD_ID = "mapa3d";

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        // El servidor es quien teletransporta de verdad
        TeleportHandler.register();
    }
}
