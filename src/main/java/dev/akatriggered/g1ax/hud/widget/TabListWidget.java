package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Tab List HUD Widget: allows toggling and positioning the player list (Tab List)
 * directly from the Widgets tab and HUD Layout Editor.
 */
public final class TabListWidget extends HudWidget {

    public TabListWidget() {
        super("tab-list", "Tab List");
        defaultPlacement(Anchor.TOP_LEFT, 10, 106);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        int count = 0;
        if (client.getNetworkHandler() != null) {
            count = client.getNetworkHandler().getPlayerList().size();
        }
        String value = count > 0 ? count + " Players" : "Player List";
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "TAB", value);

        // Keep VisualHooks in sync with widget state
        VisualHooks.hideTabList = !isEnabled();
    }
}
