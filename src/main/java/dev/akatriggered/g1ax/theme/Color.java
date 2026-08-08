package dev.akatriggered.g1ax.theme;

/**
 * Immutable ARGB color with float-friendly helpers for the render engine.
 * Stored as a packed int ({@code 0xAARRGGBB}) — the format both our shaders
 * and the vanilla gui pipeline consume.
 */
public record Color(int argb) {

    public static Color rgb(int r, int g, int b) {
        return rgba(r, g, b, 255);
    }

    public static Color rgba(int r, int g, int b, int a) {
        return new Color((clamp(a) << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b));
    }

    /** Parse {@code #RRGGBB} or {@code #AARRGGBB}. */
    public static Color hex(String hex) {
        String s = hex.startsWith("#") ? hex.substring(1) : hex;
        long v = Long.parseLong(s, 16);
        if (s.length() == 6) {
            v |= 0xFF000000L;
        }
        return new Color((int) v);
    }

    /**
     * Build a color from HSL. {@code h} in [0,360), {@code s} and {@code l} in
     * [0,1].
     * Lets theme presets share one hue and vary lightness/saturation instead of
     * hand-picking unrelated hex strings per accent.
     */
    public static Color hsl(float h, float s, float l) {
        float hh = ((h % 360f) + 360f) % 360f;
        float c = (1f - Math.abs(2f * l - 1f)) * s;
        float x = c * (1f - Math.abs((hh / 60f) % 2f - 1f));
        float m = l - c / 2f;

        float r, g, b;
        if (hh < 60) {
            r = c;
            g = x;
            b = 0;
        } else if (hh < 120) {
            r = x;
            g = c;
            b = 0;
        } else if (hh < 180) {
            r = 0;
            g = c;
            b = x;
        } else if (hh < 240) {
            r = 0;
            g = x;
            b = c;
        } else if (hh < 300) {
            r = x;
            g = 0;
            b = c;
        } else {
            r = c;
            g = 0;
            b = x;
        }

        return rgb(
                Math.round((r + m) * 255f),
                Math.round((g + m) * 255f),
                Math.round((b + m) * 255f));
    }

    public int alpha() {
        return (argb >>> 24) & 0xFF;
    }

    public int red() {
        return (argb >>> 16) & 0xFF;
    }

    public int green() {
        return (argb >>> 8) & 0xFF;
    }

    public int blue() {
        return argb & 0xFF;
    }

    /** Same color with alpha scaled by {@code factor in [0,1]}. */
    public Color fade(float factor) {
        return rgba(red(), green(), blue(), Math.round(alpha() * clamp01(factor)));
    }

    /** Same RGB with an explicit alpha. */
    public Color withAlpha(int a) {
        return rgba(red(), green(), blue(), a);
    }

    /** Moves this color toward white by {@code amount in [0,1]}. */
    public Color lightened(float amount) {
        float f = clamp01(amount);
        return rgba(
                Math.round(red() + (255 - red()) * f),
                Math.round(green() + (255 - green()) * f),
                Math.round(blue() + (255 - blue()) * f),
                alpha());
    }

    /** Moves this color toward black by {@code amount in [0,1]}. */
    public Color darkened(float amount) {
        float f = clamp01(amount);
        return rgba(
                Math.round(red() * (1f - f)),
                Math.round(green() * (1f - f)),
                Math.round(blue() * (1f - f)),
                alpha());
    }

    /** Linear interpolation toward {@code other} in RGBA space. */
    public Color lerp(Color other, float t) {
        float f = clamp01(t);
        return rgba(
                Math.round(red() + (other.red() - red()) * f),
                Math.round(green() + (other.green() - green()) * f),
                Math.round(blue() + (other.blue() - blue()) * f),
                Math.round(alpha() + (other.alpha() - alpha()) * f));
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}