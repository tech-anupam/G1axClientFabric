package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.ColorSetting;
import dev.akatriggered.g1ax.theme.Color;

/**
 * Scoreboard: selectively hides or reskins the sidebar scoreboard,
 * below-name display, and tab header/footer. Custom colors let you
 * override vanilla's display without removing it entirely.
 */
public final class ScoreboardModule extends Module {

    private final BoolSetting hideSidebar =
            add(new BoolSetting("Hide sidebar", "Remove the sidebar scoreboard", false));
    private final BoolSetting hideBelowName =
            add(new BoolSetting("Hide below-name", "Remove the number below player names", false));
    private final BoolSetting customColors =
            add(new BoolSetting("Custom colors", "Override sidebar text and title colors", false));
    private final ColorSetting textColor =
            add(new ColorSetting("Text color", "Sidebar entry text color", Color.rgb(255, 255, 255)));
    private final ColorSetting titleColor =
            add(new ColorSetting("Title color", "Sidebar title color", Color.hex("#F59E42")));

    public ScoreboardModule() {
        super("Scoreboard", "Customize or hide scoreboard displays", Category.HUD);
        textColor.visibleWhen(customColors::get);
        titleColor.visibleWhen(customColors::get);

        hideSidebar.onChange(v -> apply());
        hideBelowName.onChange(v -> apply());
        customColors.onChange(v -> apply());
        textColor.onChange(v -> apply());
        titleColor.onChange(v -> apply());
    }

    private void apply() {
        boolean on = isEnabled();
        VisualHooks.hideScoreboardSidebar = on && hideSidebar.get();
        VisualHooks.hideScoreboardBelowName = on && hideBelowName.get();

        if (on && customColors.get()) {
            VisualHooks.scoreboardTextColor = textColor.get().argb();
            VisualHooks.scoreboardTitleColor = titleColor.get().argb();
        } else {
            VisualHooks.scoreboardTextColor = -1;
            VisualHooks.scoreboardTitleColor = -1;
        }
    }

    @Override
    protected void onEnable() {
        apply();
    }

    @Override
    protected void onDisable() {
        VisualHooks.hideScoreboardSidebar = false;
        VisualHooks.hideScoreboardBelowName = false;
        VisualHooks.scoreboardTextColor = -1;
        VisualHooks.scoreboardTitleColor = -1;
    }
}
