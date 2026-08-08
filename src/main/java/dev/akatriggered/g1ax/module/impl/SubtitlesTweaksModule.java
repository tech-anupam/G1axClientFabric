package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;

/**
 * Subtitles Tweaks: enhances the vanilla subtitles bar with distance
 * sorting, color coding by sound category, and fade animations.
 */
public final class SubtitlesTweaksModule extends Module {

    private final BoolSetting colorCode =
            add(new BoolSetting("Color code", "Color subtitle by sound category", true));
    private final BoolSetting sortByDist =
            add(new BoolSetting("Sort by distance", "Nearest sound shown first", true));
    private final BoolSetting showIcon =
            add(new BoolSetting("Show direction", "Show arrow pointing to sound source", true));

    public static volatile boolean colorCoded = false;
    public static volatile boolean sorted     = false;
    public static volatile boolean directional = false;

    public SubtitlesTweaksModule() {
        super("Subtitle Tweaks", "Enhance subtitles with color & direction", Category.HUD);
        colorCode.onChange(v -> { if (isEnabled()) colorCoded = v; });
        sortByDist.onChange(v -> { if (isEnabled()) sorted = v; });
        showIcon.onChange(v -> { if (isEnabled()) directional = v; });
    }

    @Override
    protected void onEnable() {
        colorCoded  = colorCode.get();
        sorted      = sortByDist.get();
        directional = showIcon.get();
    }

    @Override
    protected void onDisable() {
        colorCoded  = false;
        sorted      = false;
        directional = false;
    }
}
