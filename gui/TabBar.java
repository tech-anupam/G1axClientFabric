package dev.akatriggered.g1ax.gui;

import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.ui.UIComponent;
import dev.akatriggered.g1ax.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Consumer;

/**
 * Compact segmented tab switcher for the menu window: Mods | Widgets |
 * G1axMods. A small pill control, not a full-width bar.
 */
public final class TabBar extends UIComponent {

    public static final String TAB_MODS = "mods";
    public static final String TAB_WIDGETS = "widgets";
    public static final String TAB_G1AXMODS = "g1axmods";

    private static final String[][] TABS = {
            {TAB_MODS, "Mods"},
            {TAB_WIDGETS, "Widgets"},
            {TAB_G1AXMODS, "G1axMods"},
    };

    public static final float W = 232;
    public static final float H = 22;

    private final String active;
    private final Consumer<String> onSelect;

    public TabBar(String active, Consumer<String> onSelect) {
        this.active = active;
        this.onSelect = onSelect;
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        // Container.
        ctx.renderer().roundedRect(draw, x, y, width, height, 6f, ctx.theme().color("surface.overlay"));
        ctx.renderer().roundedOutline(draw, x, y, width, height, 6f, 1f, ctx.theme().color("surface.stroke"));

        float segW = width / TABS.length;
        for (int i = 0; i < TABS.length; i++) {
            float sx = x + i * segW;
            boolean isActive = active.equals(TABS[i][0]);
            boolean hovered = ctx.mouseX() >= sx && ctx.mouseX() < sx + segW
                    && ctx.mouseY() >= y && ctx.mouseY() < y + height;
            if (isActive) {
                ctx.renderer().roundedRect(draw, sx + 2, y + 2, segW - 4, height - 4, 4f,
                        ctx.theme().color("accent.soft"));
            }
            Color text = isActive ? ctx.theme().color("accent.primary")
                    : hovered ? ctx.theme().color("text.primary") : ctx.theme().color("text.secondary");
            String label = TABS[i][1];
            float tw = ctx.renderer().textWidth(label);
            ctx.renderer().text(draw, label, sx + (segW - tw) / 2f,
                    y + (height - ctx.renderer().textHeight()) / 2f, text);
        }
    }

    @Override
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        float segW = width / TABS.length;
        int index = (int) ((mx - x) / segW);
        if (index >= 0 && index < TABS.length && !active.equals(TABS[index][0])) {
            onSelect.accept(TABS[index][0]);
        }
        return true;
    }
}
