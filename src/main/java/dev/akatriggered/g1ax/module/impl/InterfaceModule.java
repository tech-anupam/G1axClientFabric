package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;

/**
 * Interface: controls how far G1ax restyles vanilla UI — themed screen
 * backdrops everywhere and the terrain-loading preview. On by default;
 * each piece can be turned off individually.
 */
public final class InterfaceModule extends Module {

    private final BoolSetting backdrops =
            add(new BoolSetting("Themed screens", "G1ax backdrop on all vanilla menus", true));
    private final BoolSetting hideChunkMap =
            add(new BoolSetting("Hide chunk preview", "Skip the terrain-loading chunk map", true));

    public InterfaceModule() {
        super("Interface", "How much of the game UI G1ax restyles", Category.CLIENT);
        backdrops.onChange(v -> apply());
        hideChunkMap.onChange(v -> apply());
        setEnabled(true);
        activation().snapTo(1f);
        apply();
    }

    private void apply() {
        boolean on = isEnabled();
        VisualHooks.customScreenBackdrops = on && backdrops.get();
        VisualHooks.skipChunkMapPreview = on && hideChunkMap.get();
    }

    @Override
    protected void onEnable() {
        apply();
    }

    @Override
    protected void onDisable() {
        VisualHooks.customScreenBackdrops = false;
        VisualHooks.skipChunkMapPreview = false;
    }
}
