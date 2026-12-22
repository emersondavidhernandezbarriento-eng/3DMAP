# Mapa 3D (Fabric 1.20.1)

## Compilar con GitHub Actions
1. Sube el contenido de esta carpeta a la raíz de un repositorio (incluida `.github`).
2. Pestaña Actions > build. Descarga el artefacto `mapa3d-jar`.
3. Copia a `mods` el jar `mapa3d-1.0.0.jar` junto con Fabric API.

En local: JDK 17 + Gradle 8.10, y ejecuta `gradle build`.

## Controles
- M: mapa. N: menú (configurables).
- Clic izquierdo: teletransporte. Arrastre derecho: girar. Rueda: zoom. Flechas: mover.

## Límites
- Solo muestra los chunks que tu cliente tiene cargados.
- Cada columna muestra su superficie; no se ven cuevas.
- Para teletransportarte en un servidor necesitas ser operador.
