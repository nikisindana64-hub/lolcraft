package dev.lolcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Общие инструменты для слоёв, рисующих что-то на голове: габариты головы произвольной модели
 * и коробка из квадов с заданными областями текстуры. Оба слоя (торт и клоунский набор)
 * берут размеры из самого большого собственного куба головы, поэтому подходят и людям, и свиньям.
 */
public final class HeadGeometry {
    /** Габариты (minX, minY, minZ, maxX, maxY, maxZ) в пикселях модели, считаются один раз на деталь. */
    private static final Map<ModelPart, float[]> BOUNDS = new WeakHashMap<>();

    private HeadGeometry() {
    }

    /** Габариты головы или null, если у детали нет собственных кубов. Перед головой минимальный Z. */
    public static float[] bounds(ModelPart head) {
        float[] cached = BOUNDS.get(head);
        if (cached != null) {
            return cached.length == 0 ? null : cached;
        }
        float[][] best = new float[1][];
        float[] bestVolume = {0.0F};
        head.visit(new PoseStack(), (pose, path, index, cube) -> {
            if (!path.isEmpty()) {
                return;   // только собственные кубы головы, без шляп и носов
            }
            float vol = (cube.maxX - cube.minX) * (cube.maxY - cube.minY) * (cube.maxZ - cube.minZ);
            if (vol > bestVolume[0]) {
                bestVolume[0] = vol;
                best[0] = new float[]{cube.minX, cube.minY, cube.minZ, cube.maxX, cube.maxY, cube.maxZ};
            }
        });
        BOUNDS.put(head, best[0] == null ? new float[0] : best[0]);
        return best[0];
    }

    /**
     * Коробка в пикселях модели. Передняя грань (-Z) берёт горизонтальный диапазон текстуры
     * frontU0..frontU1, остальные грани otherU0..otherU1; по вертикали всегда вся текстура.
     * Задняя грань рисуется только если withBack.
     */
    public static void box(PoseStack.Pose pose, VertexConsumer vc, int light, int argb,
                           float x0, float y0, float z0, float x1, float y1, float z1,
                           float frontU0, float frontU1, float otherU0, float otherU1, boolean withBack) {
        x0 /= 16.0F; x1 /= 16.0F; y0 /= 16.0F; y1 /= 16.0F; z0 /= 16.0F; z1 /= 16.0F;
        // front (-Z)
        quad(pose, vc, light, argb, 0, 0, -1, frontU0, 0.0F, frontU1, 1.0F,
                x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0);
        // top
        quad(pose, vc, light, argb, 0, -1, 0, otherU0, 0.0F, otherU1, 1.0F,
                x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0);
        // bottom
        quad(pose, vc, light, argb, 0, 1, 0, otherU0, 0.0F, otherU1, 1.0F,
                x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
        // left
        quad(pose, vc, light, argb, -1, 0, 0, otherU0, 0.0F, otherU1, 1.0F,
                x0, y0, z1, x0, y0, z0, x0, y1, z0, x0, y1, z1);
        // right
        quad(pose, vc, light, argb, 1, 0, 0, otherU0, 0.0F, otherU1, 1.0F,
                x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0);
        if (withBack) {
            quad(pose, vc, light, argb, 0, 0, 1, otherU0, 0.0F, otherU1, 1.0F,
                    x1, y0, z1, x0, y0, z1, x0, y1, z1, x1, y1, z1);
        }
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer vc, int light, int argb,
                             float nx, float ny, float nz, float u0, float v0, float u1, float v1,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz) {
        vertex(pose, vc, light, argb, nx, ny, nz, ax, ay, az, u0, v0);
        vertex(pose, vc, light, argb, nx, ny, nz, bx, by, bz, u1, v0);
        vertex(pose, vc, light, argb, nx, ny, nz, cx, cy, cz, u1, v1);
        vertex(pose, vc, light, argb, nx, ny, nz, dx, dy, dz, u0, v1);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer vc, int light, int argb,
                               float nx, float ny, float nz, float x, float y, float z, float u, float v) {
        vc.addVertex(pose, x, y, z)
                .setColor(argb)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
