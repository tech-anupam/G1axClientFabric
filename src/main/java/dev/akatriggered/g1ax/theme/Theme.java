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
                .set("surface.base", Color.hex("#111319"))
                .set("surface.raised", Color.hex("#181B24"))
                .set("surface.overlay", Color.hex("#222634"))
                .set("surface.stroke", Color.hex("#2E3447"))
                .set("text.primary", Color.hex("#F8FAFC"))
                .set("text.secondary", Color.hex("#94A3B8"))
                .set("text.disabled", Color.hex("#475569"))
                .set("accent.primary", Color.hex("#3B82F6"))
                .set("accent.soft", Color.hex("#1E293B"))
                .set("state.success", Color.hex("#22C55E"))
                .set("state.warning", Color.hex("#F59E0B"))
                .set("state.danger", Color.hex("#E11D48"))
                .set("shadow", Color.rgba(0, 0, 0, 160));
    }

    /** The built-in light counterpart. */
    public static Theme emberLight() {
        return new Theme("ember-light", "Ember Light", false)
                .set("surface.base", Color.hex("#F1F5F9"))
                .set("surface.raised", Color.hex("#FFFFFF"))
                .set("surface.overlay", Color.hex("#E2E8F0"))
                .set("surface.stroke", Color.hex("#CBD5E1"))
                .set("text.primary", Color.hex("#0F172A"))
                .set("text.secondary", Color.hex("#475569"))
                .set("text.disabled", Color.hex("#94A3B8"))
                .set("accent.primary", Color.hex("#2563EB"))
                .set("accent.soft", Color.hex("#DBEAFE"))
                .set("state.success", Color.hex("#16A34A"))
                .set("state.warning", Color.hex("#D97706"))
                .set("state.danger", Color.hex("#DC2626"))
                .set("shadow", Color.rgba(20, 22, 28, 60));
    }

    /**
     * Crystal Clear — a deep navy + violet frosted-glass aesthetic.
     * Cool complement to Ember Dark; reminiscent of Lunar Client's translucent
     * panels with a signature indigo accent.
     */
    public static Theme crystalClear() {
        return new Theme("crystal-clear", "Crystal Clear", true)
                .set("surface.base", Color.hex("#0A0C14"))
                .set("surface.raised", Color.hex("#121524"))
                .set("surface.overlay", Color.hex("#1C2035"))
                .set("surface.stroke", Color.hex("#2B3152"))
                .set("text.primary", Color.hex("#F1F5F9"))
                .set("text.secondary", Color.hex("#8891C2"))
                .set("text.disabled", Color.hex("#434874"))
                .set("accent.primary", Color.hex("#6366F1"))
                .set("accent.soft", Color.hex("#1E1B4B"))
                .set("state.success", Color.hex("#22C55E"))
                .set("state.warning", Color.hex("#F59E0B"))
                .set("state.danger", Color.hex("#E11D48"))
                .set("shadow", Color.rgba(5, 5, 20, 180));
    }
}
