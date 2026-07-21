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
 *
 * NOTE (1.21.11): {@code onKey} dropped separate {@code key}/{@code scancode}/
 * {@code modifiers} int params in favor of a single {@code KeyInput} record
 * (key(), scancode(), modifiers() -- confirmed from Yarn docs). {@code action}
 * is NOT part of KeyInput (press/release/repeat is the event type, not the
 * key's identity) so it stays as its own int parameter.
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