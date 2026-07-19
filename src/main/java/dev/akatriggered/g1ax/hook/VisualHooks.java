package dev.akatriggered.g1ax.hook;

/**
 * Static switchboard for visual mixin hooks (same pattern as {@link PerfHooks}):
 * volatile primitives the owning modules flip, read cheaply from render paths.
 */
public final class VisualHooks {

    private VisualHooks() {
    }

    /** Client world time override in ticks; -1 = off (TimeChanger module). */
    public static volatile long timeOverride = -1;

    /** FOV multiplier applied by the Zoom module; 1 = no zoom. */
    public static volatile float zoomFactor = 1f;

    /** Damage-tilt strength override; -1 = leave vanilla (NoHurtCam module). */
    public static volatile double hurtCamOverride = -1;

    /** Gamma override for Fullbright; -1 = off (never writes options.txt). */
    public static volatile double gammaOverride = -1;

    /** Replace vanilla screen backgrounds with the G1ax backdrop (Interface module). */
    public static volatile boolean customScreenBackdrops = true;

    /** Skip the "Loading terrain" chunk-map preview (Interface module). */
    public static volatile boolean skipChunkMapPreview = true;
}
