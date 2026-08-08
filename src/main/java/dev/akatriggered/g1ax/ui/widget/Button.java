package dev.akatriggered.g1ax.ui.widget;

import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.ui.UIComponent;
import dev.akatriggered.g1ax.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

/**
 * Rounded push button with hover brighten, press scale-down, optional accent style,
 * and disabled state support.
 */
public class Button extends UIComponent {

    private final String label;
    private final Runnable action;
    private boolean accent;
    private boolean enabled = true;

    public Button(String label, Runnable action) {
        this.label = label;
        this.action = action;
    }

    /** Filled accent style for primary actions. */
    public Button accent() {
        this.accent = true;
        return this;
    }

    public Button setEnabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }

    public boolean isEnabled() {
        return enabled;
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        float r = ctx.theme().radiusMedium();

        // Press: shrink toward centre by up to 1.5px.
        float shrink = enabled ? press.get() * 1.5f : 0f;
        float bx = x + shrink;
        float by = y + shrink;
        float bw = width - 2 * shrink;
        float bh = height - 2 * shrink;

        if (!enabled) {
            Color disabledBg = ctx.theme().color("surface.base").fade(0.4f);
            ctx.renderer().roundedRect(draw, bx, by, bw, bh, r, disabledBg);
            ctx.renderer().roundedOutline(draw, bx, by, bw, bh, r, 1f, ctx.theme().color("surface.stroke").fade(0.3f));
            float tx = bx + (bw - ctx.renderer().textWidth(label)) / 2f;
            float ty = by + (bh - ctx.renderer().textHeight()) / 2f;
            ctx.renderer().text(draw, label, tx, ty, ctx.theme().color("text.disabled"));
            return;
        }

        Color base = accent ? ctx.theme().color("accent.primary") : ctx.theme().color("surface.overlay");
        Color hoverTint = accent
                ? base.lerp(Color.rgb(255, 255, 255), 0.12f * hover.get())
                : base.lerp(ctx.theme().color("surface.stroke"), 0.7f * hover.get());

        if (accent && hover.get() > 0.01f) {
            ctx.renderer().glow(draw, bx, by, bw, bh, r, 6,
                    base.fade(0.35f * hover.get()));
        }
        ctx.renderer().roundedRect(draw, bx, by, bw, bh, r, hoverTint);
        if (!accent) {
            ctx.renderer().roundedOutline(draw, bx, by, bw, bh, r, 1f, ctx.theme().color("surface.stroke"));
        }

        Color textColor = accent ? Color.rgb(24, 18, 8) : ctx.theme().color("text.primary");
        float tx = bx + (bw - ctx.renderer().textWidth(label)) / 2f;
        float ty = by + (bh - ctx.renderer().textHeight()) / 2f;
        ctx.renderer().text(draw, label, tx, ty, textColor);
    }

    @Override
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        if (!enabled) {
            return false;
        }
        if (button == 0 && action != null) {
            action.run();
            return true;
        }
        return false;
    }
}
