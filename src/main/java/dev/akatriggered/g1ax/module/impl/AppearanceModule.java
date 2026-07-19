package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.EnumSetting;

/**
 * Client-category module exposing the active theme as a setting — proves
 * EnumSetting round-tripping and live theme switching from the GUI.
 */
public final class AppearanceModule extends Module {

    public enum ThemeChoice { EMBER_DARK, EMBER_LIGHT }

    private final dev.akatriggered.g1ax.theme.ThemeManager themes;

    public AppearanceModule(dev.akatriggered.g1ax.theme.ThemeManager themes) {
        super("Appearance", "Theme and visual preferences", Category.CLIENT);
        this.themes = themes;
        EnumSetting<ThemeChoice> theme =
                add(new EnumSetting<>("Theme", "Active color theme", ThemeChoice.EMBER_DARK));
        theme.onChange(choice -> themes.setActive(
                choice == ThemeChoice.EMBER_DARK ? "ember-dark" : "ember-light"));
        setEnabled(true);
        activation().snapTo(1f);
    }
}
