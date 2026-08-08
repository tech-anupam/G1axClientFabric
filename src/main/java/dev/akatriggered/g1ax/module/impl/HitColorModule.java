package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.ColorSetting;
import dev.akatriggered.g1ax.theme.Color;

/**
 * Hit Color module: customizes entity damage tint color when mobs or players take hit damage.
 */
public final class HitColorModule extends Module {

    private final ColorSetting hitColor =
            add(new ColorSetting("Hit Color", "Damage tint overlay color", Color.hex("#8B5CF6")));

    public HitColorModule() {
        super("Hit Color", "Customize damage tint color on hit", Category.RENDER);
    }

    private void apply() {
        VisualHooks.customHitColor = isEnabled();
        VisualHooks.hitColorOverride = hitColor.get().argb();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        apply();
    }

    @Override
    protected void onEnable() {
        apply();
    }

    @Override
    protected void onDisable() {
        apply();
    }
}
