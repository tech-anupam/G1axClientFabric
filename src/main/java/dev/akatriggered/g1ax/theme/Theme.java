package dev.akatriggered.g1ax.theme;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A named set of design tokens: colors, radii, spacing. Everything the UI
 * draws resolves through a theme so switching themes restyles the entire
 * client live.
 *
 * <p>Token keys are dot-namespaced strings ({@code "surface.raised"},
 * {@code "accent.primary"}) rather than fields, so themes can be extended
 * or loaded from JSON without code changes.</p>
 */
public final class Theme {

    private final String id;
    private final String displayName;
    private final boolean dark;
    private final Map<String, Color> colors = new LinkedHashMap<>();

    // Shape tokens shared across the UI — small radii for a crisp web-card
    // look (these are logical GUI px; physical size doubles at GUI scale 2).
    private float radiusSmall = 3f;
    private float radiusMedium = 5f;
    private float radiusLarge = 8f;

    public Theme(String id, String displayName, boolean dark) {
        this.id = id;
        this.displayName = displayName;
        this.dark = dark;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public boolean isDark() {
        return dark;
    }

    public Theme set(String token, Color color) {
        colors.put(token, color);
        return this;
    }

    /** Resolve a color token; loud magenta fallback makes missing tokens obvious. */
    public Color color(String token) {
        return colors.getOrDefault(token, Color.rgb(255, 0, 255));
    }

    public boolean has(String token) {
        return colors.containsKey(token);
    }

    public float radiusSmall() {
        return radiusSmall;
    }

    public float radiusMedium() {
        return radiusMedium;
    }

    public float radiusLarge() {
        return radiusLarge;
    }

    public Theme radii(float small, float medium, float large) {
        this.radiusSmall = small;
        this.radiusMedium = medium;
        this.radiusLarge = large;
        return this;
    }

    /**
     * The built-in dark theme — G1ax's default look. A deep neutral surface
     * ramp with a warm amber accent; original palette, not lifted from any
     * existing client.
     */
    public static Theme emberDark() {
        return new Theme("ember-dark", "Ember Dark", true)
                .set("surface.base", Color.hex("#121316"))
                .set("surface.raised", Color.hex("#1A1C21"))
                .set("surface.overlay", Color.hex("#22252C"))
                .set("surface.stroke", Color.hex("#2E323B"))
                .set("text.primary", Color.hex("#ECEDEF"))
                .set("text.secondary", Color.hex("#9BA1AC"))
                .set("text.disabled", Color.hex("#5B616C"))
                .set("accent.primary", Color.hex("#F59E42"))
                .set("accent.soft", Color.hex("#4A3620"))
                .set("state.success", Color.hex("#4CC38A"))
                .set("state.warning", Color.hex("#E5B454"))
                .set("state.danger", Color.hex("#E5665C"))
                .set("shadow", Color.rgba(0, 0, 0, 140));
    }

    /** The built-in light counterpart. */
    public static Theme emberLight() {
        return new Theme("ember-light", "Ember Light", false)
                .set("surface.base", Color.hex("#F4F5F7"))
                .set("surface.raised", Color.hex("#FFFFFF"))
                .set("surface.overlay", Color.hex("#EAECEF"))
                .set("surface.stroke", Color.hex("#D5D9E0"))
                .set("text.primary", Color.hex("#1B1D22"))
                .set("text.secondary", Color.hex("#5C6370"))
                .set("text.disabled", Color.hex("#A2A8B3"))
                .set("accent.primary", Color.hex("#D97F1E"))
                .set("accent.soft", Color.hex("#F5E3CB"))
                .set("state.success", Color.hex("#22996B"))
                .set("state.warning", Color.hex("#B98A22"))
                .set("state.danger", Color.hex("#C74B41"))
                .set("shadow", Color.rgba(20, 22, 28, 60));
    }
}
