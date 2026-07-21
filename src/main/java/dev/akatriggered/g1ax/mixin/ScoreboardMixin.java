package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hides the sidebar scoreboard when the Scoreboard module's sidebar
 * toggle is active. Injected at HEAD of the sidebar render method.
 */
@Mixin(InGameHud.class)
abstract class ScoreboardMixin {

    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V",
            at = @At("HEAD"), cancellable = true)
    private void g1ax$hideScoreboard(DrawContext context, ScoreboardObjective objective,
                                     CallbackInfo ci) {
        if (VisualHooks.hideScoreboardSidebar) {
            ci.cancel();
        }
    }
}
