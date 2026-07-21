package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.ColorSetting;
import dev.akatriggered.g1ax.module.setting.FloatSetting;
import dev.akatriggered.g1ax.theme.Color;

/**
 * Block Outline module: custom color and line thickness for the block
 * highlight box when pointing at blocks in the world.
 */
public final class BlockOutlineModule extends Module {

    private final ColorSetting color =
            add(new ColorSetting("Outline color", "Custom color for block target outline", Color.hex("#F59E42")));
    private final FloatSetting thickness =
            add(new FloatSetting("Thickness", "Line width of the outline box", 2.5f, 1f, 8f, 0.5f));

    public BlockOutlineModule() {
        super("Block Outline", "Custom color for block selection outline", Category.RENDER);
        color.onChange(c -> apply());
        thickness.onChange(v -> apply());
    }

    private void apply() {
        VisualHooks.customBlockOutline = isEnabled();
        VisualHooks.blockOutlineColor = color.get().argb();
        VisualHooks.blockOutlineThickness = thickness.get();
    }

    @Override
    protected void onEnable() {
        apply();
    }

    @Override
    protected void onDisable() {
        VisualHooks.customBlockOutline = false;
    }
}
