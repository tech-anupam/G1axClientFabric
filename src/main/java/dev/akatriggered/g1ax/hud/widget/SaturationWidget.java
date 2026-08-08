package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.HungerManager;

/**
 * Displays the player's current food saturation level.
 * Saturation is the "hidden" hunger buffer that depletes before the visible
 * hunger bar, useful to know for efficiency-conscious players.
 */
public final class SaturationWidget extends HudWidget {

    public SaturationWidget() {
        super("saturation", "Saturation");
        defaultPlacement(Anchor.TOP_LEFT, 10, 130);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        HungerManager hunger = client.player.getHungerManager();
        // Round to 1 decimal place for readability.
        float sat = hunger.getSaturationLevel();
        String value = String.format("%.1f", sat);
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "SAT", value);
    }
}
