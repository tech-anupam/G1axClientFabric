package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Shows the in-game day count derived from world time. */
public final class DayCountWidget extends HudWidget {

    public DayCountWidget() {
        super("day-count", "Day Count");
        defaultPlacement(Anchor.TOP_LEFT, 10, 58);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return;
        }
        long day = client.world.getTimeOfDay() / 24000L + 1;
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "DAY", String.valueOf(day));
    }
}
