package dev.akatriggered.g1ax.gui;

import dev.akatriggered.g1ax.anim.AnimationEngine;
import dev.akatriggered.g1ax.config.ConfigManager;
import dev.akatriggered.g1ax.core.Service;
import dev.akatriggered.g1ax.core.ServiceRegistry;
import dev.akatriggered.g1ax.event.EventBus;
import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.events.KeyboardEvent;
import dev.akatriggered.g1ax.hud.HudEditor;
import dev.akatriggered.g1ax.hud.HudManager;
import dev.akatriggered.g1ax.module.ModuleManager;
import dev.akatriggered.g1ax.promo.ModrinthCatalog;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.ThemeManager;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/**
 * One key, one surface: {@code `} toggles the G1ax menu. The menu itself
 * has tabs (Mods / Widgets / G1axMods); the HUD drag editor opens from the
 * Widgets tab and returns to it. Config is saved every time either screen
 * closes, so settings survive any kind of exit.
 */
public final class GuiService implements Service {

    private Renderer renderer;
    private ThemeManager themes;
    private AnimationEngine animations;
    private ModuleManager modules;
    private HudManager hud;
    private ModrinthCatalog catalog;
    private ConfigManager config;

    @Override
    public String name() {
        return "gui-service";
    }

    @Override
    public void init(ServiceRegistry registry) {
        renderer = registry.get(Renderer.class);
        themes = registry.get(ThemeManager.class);
        animations = registry.get(AnimationEngine.class);
        modules = registry.get(ModuleManager.class);
        hud = registry.get(HudManager.class);
        catalog = registry.get(ModrinthCatalog.class);
        config = registry.find(ConfigManager.class).orElse(null);
        registry.get(EventBus.class).subscribe(this);

        // Swap vanilla's TitleScreen for the G1ax home screen.
        dev.akatriggered.g1ax.hook.GameHooks.setScreenReplacer(screen -> {
            if (screen instanceof net.minecraft.client.gui.screen.TitleScreen) {
                return new MainMenu(renderer, themes, animations);
            }
            return screen;
        });
    }

    /** Persist everything now (called when a G1ax screen closes). */
    public void saveNow() {
        if (config != null) {
            config.save();
        }
    }

    public void openMenu(MinecraftClient client, String tab) {
        client.setScreen(new ClickGui(renderer, themes, animations, modules, hud, catalog, this, tab));
    }

    public void openMods(MinecraftClient client) {
        openMenu(client, TabBar.TAB_MODS);
    }

    /** Widgets tab — where the "Edit Layout" button lives. */
    public void openWidgets(MinecraftClient client) {
        openMenu(client, TabBar.TAB_WIDGETS);
    }

    public void openHudEditor(MinecraftClient client) {
        client.setScreen(new HudEditor(renderer, themes, animations, hud, this));
    }

    @Listen
    public void onKey(KeyboardEvent event) {
        if (event.action() != KeyboardEvent.Action.PRESS
                || event.key() != GLFW.GLFW_KEY_GRAVE_ACCENT) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen == null) {
            openMods(client);
        } else if (client.currentScreen instanceof ClickGui
                || client.currentScreen instanceof HudEditor) {
            client.currentScreen.close();
        }
    }
}
