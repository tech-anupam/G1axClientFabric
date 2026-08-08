package dev.akatriggered.g1ax.gui;

import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.ui.UIComponent;
import dev.akatriggered.g1ax.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Consumer;

/**
 * Standalone button-style tab switcher: [ Mods ] [ Cosmetics ] [ Widgets ] [ Waypoints ]
 */
public final class TabBar extends UIComponent {

    public static final String TAB_MODS      = "mods";
    public static final String TAB_COSMETICS = "cosmetics";
    public static final String TAB_WIDGETS   = "widgets";
    public static final String TAB_WAYPOINTS = "waypoints";

    private static final String[][] TABS = {
            {TAB_MODS, "Mods"},
            {TAB_COSMETICS, "Cosmetics"},
            {TAB_WIDGETS, "Widgets"},
            {TAB_WAYPOINTS, "Waypoints"}
    };

    private static final float TAB_W = 74f;
    private static final float TAB_GAP = 5f;
    public static final float W = TABS.length * TAB_W + (TABS.length - 1) * TAB_GAP; // 311px
    public static final float H = 24f;

    private final String active;
    private final Consumer<String> onSelect;

    public TabBar(String active, Consumer<String> onSelect) {
        this.active = active;
        this.onSelect = onSelect;
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        for (int i = 0; i < TABS.length; i++) {
            float tx = x + i * (TAB_W + TAB_GAP);
            boolean isActive = active.equals(TABS[i][0]);
            boolean hovered = ctx.mouseX() >= tx && ctx.mouseX() < tx + TAB_W
                    && ctx.mouseY() >= y && ctx.mouseY() < y + height;

            Color bg = isActive
                    ? ctx.theme().color("accent.soft")
                    : Color.rgba(20, 24, 36, (int) (140 + (hovered ? 40 : 0)));

            Color border = isActive
                    ? ctx.theme().color("accent.primary")
                    : Color.rgba(255, 255, 255, (int) (20 + (hovered ? 30 : 0)));

            // Separate button pill shape
            ctx.renderer().roundedRect(draw, tx, y, TAB_W, height, 6f, bg);
            ctx.renderer().roundedOutline(draw, tx, y, TAB_W, height, 6f, 1f, border);

            Color textCol = isActive
                    ? ctx.theme().color("accent.primary")
                    : (hovered ? ctx.theme().color("text.primary") : ctx.theme().color("text.secondary"));

            String label = TABS[i][1];
            float tw = ctx.renderer().textWidth(label);
            ctx.renderer().text(draw, label, tx + (TAB_W - tw) / 2f,
                    y + (height - ctx.renderer().textHeight()) / 2f, textCol);
        }
    }

    @Override
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        for (int i = 0; i < TABS.length; i++) {
            float tx = x + i * (TAB_W + TAB_GAP);
            if (mx >= tx && mx < tx + TAB_W && my >= y && my < y + height) {
                if (!active.equals(TABS[i][0])) {
                    onSelect.accept(TABS[i][0]);
                }
                return true;
            }
        }
        return false;
    }
}
