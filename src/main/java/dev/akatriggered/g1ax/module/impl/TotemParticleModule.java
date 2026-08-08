package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.ColorSetting;
import dev.akatriggered.g1ax.module.setting.IntSetting;
import dev.akatriggered.g1ax.theme.Color;

/**
 * Totem Particle Customizer module: custom colors, density multipliers,
 * and rainbow effects for Totem of Undying activation particle bursts.
 */
public final class TotemParticleModule extends Module {

    private final ColorSetting color =
            add(new ColorSetting("Totem Color", "Custom particle burst color", Color.hex("#F59E0B")));
    private final IntSetting density =
            add(new IntSetting("Density", "Particle burst density multiplier", 2, 1, 5));
    private final BoolSetting rainbow =
            add(new BoolSetting("Rainbow Mode", "Cycle rainbow particle colors", false));

    public TotemParticleModule() {
        super("Totem Particles", "Custom Totem of Undying pop particle effects", Category.RENDER);
    }

    public Color getColor() {
        return color.get();
    }

    public int getDensity() {
        return density.get();
    }

    public boolean isRainbow() {
        return rainbow.get();
    }
}
