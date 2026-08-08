package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

/**
 * Ping HUD Widget: displays live server network latency.
 */
public final class PingWidget extends HudWidget {

    private static final float W = 80f;
    private static final float H = 22f;

    public PingWidget() {
        super("ping", "Ping Display");
        defaultPlacement(Anchor.TOP_LEFT, 10, 70);
        setEnabled(false);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        measured(W, H);

        MinecraftClient client = MinecraftClient.getInstance();
        int ping = 0;
        if (client.getNetworkHandler() != null && client.player != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) {
                ping = entry.getLatency();
            }
        }

        String label = ping + " ms";
        renderer.roundedRect(draw, x, y, W, H, 5f, Color.rgba(14, 18, 28, 160));
        renderer.roundedOutline(draw, x, y, W, H, 5f, 1f, Color.rgba(255, 255, 255, 30));

        Color col = ping < 80 ? Color.hex("#10B981") : (ping < 160 ? Color.hex("#F59E0B") : Color.hex("#EF4444"));
        float tw = renderer.textWidth(label);
        renderer.text(draw, label, x + (W - tw) / 2f, y + (H - renderer.textHeight()) / 2f, col);
    }
}
