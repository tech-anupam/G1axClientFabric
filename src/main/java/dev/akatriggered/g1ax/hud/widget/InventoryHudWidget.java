package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

/**
 * Moveable Inventory HUD widget: renders the player's 9-slot hotbar and main
 * inventory grid directly on the HUD. Fully customizable and moveable in the
 * HUD Layout Editor.
 */
public final class InventoryHudWidget extends HudWidget {

    private static final int SLOT_SIZE = 18;
    private static final int PADDING = 4;

    public InventoryHudWidget() {
        super("inventory-hud", "Inventory HUD");
        defaultPlacement(Anchor.BOTTOM_LEFT, 10, 50);
        setEnabled(false); // Off by default, opt-in
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        int cols = 9;
        int rows = 3;
        float invW = cols * SLOT_SIZE + PADDING * 2;
        float invH = (rows + 1) * SLOT_SIZE + PADDING * 3;
        measured(invW, invH);

        if (client.player == null) {
            // Preview box for layout editor
            renderer.roundedRect(draw, x, y, invW, invH, 6f, theme.color("surface.raised").fade(0.85f));
            renderer.roundedOutline(draw, x, y, invW, invH, 6f, 1f, theme.color("surface.stroke"));
            renderer.text(draw, "Inventory HUD", x + 8, y + 8, theme.color("accent.primary"));
            return;
        }

        PlayerInventory inv = client.player.getInventory();

        // Backdrop
        renderer.roundedRect(draw, x, y, invW, invH, 6f, theme.color("surface.raised").fade(0.85f));
        renderer.roundedOutline(draw, x, y, invW, invH, 6f, 1f, theme.color("surface.stroke").fade(0.6f));

        // Main Inventory Grid (slots 9..35)
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int slotIndex = 9 + row * cols + col;
                ItemStack stack = inv.getStack(slotIndex);
                float sx = x + PADDING + col * SLOT_SIZE;
                float sy = y + PADDING + row * SLOT_SIZE;
                drawSlot(draw, stack, Math.round(sx), Math.round(sy));
            }
        }

        // Divider
        float divY = y + PADDING + rows * SLOT_SIZE + 1;
        renderer.rect(draw, x + PADDING, divY, invW - PADDING * 2, 1, theme.color("surface.stroke").fade(0.5f));

        // Hotbar Row (slots 0..8)
        for (int col = 0; col < cols; col++) {
            ItemStack stack = inv.getStack(col);
            float sx = x + PADDING + col * SLOT_SIZE;
            float sy = divY + 2;
            boolean selected = inv.getSelectedSlot() == col;
            if (selected) {
                renderer.roundedRect(draw, sx, sy, SLOT_SIZE, SLOT_SIZE, 3f, theme.color("accent.soft"));
            }
            drawSlot(draw, stack, Math.round(sx), Math.round(sy));
        }
    }

    private void drawSlot(DrawContext draw, ItemStack stack, int sx, int sy) {
        if (!stack.isEmpty()) {
            draw.drawItem(stack, sx + 1, sy + 1);
            draw.drawStackOverlay(MinecraftClient.getInstance().textRenderer, stack, sx + 1, sy + 1);
        }
    }
}