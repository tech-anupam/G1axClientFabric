package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.ColorSetting;
import dev.akatriggered.g1ax.module.setting.EnumSetting;
import dev.akatriggered.g1ax.module.setting.IntSetting;
import dev.akatriggered.g1ax.theme.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Custom Cursor module: draws a custom cursor (DOT, CROSSHAIR, POINTER, DIAMOND, GLOW_RING)
 * in GUIs and inventory menus.
 */
public final class CustomCursorModule extends Module {

    public enum CursorStyle { DOT, CROSSHAIR, POINTER, DIAMOND, GLOW_RING }

    private final EnumSetting<CursorStyle> style =
            add(new EnumSetting<>("Style", "Custom cursor shape", CursorStyle.CROSSHAIR));
    private final IntSetting size =
            add(new IntSetting("Size", "Cursor scale", 6, 3, 14));
    private final ColorSetting color =
            add(new ColorSetting("Color", "Cursor accent color", Color.hex("#6366F1")));
    private final BoolSetting trail =
            add(new BoolSetting("Glow Trail", "Render smooth cursor aura", true));

    public CustomCursorModule() {
        super("Custom Cursor", "Custom cursor in menus & GUIs", Category.RENDER);
    }

    /** Call from GUI render loop to draw custom cursor at (mx, my). */
    public void renderCursor(DrawContext ctx, double mx, double my) {
        if (!isEnabled()) return;

        int x = (int) mx;
        int y = (int) my;
        int s = size.get();
        Color accent = color.get();
        int argb = accent.argb();
        int shadow = 0xAA000000;

        if (trail.get()) {
            ctx.fill(x - s - 2, y - s - 2, x + s + 2, y + s + 2, accent.fade(0.15f).argb());
        }

        switch (style.get()) {
            case DOT -> {
                ctx.fill(x - 2, y - 2, x + 3, y + 3, shadow);
                ctx.fill(x - 1, y - 1, x + 2, y + 2, argb);
            }
            case CROSSHAIR -> {
                ctx.fill(x - s - 1, y - 1, x + s + 2, y + 2, shadow);
                ctx.fill(x - 1, y - s - 1, x + 2, y + s + 2, shadow);
                ctx.fill(x - s, y, x + s + 1, y + 1, argb);
                ctx.fill(x, y - s, x + 1, y + s + 1, argb);
            }
            case POINTER -> {
                // Precision pointer triangle shape
                ctx.fill(x, y, x + 2, y + s, argb);
                ctx.fill(x, y, x + s, y + 2, argb);
                ctx.fill(x + 1, y + 1, x + s - 1, y + s - 1, argb);
            }
            case DIAMOND -> {
                for (int i = -s; i <= s; i++) {
                    int w = s - Math.abs(i);
                    ctx.fill(x - w, y + i, x + w + 1, y + i + 1, argb);
                }
            }
            case GLOW_RING -> {
                for (int i = -s; i <= s; i++) {
                    for (int j = -s; j <= s; j++) {
                        double d = Math.sqrt(i * i + j * j);
                        if (d >= s - 1.2 && d <= s) {
                            ctx.fill(x + i, y + j, x + i + 1, y + j + 1, argb);
                        }
                    }
                }
            }
        }
    }
}
