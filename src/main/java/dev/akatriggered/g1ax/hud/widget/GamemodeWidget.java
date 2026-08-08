package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.world.GameMode;

/**
 * Displays the player's current game mode (Survival, Creative, Adventure,
 * Spectator). Useful when switching modes frequently on servers.
 */
public final class GamemodeWidget extends HudWidget {

    public GamemodeWidget() {
        super("gamemode", "Gamemode");
        defaultPlacement(Anchor.TOP_LEFT, 10, 154);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.interactionManager == null) {
            return;
        }
        GameMode mode = client.interactionManager.getCurrentGameMode();
        String value = toDisplayName(mode);
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "MODE", value);
    }

    private static String toDisplayName(GameMode mode) {
        return switch (mode) {
            case SURVIVAL   -> "Survival";
            case CREATIVE   -> "Creative";
            case ADVENTURE  -> "Adventure";
            case SPECTATOR  -> "Spectator";
        };
    }
}
