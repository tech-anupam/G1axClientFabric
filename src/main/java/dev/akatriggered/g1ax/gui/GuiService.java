package dev.akatriggered.g1ax.gui;

import dev.akatriggered.g1ax.anim.AnimationEngine;
import dev.akatriggered.g1ax.config.ConfigManager;
import dev.akatriggered.g1ax.core.Service;
import dev.akatriggered.g1ax.core.ServiceRegistry;
import dev.akatriggered.g1ax.event.EventBus;
import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.events.TickEvent;
import dev.akatriggered.g1ax.hud.HudEditor;
import dev.akatriggered.g1ax.hud.HudManager;
import dev.akatriggered.g1ax.module.ModuleManager;
import dev.akatriggered.g1ax.promo.ModrinthCatalog;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.ThemeManager;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Manages the G1ax menu lifecycle. The menu-toggle key is registered as a
 * proper Fabric {@link KeyBinding} so users rebind it from
 * Options → Controls → Key Binds (defaults to DELETE).
 */
public final class GuiService implements Service {

    private Renderer renderer;
    private ThemeManager themes;
    private AnimationEngine animations;
    private ModuleManager modules;
    private HudManager hud;
    private ModrinthCatalog catalog;
    private ConfigManager config;

    /**
     * Custom key-bind category (1.21.9+ replaced the old MISC_CATEGORY etc.
     * string constants with a proper KeyBinding.Category type that mods must
     * register themselves). Shows up as "G1ax Client" in Controls → Key Binds.
     * Add a matching lang entry:
     * "key.categories.g1axclientsidemod.main": "G1ax Client"
     */
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category
            .create(Identifier.of("g1axclientsidemod", "main"));

    /** Registered in Controls → Key Binds under the "G1ax Client" category. */
    private static final KeyBinding MENU_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                    "key.g1axclientsidemod.menu",
                    InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_DELETE,
                    CATEGORY));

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
        catalog = registry.find(ModrinthCatalog.class).orElse(null);
        config = registry.find(ConfigManager.class).orElse(null);
        registry.get(EventBus.class).subscribe(this);

        // Swap vanilla's TitleScreen for the G1ax home screen.
        dev.akatriggered.g1ax.hook.GameHooks.setScreenReplacer(screen -> {
            if (screen instanceof net.minecraft.client.gui.screen.TitleScreen) {
                return new MainMenu(renderer, themes, animations, catalog);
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
        client.setScreen(new ClickGui(renderer, themes, animations, modules, hud, this, tab));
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

    /**
     * Poll the Fabric keybinding each client tick. This is how Fabric
     * keybindings are supposed to be consumed — wasPressed() returns true
     * once per press, and the actual key is whatever the user bound.
     */
    @Listen
    public void onTick(TickEvent event) {
        if (!MENU_KEY.wasPressed()) {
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