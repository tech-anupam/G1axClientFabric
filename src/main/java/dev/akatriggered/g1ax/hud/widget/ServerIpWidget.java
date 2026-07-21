package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ServerInfo;

/** Current server address; hides in singleplayer. */
public final class ServerIpWidget extends HudWidget {

    public ServerIpWidget() {
        super("server-ip", "Server IP");
        defaultPlacement(Anchor.BOTTOM_RIGHT, 10, 34);
        setEnabled(false);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        ServerInfo server = MinecraftClient.getInstance().getCurrentServerEntry();
        String value = server != null ? server.address : "Singleplayer";
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "IP", value);
    }
}
