package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.ColorSetting;
import dev.akatriggered.g1ax.module.setting.FloatSetting;
import dev.akatriggered.g1ax.theme.Color;

/**
 * Block Outline module: custom animated RGB or styled block selection outline around targeted blocks.
 */
public final class BlockOutlineModule extends Module {

    private final ColorSetting outlineColor =
            add(new ColorSetting("Outline Color", "Block highlight color", Color.hex("#6366F1")));
    private final FloatSetting thickness =
            add(new FloatSetting("Thickness", "Outline line width", 2.0f, 1.0f, 6.0f, 0.5f));
    private final BoolSetting fillBlock =
            add(new BoolSetting("Fill Block", "Translucent color fill inside block", false));

    public BlockOutlineModule() {
        super("Block Outline", "Custom block selection highlight outline", Category.RENDER);
    }

    public Color getOutlineColor() {
        return outlineColor.get();
    }

    public float getThickness() {
        return thickness.get();
    }

    public boolean isFillEnabled() {
        return fillBlock.get();
    }
}
