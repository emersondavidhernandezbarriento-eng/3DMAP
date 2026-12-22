package com.example.mapa3d.map;

import com.example.mapa3d.config.MapConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import org.joml.Matrix4f;

import java.util.Arrays;

/**
 * Proyección ortográfica 3D de las columnas del mundo.
 * Se dibuja de lo lejano a lo cercano (algoritmo del pintor) y se guarda cada cara
 * para que el clic detecte exactamente lo que se ve.
 */
public class MapRenderer {
    public float yaw = 0.7f;    // giro horizontal (radianes)
    public float pitch = 0.9f;  // inclinación: 1.57 = totalmente cenital
    public float panX, panZ;    // desplazamiento en bloques

    private float[] quads = new float[8 * 4096]; // 4 esquinas (x,y) por cara
    private BlockPos[] owners = new BlockPos[4096];
    private int count;

    private float originX, originY, sin, cos, sp, cp, scale, baseY;
    private MapSnapshot snap;

    private float screenX(float dx, float dz) {
        return originX + ((dx - panX) * cos - (dz - panZ) * sin) * scale;
    }

    private float screenY(float dx, float dz, float h) {
        float rz = (dx - panX) * sin + (dz - panZ) * cos;
        return originY + (rz * sp - (h - baseY) * cp) * scale;
    }

    public void render(DrawContext context, MapSnapshot snapshot, int cx, int cy, int playerY) {
        MapConfig cfg = MapConfig.get();
        snap = snapshot;
        originX = cx;
        originY = cy;
        sin = (float) Math.sin(yaw);
        cos = (float) Math.cos(yaw);
        sp = (float) Math.sin(pitch);
        cp = cfg.relief ? (float) Math.cos(pitch) : 0f;
        scale = cfg.zoom;
        baseY = playerY;
        count = 0;

        context.draw(); // vacía lo pendiente antes de dibujar a mano
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        int size = snap.size;
        for (int a = 0; a < size; a++) {
            int iz = cos >= 0 ? a : size - 1 - a;
            for (int b = 0; b < size; b++) {
                int ix = sin >= 0 ? b : size - 1 - b;
                int i = snap.index(ix, iz);
                int h = snap.height[i];
                if (h == MapSnapshot.EMPTY) continue;

                int x = snap.centerX - snap.radius + ix;
                int z = snap.centerZ - snap.radius + iz;
                float x0 = ix - snap.radius, x1 = x0 + 1;
                float z0 = iz - snap.radius, z1 = z0 + 1;
                float top = h + 1;
                BlockPos pos = new BlockPos(x, h, z);

                int color = snap.color[i];
                if (cfg.shading) {
                    // Sombreado según la pendiente hacia el norte
                    int north = heightAt(ix, iz - 1);
                    if (north != MapSnapshot.EMPTY) {
                        color = shade(color, h > north ? 1.12f : h < north ? 0.82f : 1f);
                    }
                }
                if (cfg.chunkGrid && ((x & 15) == 0 || (z & 15) == 0)) color = shade(color, 0.6f);

                // Caras laterales: solo las que miran a la cámara y sobresalen
                if (cfg.relief) {
                    if (sin > 0) side(buffer, matrix, pos, x1, z0, x1, z1, top, heightAt(ix + 1, iz), shade(color, 0.7f));
                    if (sin < 0) side(buffer, matrix, pos, x0, z1, x0, z0, top, heightAt(ix - 1, iz), shade(color, 0.7f));
                    if (cos > 0) side(buffer, matrix, pos, x1, z1, x0, z1, top, heightAt(ix, iz + 1), shade(color, 0.55f));
                    if (cos < 0) side(buffer, matrix, pos, x0, z0, x1, z0, top, heightAt(ix, iz - 1), shade(color, 0.55f));
                }
                quad(buffer, matrix, pos, color,
                        screenX(x0, z0), screenY(x0, z0, top), screenX(x0, z1), screenY(x0, z1, top),
                        screenX(x1, z1), screenY(x1, z1, top), screenX(x1, z0), screenY(x1, z0, top));
            }
        }
        tessellator.draw();
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
    }

