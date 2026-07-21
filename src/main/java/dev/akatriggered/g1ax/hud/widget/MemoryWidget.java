package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.gui.DrawContext;

/** Shows Java heap memory usage (used / max). */
public final class MemoryWidget extends HudWidget {

    public MemoryWidget() {
        super("memory", "Memory");
        defaultPlacement(Anchor.TOP_RIGHT, 10, 34);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
            float x, float y, float tickDelta) {
        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long max = rt.maxMemory() / (1024 * 1024);
        String value = used + " / " + max + " MB";
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "MEM", value);
    }
}
