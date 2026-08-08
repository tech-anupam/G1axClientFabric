package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.core.G1ax;
import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.EnumSetting;
import dev.akatriggered.g1ax.render.AnimatedBackgroundManager;

/**
 * Client-category module exposing active theme, background presets, and font preferences.
 */
public final class AppearanceModule extends Module {

    public enum ThemeChoice { EMBER_DARK, EMBER_LIGHT }

    private final dev.akatriggered.g1ax.theme.ThemeManager themes;
    private final BoolSetting useResourcePackFont =
            add(new BoolSetting("Resource pack font", "Use active resource pack font instead of Inter TTF", false));
    private final EnumSetting<AnimatedBackgroundManager.Preset> bgPreset =
            add(new EnumSetting<>("Background Preset", "Main menu animated theme preset", AnimatedBackgroundManager.Preset.DEEP_SPACE));

    public AppearanceModule(dev.akatriggered.g1ax.theme.ThemeManager themes) {
        super("Appearance", "Theme and visual preferences", Category.CLIENT);
        this.themes = themes;
        EnumSetting<ThemeChoice> theme =
                add(new EnumSetting<>("Theme", "Active color theme", ThemeChoice.EMBER_DARK));
        theme.onChange(choice -> themes.setActive(
                choice == ThemeChoice.EMBER_DARK ? "ember-dark" : "ember-light"));
        useResourcePackFont.onChange(v -> VisualHooks.useResourcePackFont = v);

        bgPreset.onChange(choice -> {
            var manager = G1ax.get() != null
                    ? G1ax.get().services().get(AnimatedBackgroundManager.class)
                    : null;
            if (manager != null) {
                manager.setPreset(choice);
            }
        });
    }
}
