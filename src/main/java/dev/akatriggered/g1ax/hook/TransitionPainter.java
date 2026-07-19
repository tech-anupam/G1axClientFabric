package dev.akatriggered.g1ax.hook;

import net.minecraft.client.gui.DrawContext;

/**
 * Paints the G1ax look over transitional screens ("Loading terrain",
 * "Preparing resources", connect/progress screens). Static like
 * {@link SplashPainter} because these screens outlive any one service, but
 * unlike the splash the kernel IS up here, so TTF text is available.
 */
public final class TransitionPainter {

    private TransitionPainter() {
    }

    /**
     * Full-screen G1ax backdrop with centered status + optional progress.
     *
     * @param progress 0..1, or -1 for indeterminate
     * @return false if painting failed (caller should fall back to vanilla)
     */
    public static boolean paint(DrawContext ctx, String status, float progress) {
        try {
            var kernel = dev.akatriggered.g1ax.core.G1ax.get();
            var fonts = kernel == null ? null : kernel.services()
                    .find(dev.akatriggered.g1ax.font.FontManager.class).orElse(null);
            if (fonts == null || !fonts.ready()) {
                return false;
            }

            int w = ctx.getScaledWindowWidth();
            int h = ctx.getScaledWindowHeight();
            ctx.fillGradient(0, 0, w, h, 0xFF16181D, 0xFF121316);

            int cx = w / 2;
            int cy = h / 2;

            // Small wordmark above the status.
            float bw = fonts.width("G1AX", 16f, true);
            fonts.draw(ctx, "G1AX", cx - bw / 2f, cy - 34, 16f, 0xFFECEDEF, true);

            float sw = fonts.width(status, 9f, false);
            fonts.draw(ctx, status, cx - sw / 2f, cy - 4, 9f, 0xFF9BA1AC, false);

            // Progress bar (thin, flat) or indeterminate sweep.
            int barW = Math.min(220, w - 80);
            int barX = cx - barW / 2;
            int barY = cy + 16;
            ctx.fill(barX, barY, barX + barW, barY + 2, 0xFF22252C);
            if (progress >= 0) {
                int fill = Math.round(barW * Math.min(1f, progress));
                if (fill > 0) {
                    ctx.fill(barX, barY, barX + fill, barY + 2, 0xFFF59E42);
                }
            } else {
                // Sweeping segment for unknown duration.
                float t = (System.nanoTime() / 1_000_000_000f) % 1.4f / 1.4f;
                int segW = barW / 4;
                int start = Math.round((barW + segW) * t) - segW;
                int a = Math.max(0, start);
                int b = Math.min(barW, start + segW);
                if (b > a) {
                    ctx.fill(barX + a, barY, barX + b, barY + 2, 0xFFF59E42);
                }
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
