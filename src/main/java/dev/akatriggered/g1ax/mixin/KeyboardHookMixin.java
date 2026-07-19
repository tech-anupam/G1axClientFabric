package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.GameHooks;
import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Feeds raw keyboard input into the G1ax event bus before the game
 * processes it, and swallows the input when a listener cancels.
 */
@Mixin(Keyboard.class)
abstract class KeyboardHookMixin {

    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void g1ax$onKey(long window, int action, KeyInput input, CallbackInfo ci) {
        if (GameHooks.fireKey(input.key(), input.scancode(), input.modifiers(), action)) {
            ci.cancel();
        }
    }
}
