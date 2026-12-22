package com.example.mapa3d.net;

import com.example.mapa3d.Mapa3DMod;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/** Recibe la petición de teletransporte, comprueba permisos y busca un sitio seguro. */
public final class TeleportHandler {
    public static final Identifier PACKET = Mapa3DMod.id("teleport");
    private static final int MAX_DISTANCE = 1024;

    private TeleportHandler() {}

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(PACKET, (server, player, handler, buf, sender) -> {
            // El paquete se lee en el hilo de red...
            BlockPos target = buf.readBlockPos();
            // ...y el mundo solo se toca en el hilo del servidor
            server.execute(() -> teleport(server, player, target));
        });
    }

    private static void teleport(MinecraftServer server, ServerPlayerEntity player, BlockPos target) {
        // Permitido: operadores o el anfitrión de un mundo local
        if (!player.hasPermissionLevel(2) && !server.isHost(player.getGameProfile())) {
            player.sendMessage(Text.translatable("mapa3d.tp.denied"), true);
            return;
        }
        ServerWorld world = player.getServerWorld();
        if (!world.getWorldBorder().contains(target)
                || Math.abs(target.getX() - player.getX()) > MAX_DISTANCE
                || Math.abs(target.getZ() - player.getZ()) > MAX_DISTANCE) {
            player.sendMessage(Text.translatable("mapa3d.tp.unsafe"), true);
            return;
        }
        // Carga el chunk de destino
        world.getChunk(target.getX() >> 4, target.getZ() >> 4);

        // Sube desde el bloque clicado hasta hallar dos huecos libres sin lava
        BlockPos.Mutable feet = target.mutableCopy().move(0, 1, 0);
        while (feet.getY() < world.getTopY()) {
            if (isFree(world, feet) && isFree(world, feet.up())) {
                player.stopRiding();
                player.teleport(world, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5,
                        player.getYaw(), player.getPitch());
                player.fallDistance = 0;
                player.sendMessage(Text.translatable("mapa3d.tp.done",
                        feet.getX(), feet.getY(), feet.getZ()), true);
                return;
            }
            feet.move(0, 1, 0);
        }
        player.sendMessage(Text.translatable("mapa3d.tp.unsafe"), true);
    }

    private static boolean isFree(ServerWorld world, BlockPos pos) {
        return world.getBlockState(pos).getCollisionShape(world, pos).isEmpty()
                && !world.getFluidState(pos).isIn(FluidTags.LAVA);
    }
}
