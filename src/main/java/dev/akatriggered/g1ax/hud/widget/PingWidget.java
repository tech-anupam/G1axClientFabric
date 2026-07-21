package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

/**
 * Real network latency to the current server. Uses the keep-alive
 * round-trip measurement from {@link dev.akatriggered.g1ax.mixin.PingMixin}
 * for accurate ms values. Falls back to the server-reported latency from
 * the player list if the measurement isn't available yet.
 */
public final class PingWidget extends HudWidget {

    public PingWidget() {
        super("ping", "Ping");
        defaultPlacement(Anchor.TOP_LEFT, 10, 58);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        String value = "-";
        if (client.getNetworkHandler() != null && client.player != null) {
            // Prefer the real measured ping from keep-alive packets.
            int measured = VisualHooks.measuredPingMs;
            if (measured >= 0) {
                value = measured + "ms";
            } else {
                // Fall back to server-reported latency (often stale/0).
                PlayerListEntry entry = client.getNetworkHandler()
                        .getPlayerListEntry(client.player.getUuid());
                if (entry != null && entry.getLatency() > 0) {
                    value = entry.getLatency() + "ms";
                }
            }
        }
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "PING", value);
    }
}
