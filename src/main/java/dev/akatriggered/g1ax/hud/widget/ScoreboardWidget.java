package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;

/**
 * Scoreboard HUD Widget: allows toggling and positioning the sidebar
 * scoreboard directly from the Widgets tab and HUD Layout Editor.
 */
public final class ScoreboardWidget extends HudWidget {

    public ScoreboardWidget() {
        super("scoreboard", "Scoreboard");
        defaultPlacement(Anchor.TOP_RIGHT, 10, 82);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
            float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        String title = "Scoreboard";
        if (client.world != null) {
            Scoreboard scoreboard = client.world.getScoreboard();
            // Renamed from getNullableObjectiveForSlot in newer versions;
            // still nullable, just a shorter method name.
            ScoreboardObjective objective = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
            if (objective != null) {
                title = objective.getDisplayName().getString();
            }
        }
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "SB", title);

        // Keep VisualHooks in sync with widget state
        VisualHooks.hideScoreboardSidebar = !isEnabled();
    }
}