package dev.akatriggered.g1ax.hook;

import net.minecraft.client.gui.DrawContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Draws the G1ax loading screen. Static because the splash renders before
 * the kernel's services exist.
 *
 * <p>IMPORTANT: this runs while core shaders are still compiling, so it
 * must use ONLY plain fills — no fonts, no textures. Drawing text here
 * poisons the {@code gui_text} pipeline for the whole session. The wordmark
 * is therefore built from filled blocks (seven-segment style), which reads
 * as deliberate, web-style branding.</p>
 */
public final class SplashPainter {

    private static final Logger LOGGER = LoggerFactory.getLogger("G1ax/Splash");

    // Ember Dark tokens, inlined (theme service isn't up yet during splash).
    private static final int BG = 0xFF121316;
    private static final int BG_TOP = 0xFF16181D;
    private static final int ACCENT = 0xFFF59E42;
    private static final int TRACK = 0xFF22252C;
    private static final int TEXT_DIM = 0xFF5B616C;

    /**
     * 5x5 glyph rows for "G1AX" (1 = filled cell). Original blocky
     * letterforms — asset-free branding safe to draw with fills.
     */
    private static final int[][] G = {
            {0, 1, 1, 1, 0},
            {1, 0, 0, 0, 0},
            {1, 0, 1, 1, 0},
            {1, 0, 0, 1, 0},
            {0, 1, 1, 1, 0},
    };
    private static final int[][] ONE = {
            {0, 0, 1, 0, 0},
            {0, 1, 1, 0, 0},
            {0, 0, 1, 0, 0},
            {0, 0, 1, 0, 0},
            {0, 1, 1, 1, 0},
    };
    private static final int[][] A = {
            {0, 1, 1, 1, 0},
            {1, 0, 0, 0, 1},
            {1, 1, 1, 1, 1},
            {1, 0, 0, 0, 1},
            {1, 0, 0, 0, 1},
    };
    private static final int[][] X = {
            {1, 0, 0, 0, 1},
            {0, 1, 0, 1, 0},
            {0, 0, 1, 0, 0},
            {0, 1, 0, 1, 0},
            {1, 0, 0, 0, 1},
    };
    private static final int[][][] WORDMARK = {G, ONE, A, X};

    private static float smoothed;
    private static long fadeStart = -1;
    private static boolean broken;

    private SplashPainter() {
    }

    /** Paint the loading screen; silently disables itself if drawing fails. */
    public static void paint(DrawContext ctx, float progress, boolean complete) {
        if (broken) {
            return;
        }
        try {
            int w = ctx.getScaledWindowWidth();
            int h = ctx.getScaledWindowHeight();

            // Fade out over 500ms once loading completes.
            float alpha = 1f;
            if (complete) {
                if (fadeStart < 0) {
                    fadeStart = System.nanoTime();
                }
                alpha = 1f - Math.min(1f, (System.nanoTime() - fadeStart) / 500_000_000f);
                if (alpha <= 0f) {
                    return;
                }
            }

            smoothed = smoothed + (progress - smoothed) * 0.12f;

            // Backdrop: subtle vertical ramp.
            ctx.fillGradient(0, 0, w, h, withAlpha(BG_TOP, alpha), withAlpha(BG, alpha));

            int cx = w / 2;
            int cy = h / 2 - 14;

            // Prefer the crisp TTF wordmark (GUI_TEXTURED is available during
            // splash — vanilla draws its own logo with it). Fall back to the
            // block glyphs if fonts aren't ready or ever fail here.
            int cell = Math.max(2, Math.min(4, w / 160));
            boolean ttf = drawTtfWordmark(ctx, cx, cy, alpha);
            if (!ttf) {
                int glyphW = 5 * cell;
                int gap = cell * 2;
                int totalW = WORDMARK.length * glyphW + (WORDMARK.length - 1) * gap;
                int gx = cx - totalW / 2;
                int gy = cy - (5 * cell) / 2;
                for (int[][] glyph : WORDMARK) {
                    drawGlyph(ctx, glyph, gx, gy, cell, withAlpha(0xFFECEDEF, alpha));
                    gx += glyphW + gap;
                }
                ctx.fill(cx - totalW / 2, gy + 5 * cell + cell,
                        cx - totalW / 2 + totalW, gy + 5 * cell + cell + Math.max(1, cell / 2),
                        withAlpha(ACCENT, alpha));
            }

            // Progress bar: thin flat track with accent fill. No tip glow,
            // no tick marks — clean web-style.
            int barW = Math.min(240, w - 80);
            int barX = cx - barW / 2;
            int barY = cy + 5 * cell + 22;
            ctx.fill(barX, barY, barX + barW, barY + 2, withAlpha(TRACK, alpha));
            int fill = Math.round(barW * Math.max(0f, Math.min(1f, smoothed)));
            if (fill > 0) {
                ctx.fill(barX, barY, barX + fill, barY + 2, withAlpha(ACCENT, alpha));
            }

            // Percentage in crisp TTF once fonts are up; nothing before that.
            drawTtfPercent(ctx, cx, barY + 10, Math.round(smoothed * 100), alpha);

            // Mod count — shows how many Fabric mods are loaded.
            drawTtfModCount(ctx, cx, barY + 24, alpha);
        } catch (Throwable t) {
            broken = true;
            LOGGER.error("Splash painter failed — falling back to vanilla splash.", t);
        }
    }

