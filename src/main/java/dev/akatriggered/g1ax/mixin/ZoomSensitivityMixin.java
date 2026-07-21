package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reduces mouse sensitivity while zooming, giving the zoom a cinematic
 * feel instead of jittery snapping. Multiplies the accumulated cursor
 * delta by {@link VisualHooks#zoomSensitivity}.
 *
 * NOTE (1.21.11): {@code Mouse.updateMouse} now takes a single
 * {@code timeDelta} argument — deltaX/deltaY are no longer method
 * parameters, they're computed internally and stored in the
 * {@code cursorDeltaX}/{@code cursorDeltaY} fields. Shadowing those
 * fields and scaling them at TAIL is more version-stable than trying
 * to hit a local-variable ordinal inside the method body, which shifts
 * every time Mojang touches the method internals.
 */
@Mixin(Mouse.class)
abstract class ZoomSensitivityMixin {

    @Shadow
    private double cursorDeltaX;

    @Shadow
    private double cursorDeltaY;

    @Inject(method = "updateMouse", at = @At("TAIL"))
    private void g1ax$scaleDeltas(double timeDelta, CallbackInfo ci) {
        float sens = VisualHooks.zoomSensitivity;
        if (sens != 1f) {
            this.cursorDeltaX *= sens;
            this.cursorDeltaY *= sens;
        }
    }
}