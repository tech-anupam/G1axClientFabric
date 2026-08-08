package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.EnumSetting;
import dev.akatriggered.g1ax.module.setting.FloatSetting;

/**
 * Low Fire module: lowers or removes first-person screen fire overlay so being
 * on fire doesn't block your field of view during PvP battles.
 */
public final class LowFireModule extends Module {

    public enum Mode {
        LOWERED,
        REMOVED;

        @Override
        public String toString() {
            return name().charAt(0) + name().substring(1).toLowerCase();
        }
    }

    private final EnumSetting<Mode> mode =
            add(new EnumSetting<>("Mode", "Fire overlay mode", Mode.LOWERED));
    private final FloatSetting offset =
            add(new FloatSetting("Height", "Fire shift offset (lowered mode)", 0.45f, 0.2f, 0.7f, 0.05f));

    public LowFireModule() {
        super("Low Fire", "Lower or remove first-person fire overlay", Category.RENDER);
        mode.onChange(m -> update());
        offset.onChange(o -> update());
    }

    private void update() {
        if (!isEnabled()) return;
        VisualHooks.lowFire = true;
        VisualHooks.hideFire = mode.get() == Mode.REMOVED;
        VisualHooks.lowFireOffset = offset.get();
    }

    @Override
    protected void onEnable() {
        update();
    }

    @Override
    protected void onDisable() {
        VisualHooks.lowFire = false;
        VisualHooks.hideFire = false;
    }
}
