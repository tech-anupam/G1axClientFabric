package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Zoom hook: scales the computed FOV while the Zoom module's key is held.
 *
 * <p>The smooth interpolation runs HERE (in getFov, called every render frame)
 * rather than in a TickEvent (20 Hz), so the zoom glides smoothly at any FPS.
 * {@link VisualHooks#zoomFactor} is the <em>target</em> multiplier set by
 * {@link dev.akatriggered.g1ax.module.impl.ZoomModule}; we lerp a separate
 * "display factor" toward it each frame using {@code tickDelta}.</p>
 *
 * <p>Mouse sensitivity is reduced proportionally by {@link VisualHooks#zoomSensitivity}
 * (written by ZoomModule) — see ZoomSensitivityMixin.</p>
 */
@Mixin(GameRenderer.class)
abstract class ZoomMixin {

    /** Per-frame smooth zoom state. Separate from the module's target. */
    private static float g1ax$displayFactor = 1f;
    private static long g1ax$lastNanos = 0L;

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void g1ax$applyZoom(Camera camera, float tickDelta, boolean changingFov,
                                CallbackInfoReturnable<Float> cir) {
        float targetFactor = VisualHooks.zoomFactor; // set by ZoomModule (1/level or 1)
        boolean smoothing = VisualHooks.zoomSmooth;

        if (!smoothing) {
            // Snap mode — just apply directly.
            g1ax$displayFactor = targetFactor;
        } else {
            // Wall-clock delta-time lerp so speed is FPS-independent.
            long now = System.nanoTime();
            if (g1ax$lastNanos == 0L) {
                g1ax$lastNanos = now;
            }
            float dt = Math.min((now - g1ax$lastNanos) / 1_000_000_000f, 0.1f); // cap at 100ms
            g1ax$lastNanos = now;

            float speed = VisualHooks.zoomSmoothSpeed; // configurable, e.g. 0.15
            // Exponential decay: displayFactor moves toward targetFactor each frame.
            // Using dt-adjusted factor: alpha = 1 - (1 - speed)^(dt / (1/60))
            float alpha = 1f - (float) Math.pow(1.0 - speed, dt * 60.0);
            g1ax$displayFactor += (targetFactor - g1ax$displayFactor) * alpha;
            // Snap when close enough to avoid perpetual drift.
            if (Math.abs(g1ax$displayFactor - targetFactor) < 0.001f) {
                g1ax$displayFactor = targetFactor;
            }
        }

        float factor = g1ax$displayFactor;
        if (factor != 1f) {
            cir.setReturnValue(cir.getReturnValue() * factor);
        }
    }
}