    /** Marca jugador y entidades (se dibuja encima del terreno). */
    public void renderMarkers(DrawContext context, Iterable<Entity> entities, PlayerEntity self) {
        for (Entity e : entities) {
            boolean isSelf = e == self;
            if (!isSelf && (!MapConfig.get().entities || !(e instanceof LivingEntity))) continue;
            float dx = (float) (e.getX() - snap.centerX);
            float dz = (float) (e.getZ() - snap.centerZ);
            if (Math.abs(dx) > snap.radius || Math.abs(dz) > snap.radius) continue;
            int sx = Math.round(screenX(dx, dz));
            int sy = Math.round(screenY(dx, dz, (float) e.getY()));
            int r = isSelf ? 3 : 2;
            int color = isSelf ? 0xFFFF4D8D : e instanceof PlayerEntity ? 0xFF4DE1FF : 0xFFFFD166;
            context.fill(sx - r - 1, sy - r - 1, sx + r + 1, sy + r + 1, 0xFF101020);
            context.fill(sx - r, sy - r, sx + r, sy + r, color);
        }
    }

    /** Devuelve el bloque visible bajo el ratón, o null. */
    public BlockPos pick(double mx, double my) {
        // Se recorre al revés: la última cara dibujada es la que está delante
        for (int q = count - 1; q >= 0; q--) {
            int o = q * 8;
            boolean positive = false, negative = false;
            for (int k = 0; k < 4; k++) {
                int n = (k + 1) % 4;
                double ax = quads[o + k * 2], ay = quads[o + k * 2 + 1];
                double bx = quads[o + n * 2], by = quads[o + n * 2 + 1];
                double cross = (bx - ax) * (my - ay) - (by - ay) * (mx - ax);
                if (cross > 0) positive = true;
                if (cross < 0) negative = true;
            }
            if (!(positive && negative) && (positive || negative)) return owners[q];
        }
        return null;
    }

    private int heightAt(int ix, int iz) {
        if (ix < 0 || iz < 0 || ix >= snap.size || iz >= snap.size) return MapSnapshot.EMPTY;
        return snap.height[snap.index(ix, iz)];
    }

    private void side(BufferBuilder buf, Matrix4f m, BlockPos pos, float ax, float az, float bx, float bz,
                      float top, int neighbor, int color) {
        float bottom = neighbor == MapSnapshot.EMPTY ? snap.minHeight - 2 : neighbor + 1;
        if (bottom >= top) return;
        quad(buf, m, pos, color,
                screenX(ax, az), screenY(ax, az, top), screenX(ax, az), screenY(ax, az, bottom),
                screenX(bx, bz), screenY(bx, bz, bottom), screenX(bx, bz), screenY(bx, bz, top));
    }

    private void quad(BufferBuilder buf, Matrix4f m, BlockPos owner, int argb, float... p) {
        if (count == owners.length) {
            owners = Arrays.copyOf(owners, count * 2);
            quads = Arrays.copyOf(quads, count * 16);
        }
        owners[count] = owner;
        System.arraycopy(p, 0, quads, count * 8, 8);
        count++;
        for (int k = 0; k < 4; k++) {
            buf.vertex(m, p[k * 2], p[k * 2 + 1], 0)
               .color((argb >> 16) & 255, (argb >> 8) & 255, argb & 255, (argb >>> 24))
               .next();
        }
    }

    private static int shade(int argb, float f) {
        int r = Math.min(255, (int) (((argb >> 16) & 255) * f));
        int g = Math.min(255, (int) (((argb >> 8) & 255) * f));
        int b = Math.min(255, (int) ((argb & 255) * f));
        return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
    }
}
