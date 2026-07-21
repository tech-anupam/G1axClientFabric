package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hides or modifies the player tab list based on the TabList module
 * settings. Cancels the entire render when hide-all is active.
 */
@Mixin(PlayerListHud.class)
abstract class TabListMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void g1ax$hideTabList(DrawContext context, int scaledWindowWidth,
                                  Scoreboard scoreboard, ScoreboardObjective objective,
                                  CallbackInfo ci) {
        if (VisualHooks.hideTabList) {
            ci.cancel();
        }
    }
}
