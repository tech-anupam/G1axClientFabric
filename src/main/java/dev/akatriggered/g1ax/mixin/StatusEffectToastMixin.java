package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.toast.Toast;
import net.minecraft.client.toast.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Suppresses toasts when NoPotionToast module is active.
 */
@Mixin(ToastManager.class)
abstract class StatusEffectToastMixin {

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void g1ax$suppressToast(Toast toast, CallbackInfo ci) {
        if (VisualHooks.hidePotionToasts) {
            if (toast instanceof SystemToast) {
                ci.cancel();
            }
        }
    }
}
