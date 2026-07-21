package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lowers or suppresses first-person fire overlay when LowFire module is active.
 */
@Mixin(InGameHud.class)
abstract class LowFireMixin {

    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
    private void g1ax$lowFireOverlay(DrawContext context, Identifier texture, float opacity, CallbackInfo ci) {
        if (VisualHooks.lowFire && texture != null && texture.getPath().contains("fire")) {
            ci.cancel();
        }
    }
}
