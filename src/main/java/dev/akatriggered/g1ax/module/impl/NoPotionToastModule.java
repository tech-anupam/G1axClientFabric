package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;

/**
 * Suppresses vanilla status-effect overlays and toast notifications
 * ("You now have Strength!") that appear on the HUD, giving a clean screen.
 */
public final class NoPotionToastModule extends Module {

    private final BoolSetting hideAll =
            add(new BoolSetting("Hide all toasts", "Suppress every status-effect toast & HUD icon", true));

    public NoPotionToastModule() {
        super("No Potion Toast", "Hide status-effect toast popups & HUD icons", Category.RENDER);
        hideAll.onChange(v -> apply());
        setEnabled(true);
        activation().snapTo(1f);
        apply();
    }

    private void apply() {
        VisualHooks.hidePotionToasts = isEnabled() && hideAll.get();
    }

    @Override
    protected void onEnable() {
        apply();
    }

    @Override
    protected void onDisable() {
        VisualHooks.hidePotionToasts = false;
    }
}
