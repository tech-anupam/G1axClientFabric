package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.ColorSetting;
import dev.akatriggered.g1ax.module.setting.FloatSetting;
import dev.akatriggered.g1ax.theme.Color;

/**
 * Block Highlight module: custom animated RGB or styled block selection outline around targeted blocks.
 */
public final class BlockHighlightModule extends Module {

    private final ColorSetting outlineColor =
            add(new ColorSetting("Color", "Block highlight color", Color.hex("#6366F1")));
    private final FloatSetting thickness =
            add(new FloatSetting("Thickness", "Outline line width", 2.0f, 1.0f, 6.0f, 0.5f));
    private final BoolSetting fillBlock =
            add(new BoolSetting("Fill Block", "Translucent color fill inside block", false));

    public BlockHighlightModule() {
        super("Block Highlight", "Custom block selection highlight outline", Category.RENDER);
    }

    private void apply() {
        VisualHooks.customBlockOutline = isEnabled();
        VisualHooks.blockOutlineColor = outlineColor.get().argb();
        VisualHooks.blockOutlineThickness = thickness.get();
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
