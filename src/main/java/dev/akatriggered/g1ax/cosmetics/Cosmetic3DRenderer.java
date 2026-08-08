package dev.akatriggered.g1ax.cosmetics;

import dev.akatriggered.g1ax.hook.VisualHooks;

/**
 * G1ax Custom 3D Vector Cosmetic Engine.
 *
 * <p>Exposes camera and player transformation parameters for procedural 3D world
 * rendering. Works alongside {@link AuraEngine} to calculate 3D world geometry.</p>
 */
public final class Cosmetic3DRenderer {

    private static boolean registered = false;

    public static void init() {
        if (registered) return;
        registered = true;
    }

    /** Returns camera X captured from the current render frame. */
    public static double cameraX() {
        return VisualHooks.cameraX;
    }

    /** Returns camera Y captured from the current render frame. */
    public static double cameraY() {
        return VisualHooks.cameraY;
    }

    /** Returns camera Z captured from the current render frame. */
    public static double cameraZ() {
        return VisualHooks.cameraZ;
    }
}
