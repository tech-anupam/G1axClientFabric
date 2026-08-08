package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents player body/head rotation while Freelook is active so the player stays
 * facing forward, while accumulating mouse movements into 360° Freelook camera angles.
 */
@Mixin(Entity.class)
abstract class CameraLockMixin {

    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void g1ax$lockLookDuringFreelook(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        if (VisualHooks.freelookActive) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null && client.options != null) {
                double sensitivity = client.options.getMouseSensitivity().getValue() * 0.6 + 0.2;
                double multiplier = sensitivity * sensitivity * sensitivity * 8.0;

                VisualHooks.freelookYaw += (float) (cursorDeltaX * multiplier * 0.15);
                VisualHooks.freelookPitch = (float) Math.max(-90.0, Math.min(90.0, VisualHooks.freelookPitch + (cursorDeltaY * multiplier * 0.15)));
            }
            ci.cancel();
        }
    }
}
