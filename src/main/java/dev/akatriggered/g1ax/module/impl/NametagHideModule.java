package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.EnumSetting;
import dev.akatriggered.g1ax.module.setting.FloatSetting;

/**
 * Hides player nametags either permanently or beyond a configurable
 * distance. Uses a mixin on the entity renderer label method.
 */
public final class NametagHideModule extends Module {

    public enum Mode { RANGE, PERMANENT }

    private final EnumSetting<Mode> mode =
            add(new EnumSetting<>("Mode", "How nametags are hidden", Mode.RANGE));
    private final FloatSetting distance =
            add(new FloatSetting("Hide distance", "Nametags beyond this distance are hidden (blocks)",
                    64f, 0f, 128f, 1f));
    private final BoolSetting hideSelf =
            add(new BoolSetting("Hide own nametag", "Also hide your own nametag", false));

    public NametagHideModule() {
        super("Nametag Hide", "Hide player nametags by distance or permanently", Category.RENDER);
        distance.visibleWhen(() -> mode.get() == Mode.RANGE);
        mode.onChange(v -> apply());
        distance.onChange(v -> apply());
        hideSelf.onChange(v -> apply());
    }

    private void apply() {
        if (!isEnabled()) {
            VisualHooks.hideNametagMode = 0;
            return;
        }
        VisualHooks.hideNametagMode = mode.get() == Mode.PERMANENT ? 2 : 1;
        VisualHooks.hideNametagDistance = distance.get();
        VisualHooks.hideNametagSelf = hideSelf.get();
    }

    @Override
    protected void onEnable() {
        apply();
    }

    @Override
    protected void onDisable() {
        VisualHooks.hideNametagMode = 0;
        VisualHooks.hideNametagSelf = false;
    }
}
