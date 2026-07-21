package dev.akatriggered.g1ax.hud;

import com.google.gson.JsonObject;
import dev.akatriggered.g1ax.config.ConfigManager;
import dev.akatriggered.g1ax.config.ConfigSection;
import dev.akatriggered.g1ax.event.EventBus;
import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.events.Render2DEvent;
import dev.akatriggered.g1ax.core.Service;
import dev.akatriggered.g1ax.core.ServiceRegistry;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.ThemeManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Owns the HUD widget registry, manages placement/rendering, and saves layout.
 */
public final class HudManager implements Service, ConfigSection {

    private final Map<String, HudWidget> widgets = new LinkedHashMap<>();
    private Renderer renderer;
    private ThemeManager themes;
    private boolean suspended = false;

    @Override
    public String name() {
        return "hud-manager";
    }

    @Override
    public void init(ServiceRegistry registry) {
        renderer = registry.get(Renderer.class);
        themes = registry.get(ThemeManager.class);

        // Register built-in HUD widgets
        register(new dev.akatriggered.g1ax.hud.widget.FpsWidget());
        register(new dev.akatriggered.g1ax.hud.widget.ClockWidget());
        register(new dev.akatriggered.g1ax.hud.widget.CoordsWidget());
        register(new dev.akatriggered.g1ax.hud.widget.ServerIpWidget());
        register(new dev.akatriggered.g1ax.hud.widget.PingWidget());
        register(new dev.akatriggered.g1ax.hud.widget.ReachWidget());
        register(new dev.akatriggered.g1ax.hud.widget.KeystrokesWidget());
        register(new dev.akatriggered.g1ax.hud.widget.ArrowCountWidget());
        register(new dev.akatriggered.g1ax.hud.widget.CpsWidget());
        register(new dev.akatriggered.g1ax.hud.widget.PotCountWidget());
        register(new dev.akatriggered.g1ax.hud.widget.SpeedWidget());
        register(new dev.akatriggered.g1ax.hud.widget.TotemCountWidget());
        register(new dev.akatriggered.g1ax.hud.widget.PotionStatusWidget());
        register(new dev.akatriggered.g1ax.hud.widget.ArmorStatusWidget());
        register(new dev.akatriggered.g1ax.hud.widget.CompassWidget());
        register(new dev.akatriggered.g1ax.hud.widget.BiomeWidget());
        register(new dev.akatriggered.g1ax.hud.widget.DayCountWidget());
        register(new dev.akatriggered.g1ax.hud.widget.MemoryWidget());
        register(new dev.akatriggered.g1ax.hud.widget.TpsWidget());
        register(new dev.akatriggered.g1ax.hud.widget.ScoreboardWidget());
        register(new dev.akatriggered.g1ax.hud.widget.TabListWidget());
        register(new dev.akatriggered.g1ax.hud.widget.InventoryHudWidget());
        register(new dev.akatriggered.g1ax.hud.widget.OffhandWidget());
        register(new dev.akatriggered.g1ax.hud.widget.ComboWidget());
        register(new dev.akatriggered.g1ax.hud.widget.TargetHudWidget());

        registry.get(EventBus.class).subscribe(this);
        registry.find(ConfigManager.class).ifPresent(config -> config.attach(this));
    }

    public void register(HudWidget widget) {
        widgets.put(widget.id(), widget);
    }

    public Optional<HudWidget> get(String id) {
        return Optional.ofNullable(widgets.get(id));
    }

    public List<HudWidget> all() {
        return new ArrayList<>(widgets.values());
    }

    public void setSuspended(boolean suspended) {
        this.suspended = suspended;
    }

    @Listen
    public void onRender2D(Render2DEvent event) {
        if (suspended || !(event.drawContext() instanceof DrawContext draw)) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getDebugHud().shouldShowDebugHud()) {
            return; // stay out of F3's way
        }
        int sw = draw.getScaledWindowWidth();
        int sh = draw.getScaledWindowHeight();
        for (HudWidget widget : widgets.values()) {
            if (!widget.isEnabled()) {
                continue;
            }
            try {
                float rx = widget.resolveX(sw);
                float ry = widget.resolveY(sh);
                widget.render(draw, renderer, themes.active(), rx, ry, event.tickDelta());
            } catch (Throwable t) {
                widget.setEnabled(false);
                org.slf4j.LoggerFactory.getLogger("G1ax/HUD")
                        .error("Widget '{}' threw during render — disabled.", widget.id(), t);
            }
        }
    }

    // --- persistence -----------------------------------------------------

    @Override
    public String configId() {
        return "hud";
    }

    @Override
    public JsonObject saveConfig() {
        JsonObject json = new JsonObject();
        for (HudWidget widget : widgets.values()) {
            json.add(widget.id(), widget.save());
        }
        return json;
    }

    @Override
    public void loadConfig(JsonObject json) {
        for (HudWidget widget : widgets.values()) {
            if (json.has(widget.id()) && json.get(widget.id()).isJsonObject()) {
                widget.load(json.getAsJsonObject(widget.id()));
            }
        }
    }
}