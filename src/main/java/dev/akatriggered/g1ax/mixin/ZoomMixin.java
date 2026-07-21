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
 * Also reduces mouse sensitivity proportionally for cinematic-feel zoom.
 */
@Mixin(GameRenderer.class)
abstract class ZoomMixin {

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void g1ax$applyZoom(Camera camera, float tickDelta, boolean changingFov,
                                CallbackInfoReturnable<Float> cir) {
        float factor = VisualHooks.zoomFactor;
        if (factor != 1f) {
            cir.setReturnValue(cir.getReturnValue() * factor);
        }
    }
}
