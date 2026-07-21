package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Premium Compass / Direction Tape HUD widget: renders a smooth scrolling
 * direction tape (N, NE, E, SE, S, SW, W, NW) with tick marks and full axis
 * indicator (e.g. "South (+Z) • 180°"), just like Lunar and Feather clients.
 */
public final class CompassWidget extends HudWidget {

    private static final float WIDGET_W = 160;
    private static final float WIDGET_H = 24;

    public CompassWidget() {
        super("compass", "Compass");
        defaultPlacement(Anchor.TOP_RIGHT, 10, 10);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        measured(WIDGET_W, WIDGET_H);

        // Container backdrop
        renderer.roundedRect(draw, x, y, WIDGET_W, WIDGET_H, 6f, theme.color("surface.raised").fade(0.85f));
        renderer.roundedOutline(draw, x, y, WIDGET_W, WIDGET_H, 6f, 1f, theme.color("surface.stroke").fade(0.6f));

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            renderer.text(draw, "South (+Z) • 180°", x + 12, y + 6, theme.color("accent.primary"));
            return;
        }

        // Calculate smooth yaw angle (0..360)
        float rawYaw = client.player.getYaw() % 360;
        if (rawYaw < 0) {
            rawYaw += 360;
        }

        // Full direction text & axis
        String dirName = fullDirection(rawYaw);
        String degreesStr = String.format("%.0f°", rawYaw);
        String labelText = dirName + " • " + degreesStr;

        // Clip scrolling tick tape inside the container
        draw.enableScissor(Math.round(x + 2), Math.round(y + 2),
                Math.round(x + WIDGET_W - 2), Math.round(y + WIDGET_H - 2));

        float cx = x + WIDGET_W / 2f;
        float pixelsPerDegree = 1.2f;

        // Render direction labels (every 45 degrees: N, NE, E, SE, S, SW, W, NW)
        String[] markers = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        for (int i = 0; i < 8; i++) {
            float markerYaw = i * 45f;
            float diff = markerYaw - rawYaw;
            // Normalize diff to -180..180
            while (diff < -180) diff += 360;
            while (diff > 180) diff -= 360;

            float mx = cx + diff * pixelsPerDegree;
            if (mx >= x - 20 && mx <= x + WIDGET_W + 20) {
                String markerText = markers[i];
                boolean isCardinal = i % 2 == 0;
                Color textColor = isCardinal ? theme.color("accent.primary") : theme.color("text.secondary");

                float tw = renderer.textWidth(markerText);
                renderer.text(draw, markerText, mx - tw / 2f, y + 4, textColor);
            }
        }

        draw.disableScissor();

        // Center indicator notch (accent triangle / tick mark at top center)
        renderer.rect(draw, cx - 1, y, 2, 4, theme.color("accent.primary"));
        renderer.rect(draw, cx - 1, y + WIDGET_H - 4, 2, 4, theme.color("accent.primary"));
    }

    private static String fullDirection(float yaw) {
        if (yaw >= 337.5f || yaw < 22.5f) return "South (+Z)";
        if (yaw < 67.5f) return "South-West";
        if (yaw < 112.5f) return "West (-X)";
        if (yaw < 157.5f) return "North-West";
        if (yaw < 202.5f) return "North (-Z)";
        if (yaw < 247.5f) return "North-East";
        if (yaw < 292.5f) return "East (+X)";
        return "South-East";
    }
}