    private static boolean ttfBroken;

    /** Try the FontManager wordmark; false if fonts aren't available. */
    private static boolean drawTtfWordmark(DrawContext ctx, int cx, int cy, float alpha) {
        if (ttfBroken) {
            return false;
        }
        try {
            var kernel = dev.akatriggered.g1ax.core.G1ax.get();
            if (kernel == null) {
                return false;
            }
            var fonts = kernel.services()
                    .find(dev.akatriggered.g1ax.font.FontManager.class).orElse(null);
            if (fonts == null || !fonts.ready()) {
                return false;
            }
            // Scale the wordmark down on small windows so the block never
            // collides with the progress bar.
            int h = ctx.getScaledWindowHeight();
            float titleSize = h < 200 ? 18f : 26f;
            float subSize = h < 200 ? 6f : 8f;
            float bw = fonts.width("G1AX", titleSize, true);
            fonts.draw(ctx, "G1AX", cx - bw / 2f, cy - titleSize * 0.7f - 4, titleSize,
                    withAlpha(0xFFECEDEF, alpha), true);
            float sw = fonts.width("C L I E N T", subSize, true);
            fonts.draw(ctx, "C L I E N T", cx - sw / 2f, cy + 8, subSize,
                    withAlpha(ACCENT, alpha), true);
            return true;
        } catch (Throwable t) {
            ttfBroken = true;
            return false;
        }
    }

    /** Percentage readout in TTF; silently skipped before fonts load. */
    private static void drawTtfPercent(DrawContext ctx, int cx, int y, int percent, float alpha) {
        if (ttfBroken) {
            return;
        }
        try {
            var kernel = dev.akatriggered.g1ax.core.G1ax.get();
            if (kernel == null) {
                return;
            }
            var fonts = kernel.services()
                    .find(dev.akatriggered.g1ax.font.FontManager.class).orElse(null);
            if (fonts == null || !fonts.ready()) {
                return;
            }
            String s = percent + "%";
            float sw = fonts.width(s, 8f, false);
            fonts.draw(ctx, s, cx - sw / 2f, y, 8f, withAlpha(TEXT_DIM, alpha), false);
        } catch (Throwable t) {
            ttfBroken = true;
        }
    }

    private static void drawGlyph(DrawContext ctx, int[][] glyph, int x, int y, int cell, int color) {
        for (int row = 0; row < glyph.length; row++) {
            for (int col = 0; col < glyph[row].length; col++) {
                if (glyph[row][col] == 1) {
                    ctx.fill(x + col * cell, y + row * cell,
                            x + (col + 1) * cell, y + (row + 1) * cell, color);
                }
            }
        }
    }

    private static int withAlpha(int argb, float alpha) {
        int a = Math.round(((argb >>> 24) & 0xFF) * alpha);
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    /** Mod count readout in TTF; silently skipped before fonts load. */
    private static void drawTtfModCount(DrawContext ctx, int cx, int y, float alpha) {
        if (ttfBroken) {
            return;
        }
        try {
            var kernel = dev.akatriggered.g1ax.core.G1ax.get();
            if (kernel == null) {
                return;
            }
            var fonts = kernel.services()
                    .find(dev.akatriggered.g1ax.font.FontManager.class).orElse(null);
            if (fonts == null || !fonts.ready()) {
                return;
            }
            int modCount = net.fabricmc.loader.api.FabricLoader.getInstance().getAllMods().size();
            String s = "Loading " + modCount + " mods";
            float sw = fonts.width(s, 7f, false);
            fonts.draw(ctx, s, cx - sw / 2f, y, 7f, withAlpha(TEXT_DIM, alpha), false);
        } catch (Throwable t) {
            // Silently skip — non-critical.
        }
    }
}
