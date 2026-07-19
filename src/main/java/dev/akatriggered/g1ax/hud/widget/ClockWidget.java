package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.gui.DrawContext;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Real-world clock (HH:mm). */
public final class ClockWidget extends HudWidget {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public ClockWidget() {
        super("clock", "Clock");
        defaultPlacement(Anchor.BOTTOM_RIGHT, 10, 10);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "TIME", LocalTime.now().format(FORMAT));
    }
}
