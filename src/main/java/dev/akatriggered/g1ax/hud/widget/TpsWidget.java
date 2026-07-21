package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.gui.DrawContext;

/**
 * Estimated server TPS readout, derived from server time-update packet
 * intervals tracked by PacketTimingMixin → VisualHooks.
 */
public final class TpsWidget extends HudWidget {

    public TpsWidget() {
        super("tps", "TPS");
        defaultPlacement(Anchor.TOP_RIGHT, 10, 58);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        float tps = VisualHooks.estimatedTps;
        String value = tps < 0 ? "?" : String.format("%.1f", Math.min(20f, tps));
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "TPS", value);
    }
}
