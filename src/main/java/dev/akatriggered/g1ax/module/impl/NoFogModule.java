package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;

/**
 * Removes render distance fog, void fog, water fog, lava fog, and
 * powder-snow fog via a mixin that pushes fog boundaries to extremes.
 */
public final class NoFogModule extends Module {

    private final BoolSetting allFog =
            add(new BoolSetting("Remove all fog", "Disable every fog type", true));

    public NoFogModule() {
        super("No Fog", "Remove render fog for clearer vision", Category.RENDER);
        allFog.onChange(v -> apply());
    }

    private void apply() {
        VisualHooks.noFog = isEnabled() && allFog.get();
    }

    @Override
    protected void onEnable() {
        apply();
    }

    @Override
    protected void onDisable() {
        VisualHooks.noFog = false;
    }
}
