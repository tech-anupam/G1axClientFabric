package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/**
 * CPS Counter HUD Widget: tracks left & right mouse clicks per second.
 */
public final class CpsWidget extends HudWidget {

    private static final float W = 95f;
    private static final float H = 22f;

    private static final List<Long> leftClicks = new ArrayList<>();
    private static final List<Long> rightClicks = new ArrayList<>();

    public static void recordLeftClick() {
        leftClicks.add(System.currentTimeMillis());
    }

    public static void recordRightClick() {
        rightClicks.add(System.currentTimeMillis());
    }

    public CpsWidget() {
        super("cps", "CPS Display");
        defaultPlacement(Anchor.TOP_LEFT, 10, 40);
        setEnabled(false);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        measured(W, H);

        long now = System.currentTimeMillis();
        leftClicks.removeIf(time -> now - time > 1000);
        rightClicks.removeIf(time -> now - time > 1000);

        String text = leftClicks.size() + " | " + rightClicks.size() + " CPS";

        renderer.roundedRect(draw, x, y, W, H, 5f, Color.rgba(14, 18, 28, 160));
        renderer.roundedOutline(draw, x, y, W, H, 5f, 1f, Color.rgba(255, 255, 255, 30));

        float tw = renderer.textWidth(text);
        renderer.text(draw, text, x + (W - tw) / 2f, y + (H - renderer.textHeight()) / 2f, Color.rgb(255, 255, 255));
    }
}
