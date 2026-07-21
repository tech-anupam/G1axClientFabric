package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;

/** Shows the biome the player is standing in. */
public final class BiomeWidget extends HudWidget {

    public BiomeWidget() {
        super("biome", "Biome");
        defaultPlacement(Anchor.TOP_LEFT, 10, 34);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }
        BlockPos pos = client.player.getBlockPos();
        RegistryEntry<Biome> biomeEntry = client.world.getBiome(pos);
        String biome = biomeEntry.getIdAsString();
        // Strip the "minecraft:" namespace for cleaner display.
        int colon = biome.indexOf(':');
        if (colon >= 0) {
            biome = biome.substring(colon + 1);
        }
        // Capitalise and prettify underscores.
        biome = biome.replace('_', ' ');
        if (!biome.isEmpty()) {
            biome = Character.toUpperCase(biome.charAt(0)) + biome.substring(1);
        }
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "BIOME", biome);
    }
}
