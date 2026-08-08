package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;

/**
 * Displays the player's current chunk X/Z coordinates.
 */
public final class ChunkWidget extends HudWidget {

    public ChunkWidget() {
        super("chunk", "Chunk");
        defaultPlacement(Anchor.TOP_LEFT, 10, 82);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        BlockPos pos = client.player.getBlockPos();
        int cx = pos.getX() >> 4;
        int cz = pos.getZ() >> 4;
        String value = cx + ", " + cz;
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "CHUNK", value);
    }
}
