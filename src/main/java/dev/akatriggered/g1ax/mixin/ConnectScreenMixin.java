package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.TransitionPainter;
import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the vanilla connect screen ("Connecting to the server...",
 * "Joining world...") with the G1ax transition backdrop so text no longer
 * overlaps with UI elements. Falls back to vanilla if painting fails.
 */
@Mixin(ConnectScreen.class)
abstract class ConnectScreenMixin extends Screen {

    @Shadow
    private Text status;

    private ConnectScreenMixin() {
        super(null);
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void g1ax$customRender(DrawContext context, int mouseX, int mouseY, float delta,
                                   CallbackInfo ci) {
        if (!VisualHooks.customScreenBackdrops) {
            return;
        }
        String statusText = status != null ? status.getString() : "Connecting...";
        if (TransitionPainter.paint(context, statusText, -1f)) {
            ci.cancel();
        }
    }
}
