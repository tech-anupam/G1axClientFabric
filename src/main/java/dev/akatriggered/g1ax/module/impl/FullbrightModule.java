package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.FloatSetting;

public final class FullbrightModule extends Module {

    private final FloatSetting intensity =
            add(new FloatSetting("Intensity", "Brightness multiplier", 8f, 1f, 16f, 0.5f));

    public FullbrightModule() {
        super("Fullbright", "See clearly in the dark", Category.RENDER);
        intensity.onChange(v -> {
            if (isEnabled()) {
                VisualHooks.gammaOverride = v;
            }
        });
    }

    @Override
    protected void onEnable() {
        VisualHooks.gammaOverride = intensity.get();
    }

    @Override
    protected void onDisable() {
        VisualHooks.gammaOverride = -1;
    }
}
