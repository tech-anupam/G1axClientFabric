package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces every vanilla screen background (panorama, dirt, darkening)
 * with the G1ax backdrop, so Select World / Multiplayer / Options match
 * the client. Toggleable via the Interface module; G1ax's own screens
 * never call renderBackground, so they're unaffected.
 */
@Mixin(Screen.class)
abstract class ScreenBackdropMixin {

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void g1ax$customBackdrop(DrawContext context, int mouseX, int mouseY, float delta,
                                     CallbackInfo ci) {
        if (!VisualHooks.customScreenBackdrops) {
            return;
        }
        int w = context.getScaledWindowWidth();
        int h = context.getScaledWindowHeight();
        boolean inWorld = MinecraftClient.getInstance().world != null;
        if (inWorld) {
            // Translucent dim over the (blurred) game.
            context.fill(0, 0, w, h, 0x66121316);
        } else {
            // Full menu backdrop: deep vertical ramp, no panorama.
            context.fillGradient(0, 0, w, h, 0xFF16181D, 0xFF121316);
        }
        ci.cancel();
    }
}
