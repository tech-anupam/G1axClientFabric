package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.gui.DrawContext;

/**
 * Shared chrome for built-in widgets: a rounded "pill" card with an
 * accent label and value, using theme tokens. Renders vector shapes at native
 * 1:1 screen resolution for zero pixelation at any scale.
 */
final class WidgetChrome {

    private WidgetChrome() {
    }

    static void pill(DrawContext draw, Renderer renderer, Theme theme, HudWidget widget,
                     float x, float y, String label, String value) {
        float s = widget.scale();
        float padX = Math.round(7 * s);
        float padY = Math.round(4 * s);
        float gap = Math.round(5 * s);
        float labelW = renderer.textWidth(label);
        float valueW = renderer.textWidth(value);
        float textH = renderer.textHeight();

        float w = padX + labelW + gap + valueW + padX;
        float h = padY + textH + padY;
        widget.measured(w, h);

        float cornerR = Math.max(3f, 5f * s);
        renderer.roundedRect(draw, x, y, w, h, cornerR, theme.color("surface.raised").fade(0.85f));
        renderer.roundedOutline(draw, x, y, w, h, cornerR, 1f, theme.color("surface.stroke").fade(0.6f));
        renderer.text(draw, label, x + padX, y + padY, theme.color("accent.primary"));
        renderer.text(draw, value, x + padX + labelW + gap, y + padY, theme.color("text.primary"));
    }
}
