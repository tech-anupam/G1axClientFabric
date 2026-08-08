package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;

/**
 * Displays the block light level at the player's feet position (0–15).
 * Useful for checking spawn-safe locations.
 */
public final class LightLevelWidget extends HudWidget {

    public LightLevelWidget() {
        super("light_level", "Light Level");
        defaultPlacement(Anchor.TOP_LEFT, 10, 106);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }
        BlockPos pos = client.player.getBlockPos();
        int blockLight = client.world.getLightLevel(LightType.BLOCK, pos);
        int skyLight = client.world.getLightLevel(LightType.SKY, pos);
        String value = blockLight + " / " + skyLight;
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "LIGHT", value);
    }
}
