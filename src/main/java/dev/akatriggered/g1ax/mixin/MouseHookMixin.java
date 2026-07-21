package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.GameHooks;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Feeds raw mouse input into the G1ax event bus before the game processes
 * it, and swallows the input when a listener cancels.
 *
 * NOTE (1.21.11): {@code onMouseButton} dropped separate {@code button}/
 * {@code mods} int params in favor of a single {@code MouseInput} record
 * (button() + modifiers() accessors). {@code onMouseScroll} and
 * {@code onCursorPos} are unchanged.
 */
@Mixin(Mouse.class)
abstract class MouseHookMixin {

    @Inject(method = "onMouseButton", at = @At("HEAD"), cancellable = true)
    private void g1ax$onMouseButton(long window, MouseInput input, int action, CallbackInfo ci) {
        if (GameHooks.fireMouseButton(input.button(), action)) {
            ci.cancel();
        }
    }

    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void g1ax$onMouseScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (GameHooks.fireMouseScroll(vertical)) {
            ci.cancel();
        }
    }

    @Inject(method = "onCursorPos", at = @At("HEAD"))
    private void g1ax$onCursorPos(long window, double x, double y, CallbackInfo ci) {
        GameHooks.fireMouseMove(x, y);
    }
}