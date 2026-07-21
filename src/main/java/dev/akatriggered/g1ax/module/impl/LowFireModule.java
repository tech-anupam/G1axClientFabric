package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;

/**
 * Low Fire module: lowers first-person screen fire overlay so being on fire
 * doesn't block your field of view during PvP battles.
 */
public final class LowFireModule extends Module {

    public LowFireModule() {
        super("Low Fire", "Lower first-person fire overlay during PvP", Category.COMBAT);
    }

    @Override
    protected void onEnable() {
        VisualHooks.lowFire = true;
    }

    @Override
    protected void onDisable() {
        VisualHooks.lowFire = false;
    }
}
