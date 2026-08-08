package dev.akatriggered.g1ax.theme;

import com.google.gson.JsonObject;
import dev.akatriggered.g1ax.config.ConfigSection;
import dev.akatriggered.g1ax.core.Service;
import dev.akatriggered.g1ax.core.ServiceRegistry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Owns the theme catalogue and the active theme. UI components read tokens
 * through {@link #active()} every frame, so switching themes restyles
 * everything immediately; listeners exist for components that cache derived
 * resources (e.g. pre-tinted textures).
 */
public final class ThemeManager implements Service, ConfigSection {

    private final Map<String, Theme> themes = new LinkedHashMap<>();
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
    private Theme active;

    @Override
    public String name() {
        return "theme-manager";
    }

    @Override
    public void init(ServiceRegistry registry) {
        register(Theme.emberDark());
        register(Theme.emberLight());
        register(Theme.crystalClear());
        if (active == null) {
            active = themes.get("ember-dark");
        }
        // Persist the theme choice; attach also hydrates from the profile.
        registry.find(dev.akatriggered.g1ax.config.ConfigManager.class)
                .ifPresent(config -> config.attach(this));
    }

    public void register(Theme theme) {
        themes.put(theme.id(), theme);
    }

    /** The theme all UI should currently resolve tokens from. Never null after init. */
    public Theme active() {
        return active;
    }

    public List<Theme> all() {
        return new ArrayList<>(themes.values());
    }

    /** Switch by id; unknown ids are ignored so bad configs can't null the theme. */
    public void setActive(String id) {
        Theme theme = themes.get(id);
        if (theme != null && theme != active) {
            active = theme;
            listeners.forEach(Runnable::run);
        }
    }

    /** Notified after every theme switch. */
    public void onThemeChanged(Runnable listener) {
        listeners.add(listener);
    }

    // --- persistence -----------------------------------------------------

    @Override
    public String configId() {
        return "theme";
    }

    @Override
    public JsonObject saveConfig() {
        JsonObject json = new JsonObject();
        json.addProperty("active", active != null ? active.id() : "ember-dark");
        return json;
    }

    @Override
    public void loadConfig(JsonObject json) {
        if (json.has("active")) {
            setActive(json.get("active").getAsString());
        }
    }
}
