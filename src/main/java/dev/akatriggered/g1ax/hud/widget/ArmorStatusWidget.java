package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Armor durability widget: displays equipped armor pieces with item icon,
 * durability bar, and exact durability percentage text.
 */
public final class ArmorStatusWidget extends HudWidget {

    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public ArmorStatusWidget() {
        super("armor-status", "Armor Status");
        defaultPlacement(Anchor.TOP_RIGHT, 10, 80);
    }

    private static final class ArmorEntry {
        final ItemStack stack;
        final String label;
        final Color color;
        final float percent;

        ArmorEntry(ItemStack stack, String label, Color color, float percent) {
            this.stack = stack;
            this.label = label;
            this.color = color;
            this.percent = percent;
        }
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();

        List<ArmorEntry> entries = new ArrayList<>();

        if (client.player != null) {
            for (EquipmentSlot slot : SLOTS) {
                ItemStack stack = client.player.getEquippedStack(slot);
                if (!stack.isEmpty()) {
                    if (stack.isDamageable()) {
                        int max = stack.getMaxDamage();
                        int current = max - stack.getDamage();
                        float frac = (float) current / (float) max;
                        int percent = Math.round(frac * 100f);

                        Color statusCol = frac > 0.5f ? theme.color("state.success")
                                : frac > 0.2f ? theme.color("state.warning") : theme.color("state.danger");

                        entries.add(new ArmorEntry(stack, percent + "%", statusCol, frac));
                    } else {
                        entries.add(new ArmorEntry(stack, "100%", theme.color("state.success"), 1.0f));
                    }
                }
            }
        }

        // Preview mode if empty (HUD editor or no armor equipped)
        if (entries.isEmpty()) {
            entries.add(new ArmorEntry(new ItemStack(Items.DIAMOND_HELMET), "100%", theme.color("state.success"), 1.0f));
            entries.add(new ArmorEntry(new ItemStack(Items.DIAMOND_CHESTPLATE), "75%", theme.color("state.success"), 0.75f));
            entries.add(new ArmorEntry(new ItemStack(Items.DIAMOND_LEGGINGS), "40%", theme.color("state.warning"), 0.40f));
            entries.add(new ArmorEntry(new ItemStack(Items.DIAMOND_BOOTS), "15%", theme.color("state.danger"), 0.15f));
        }

        float pad = 6f;
        float rowH = 18f;
        float w = 78f;
        float h = pad * 2 + entries.size() * rowH;
        measured(w, h);

        // Glassmorphic translucent panel
        renderer.roundedRect(draw, x, y, w, h, 6f, theme.color("surface.raised").fade(0.75f));
        renderer.roundedOutline(draw, x, y, w, h, 6f, 1f, theme.color("surface.stroke").fade(0.6f));

        float currY = y + pad;
        for (ArmorEntry entry : entries) {
            // Draw Item Icon
            draw.drawItem(entry.stack, Math.round(x + pad), Math.round(currY + 1));

            // Durability Bar under icon
            if (entry.percent < 1.0f) {
                renderer.rect(draw, x + pad, currY + 16, 16 * entry.percent, 1.5f, entry.color);
            }

            // Durability Percentage Text
            renderer.text(draw, entry.label, x + pad + 20, currY + (rowH - renderer.textHeight()) / 2f, entry.color);

            currY += rowH;
        }
    }
}
