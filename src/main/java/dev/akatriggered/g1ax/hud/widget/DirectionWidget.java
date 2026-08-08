package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Displays the player's current facing direction (cardinal + intercardinal)
 * and yaw angle in degrees.
 */
public final class DirectionWidget extends HudWidget {

    public DirectionWidget() {
        super("direction", "Direction");
        defaultPlacement(Anchor.TOP_LEFT, 10, 58);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        float yaw = client.player.getYaw() % 360f;
        if (yaw < 0f) yaw += 360f;
        String direction = yawToDirection(yaw);
        String value = direction + "  " + Math.round(yaw) + "°";
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "DIR", value);
    }

    private static String yawToDirection(float yaw) {
        // Minecraft yaw: 0=South, 90=West, 180=North, 270=East (wraps)
        // Adjust to compass: 0=North, 90=East, 180=South, 270=West
        float compass = (yaw + 180f) % 360f;
        int sector = (int) ((compass + 22.5f) / 45f) % 8;
        return switch (sector) {
            case 0 -> "N";
            case 1 -> "NE";
            case 2 -> "E";
            case 3 -> "SE";
            case 4 -> "S";
            case 5 -> "SW";
            case 6 -> "W";
            case 7 -> "NW";
            default -> "N";
        };
    }
}
