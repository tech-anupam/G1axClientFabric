package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * FPS Counter HUD Widget: displays live frames-per-second with accent glow.
 */
public final class FpsWidget extends HudWidget {

    private static final float W = 75f;
    private static final float H = 22f;

    public FpsWidget() {
        super("fps", "FPS Display");
        defaultPlacement(Anchor.TOP_LEFT, 10, 10);
        setEnabled(false);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        measured(W, H);

        MinecraftClient client = MinecraftClient.getInstance();
        int fps = client.getCurrentFps();
        String label = fps + " FPS";

        renderer.roundedRect(draw, x, y, W, H, 5f, Color.rgba(14, 18, 28, 160));
        renderer.roundedOutline(draw, x, y, W, H, 5f, 1f, Color.rgba(255, 255, 255, 30));

        Color col = fps >= 60 ? Color.hex("#10B981") : (fps >= 30 ? Color.hex("#F59E0B") : Color.hex("#EF4444"));
        float tw = renderer.textWidth(label);
        renderer.text(draw, label, x + (W - tw) / 2f, y + (H - renderer.textHeight()) / 2f, col);
    }
}
