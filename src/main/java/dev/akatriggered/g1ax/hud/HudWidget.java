package dev.akatriggered.g1ax.hud;

import com.google.gson.JsonObject;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.gui.DrawContext;

/**
 * A movable, resizable HUD element. Position is stored as an anchor corner
 * plus offset so widgets keep their intent across resizes. Scale factor
 * allows resizing individual widgets (0.5x .. 2.5x).
 */
public abstract class HudWidget {

    public enum Anchor { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

    private final String id;
    private final String displayName;

    private Anchor anchor = Anchor.TOP_LEFT;
    private float offsetX = 10;
    private float offsetY = 10;
    private float scale = 1.0f;
    private boolean enabled = false;

    // Measured each frame by the widget itself.
    protected float width = 60;
    protected float height = 16;

    protected HudWidget(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    /** Set the default placement (used until a saved layout overrides it). */
    protected void defaultPlacement(Anchor anchor, float offsetX, float offsetY) {
        this.anchor = anchor;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public float width() {
        return width;
    }

    public float height() {
        return height;
    }

    public float scale() {
        return scale;
    }

    public void setScale(float scale) {
        this.scale = Math.max(0.4f, Math.min(2.5f, scale));
    }

    public float scaledWidth() {
        return width * scale;
    }

    public float scaledHeight() {
        return height * scale;
    }

    /** Record the size measured during render (used for anchoring and editor hit-tests). */
    public void measured(float width, float height) {
        this.width = width;
        this.height = height;
    }

    public Anchor anchor() {
        return anchor;
    }

    // --- placement -------------------------------------------------------

    /** Resolved x for the current screen size taking scale into account. */
    public float resolveX(int screenWidth) {
        return switch (anchor) {
            case TOP_LEFT, BOTTOM_LEFT -> offsetX;
            case TOP_RIGHT, BOTTOM_RIGHT -> screenWidth - offsetX - scaledWidth();
        };
    }

    /** Resolved y for the current screen size taking scale into account. */
    public float resolveY(int screenHeight) {
        return switch (anchor) {
            case TOP_LEFT, TOP_RIGHT -> offsetY;
            case BOTTOM_LEFT, BOTTOM_RIGHT -> screenHeight - offsetY - scaledHeight();
        };
    }

    /** Move to an absolute position, re-deriving the nearest anchor + offset. */
    public void placeAt(float x, float y, int screenWidth, int screenHeight) {
        float sw = scaledWidth();
        float sh = scaledHeight();
        boolean left = x + sw / 2f < screenWidth / 2f;
        boolean top = y + sh / 2f < screenHeight / 2f;
        anchor = top ? (left ? Anchor.TOP_LEFT : Anchor.TOP_RIGHT)
                : (left ? Anchor.BOTTOM_LEFT : Anchor.BOTTOM_RIGHT);
        offsetX = left ? x : screenWidth - x - sw;
        offsetY = top ? y : screenHeight - y - sh;
    }

    // --- rendering -------------------------------------------------------

    /**
     * Draw the widget at its resolved position. Implementations should also
     * update {@link #width}/{@link #height} to their measured size.
     */
    public abstract void render(DrawContext draw, Renderer renderer, Theme theme,
                                float x, float y, float tickDelta);

    // --- persistence -----------------------------------------------------

    public JsonObject save() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("anchor", anchor.name());
        json.addProperty("offsetX", offsetX);
        json.addProperty("offsetY", offsetY);
        json.addProperty("scale", scale);
        return json;
    }

    public void load(JsonObject json) {
        try {
            if (json.has("enabled")) {
                enabled = json.get("enabled").getAsBoolean();
            }
            if (json.has("anchor")) {
                anchor = Anchor.valueOf(json.get("anchor").getAsString());
            }
            if (json.has("offsetX")) {
                offsetX = json.get("offsetX").getAsFloat();
            }
            if (json.has("offsetY")) {
                offsetY = json.get("offsetY").getAsFloat();
            }
            if (json.has("scale")) {
                scale = Math.max(0.4f, Math.min(2.5f, json.get("scale").getAsFloat()));
            }
        } catch (Exception ignored) {
            // Malformed layout entry: keep defaults.
        }
    }
}
