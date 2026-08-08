package dev.akatriggered.g1ax.module;

import com.google.gson.JsonObject;
import dev.akatriggered.g1ax.anim.AnimationEngine;
import dev.akatriggered.g1ax.config.ConfigManager;
import dev.akatriggered.g1ax.config.ConfigSection;
import dev.akatriggered.g1ax.core.Service;
import dev.akatriggered.g1ax.core.ServiceRegistry;
import dev.akatriggered.g1ax.event.EventBus;
import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.events.KeyboardEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Registry and lifecycle owner for all {@link Module}s: registration,
 * keybind toggling, search, and profile persistence.
 */
public final class ModuleManager implements Service, ConfigSection {

    private final Map<String, Module> modules = new LinkedHashMap<>();
    private EventBus bus;

    @Override
    public String name() {
        return "module-manager";
    }

    @Override
    public void init(ServiceRegistry registry) {
        bus = registry.get(EventBus.class);
        AnimationEngine animations = registry.find(AnimationEngine.class).orElse(null);

        registerBuiltins(registry);

        for (Module module : modules.values()) {
            module.bindBus(bus);
            if (module.isEnabled()) {
                bus.subscribe(module);
            }
            if (animations != null) {
                animations.track(module.activation());
            }
        }

        // Keybind toggling listens on the manager itself.
        bus.subscribe(this);

        // Persistence: attach after modules exist so restore hits real objects.
        registry.find(ConfigManager.class).ifPresent(config -> config.attach(this));
    }

    /** Built-in modules register here as features land. */
    private void registerBuiltins(ServiceRegistry registry) {
        // ── Combat ────────────────────────────────────────────────────────────
        register(new dev.akatriggered.g1ax.module.impl.AutoRespawnModule());
        register(new dev.akatriggered.g1ax.module.impl.HitboxesModule());
        register(new dev.akatriggered.g1ax.module.impl.LowFireModule());

        // ── Movement ──────────────────────────────────────────────────────────
        register(new dev.akatriggered.g1ax.module.impl.ToggleSprintModule());
        register(new dev.akatriggered.g1ax.module.impl.ToggleSneakModule());

        // ── Render ────────────────────────────────────────────────────────────
        register(new dev.akatriggered.g1ax.module.impl.FullbrightModule());
        register(new dev.akatriggered.g1ax.module.impl.ZoomModule());
        register(new dev.akatriggered.g1ax.module.impl.CrosshairModule());
        register(new dev.akatriggered.g1ax.module.impl.FreelookModule());
        register(new dev.akatriggered.g1ax.module.impl.BlockOutlineModule());
        register(new dev.akatriggered.g1ax.module.impl.BlockHighlightModule());
        register(new dev.akatriggered.g1ax.module.impl.HitColorModule());
        register(new dev.akatriggered.g1ax.module.impl.TimeChangerModule());
        register(new dev.akatriggered.g1ax.module.impl.NoFogModule());
        register(new dev.akatriggered.g1ax.module.impl.NoWeatherModule());
        register(new dev.akatriggered.g1ax.module.impl.FovChangerModule());
        register(new dev.akatriggered.g1ax.module.impl.MotionBlurModule());
        register(new dev.akatriggered.g1ax.module.impl.CapeTweaksModule());
        register(new dev.akatriggered.g1ax.module.impl.TotemParticleModule());
        register(new dev.akatriggered.g1ax.module.impl.NoHurtCamModule());
        register(new dev.akatriggered.g1ax.module.impl.ItemPhysicsModule());
        register(new dev.akatriggered.g1ax.module.impl.ParticleCustomizerModule());
        register(new dev.akatriggered.g1ax.module.impl.AuraModule());

        // ── HUD ───────────────────────────────────────────────────────────────
        // Note: Coords, CPS, ArmorStatus, PotionStatus are handled by HUD Widgets.
        register(new dev.akatriggered.g1ax.module.impl.SubtitlesTweaksModule());
        register(new dev.akatriggered.g1ax.module.impl.ScoreboardModule());
        register(new dev.akatriggered.g1ax.module.impl.TabListModule());
        register(new dev.akatriggered.g1ax.module.impl.DamageIndicatorModule());
        register(new dev.akatriggered.g1ax.module.impl.TNTTimerModule());

        // ── Utility ───────────────────────────────────────────────────────────
        register(new dev.akatriggered.g1ax.module.impl.WaypointsModule());
        register(new dev.akatriggered.g1ax.module.impl.ChatLoggerModule());
        register(new dev.akatriggered.g1ax.module.impl.CustomCursorModule());
        register(new dev.akatriggered.g1ax.module.impl.ParticleLimitModule());
        register(new dev.akatriggered.g1ax.module.impl.EntityCullModule());
        register(new dev.akatriggered.g1ax.module.impl.NoPotionToastModule());
        register(new dev.akatriggered.g1ax.module.impl.NametagHideModule());

        // ── Client ────────────────────────────────────────────────────────────
        register(new dev.akatriggered.g1ax.module.impl.DynamicFpsModule());
        register(new dev.akatriggered.g1ax.module.impl.PerformanceModule());
        registry.find(dev.akatriggered.g1ax.theme.ThemeManager.class)
                .ifPresent(themes -> register(new dev.akatriggered.g1ax.module.impl.AppearanceModule(themes)));
        register(new dev.akatriggered.g1ax.module.impl.InterfaceModule());
    }

    public void register(Module module) {
        modules.put(module.id(), module);
    }

    public List<Module> all() {
        return new ArrayList<>(modules.values());
    }

    public Optional<Module> byId(String id) {
        return Optional.ofNullable(modules.get(id));
    }

    public List<Module> byCategory(Category category) {
        return modules.values().stream()
                .filter(m -> m.category() == category)
                .toList();
    }

    /** Case-insensitive fuzzy search over name and description, best first. */
    public List<Module> search(String query) {
        String q = query.toLowerCase(Locale.ROOT).trim();
        if (q.isEmpty()) {
            return all();
        }
        record Scored(Module module, int score) {
        }
        List<Scored> scored = new ArrayList<>();
        for (Module module : modules.values()) {
            String moduleName = module.displayName().toLowerCase(Locale.ROOT);
            int score;
            if (moduleName.startsWith(q)) {
                score = 3;
            } else if (moduleName.contains(q)) {
                score = 2;
            } else if (module.description().toLowerCase(Locale.ROOT).contains(q)) {
                score = 1;
            } else {
                continue;
            }
            scored.add(new Scored(module, score));
        }
        return scored.stream()
                .sorted(Comparator.comparingInt((Scored s) -> s.score()).reversed())
                .map(Scored::module)
                .toList();
    }

    @Listen
    public void onKey(KeyboardEvent event) {
        if (event.action() != KeyboardEvent.Action.PRESS) {
            return;
        }
        for (Module module : modules.values()) {
            if (module.keybind().isBound() && module.keybind().get() == event.key()) {
                module.toggle();
            }
        }
    }

    // --- persistence -----------------------------------------------------

    @Override
    public String configId() {
        return "modules";
    }

    @Override
    public JsonObject saveConfig() {
        JsonObject json = new JsonObject();
        for (Module module : modules.values()) {
            json.add(module.id(), module.saveState());
        }
        return json;
    }

    @Override
    public void loadConfig(JsonObject json) {
        for (Module module : modules.values()) {
            if (json.has(module.id()) && json.get(module.id()).isJsonObject()) {
                module.loadState(json.getAsJsonObject(module.id()));
            }
        }
    }
}
