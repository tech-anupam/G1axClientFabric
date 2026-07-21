package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

/**
 * Moveable Off-hand HUD widget: displays the item held in the player's off-hand
 * as a standalone, freely positionable HUD element.
 */
public final class OffhandWidget extends HudWidget {

    private static final float SIZE = 26;
    private static final float PADDING = 4;

    public OffhandWidget() {
        super("offhand", "Off-hand");
        defaultPlacement(Anchor.BOTTOM_LEFT, 190, 50);
        setEnabled(false); // Off by default, opt-in
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        float w = SIZE;
        float h = SIZE;
        measured(w, h);

        renderer.roundedRect(draw, x, y, w, h, 6f, theme.color("surface.raised").fade(0.85f));
        renderer.roundedOutline(draw, x, y, w, h, 6f, 1f, theme.color("surface.stroke").fade(0.6f));

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            renderer.text(draw, "Off", x + 5, y + 7, theme.color("accent.primary"));
            return;
        }

        ItemStack offhand = client.player.getEquippedStack(EquipmentSlot.OFFHAND);
        if (!offhand.isEmpty()) {
            int ix = Math.round(x + (w - 16) / 2f);
            int iy = Math.round(y + (h - 16) / 2f);
            draw.drawItem(offhand, ix, iy);
            draw.drawStackOverlay(client.textRenderer, offhand, ix, iy);
        }
    }
}
