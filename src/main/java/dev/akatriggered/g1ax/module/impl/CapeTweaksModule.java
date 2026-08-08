package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.EnumSetting;
import dev.akatriggered.g1ax.module.setting.FloatSetting;

/**
 * Cape Tweaks: visual customizations for your Minecraft cape —
 * tilt amount, physics speed, and whether to show it in first person
 * (shadow). Purely cosmetic, client-side only.
 */
public final class CapeTweaksModule extends Module {

    public enum PhysicsPreset { STIFF, NATURAL, FLOWING, WAVEY }

    private final EnumSetting<PhysicsPreset> physics =
            add(new EnumSetting<>("Physics", "Cape swing behavior", PhysicsPreset.NATURAL));
    private final FloatSetting tilt =
            add(new FloatSetting("Tilt angle", "Extra tilt while sprinting (deg)", 15f, 0f, 45f, 1f));
    private final BoolSetting hideStill =
            add(new BoolSetting("Hide when still", "Hide cape while not moving", false));

    public static volatile float capeTilt = 15f;
    public static volatile int physicsMode = 1; // 0=stiff .. 3=wavey

    public CapeTweaksModule() {
        super("Cape Tweaks", "Customize cape physics and tilt", Category.RENDER);
        tilt.onChange(v -> { if (isEnabled()) capeTilt = v; });
        physics.onChange(p -> { if (isEnabled()) physicsMode = p.ordinal(); });
    }

    @Override
    protected void onEnable() {
        capeTilt    = tilt.get();
        physicsMode = physics.get().ordinal();
    }

    @Override
    protected void onDisable() {
        capeTilt    = 0f;
        physicsMode = 1;
    }
}
