package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.GameHooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fires {@code GuiOpenEvent} whenever the game swaps screens (cancelling
 * keeps the current screen), and swaps vanilla's TitleScreen for the G1ax
 * main menu.
 */
@Mixin(MinecraftClient.class)
abstract class ScreenHookMixin {

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen g1ax$swapTitle(Screen screen) {
        return GameHooks.replaceScreen(screen);
    }

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void g1ax$onSetScreen(Screen screen, CallbackInfo ci) {
        if (GameHooks.fireGuiOpen(screen)) {
            ci.cancel();
        }
    }
}
