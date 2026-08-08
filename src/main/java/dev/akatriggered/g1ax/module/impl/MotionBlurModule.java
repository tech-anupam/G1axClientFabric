package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.EnumSetting;
import net.minecraft.client.MinecraftClient;

/**
 * MotionBlur: applies a client-side screen blending factor to simulate
 * smooth camera motion. Does NOT affect server movement — purely visual.
 */
public final class MotionBlurModule extends Module {

    public enum Intensity { LIGHT, MEDIUM, STRONG, ULTRA }

    private final EnumSetting<Intensity> intensity =
            add(new EnumSetting<>("Intensity", "Blur strength", Intensity.MEDIUM));
    private final BoolSetting onlyLooking =
            add(new BoolSetting("Only when turning", "Apply blur only on mouse movement", true));

    public static volatile float blurFactor = 0f;
    public static volatile boolean active = false;

    public MotionBlurModule() {
        super("Motion Blur", "Smooth screen blur while moving", Category.RENDER);
        intensity.onChange(v -> update());
    }

    private void update() {
        blurFactor = switch (intensity.get()) {
            case LIGHT  -> 0.55f;
            case MEDIUM -> 0.70f;
            case STRONG -> 0.82f;
            case ULTRA  -> 0.91f;
        };
    }

    @Override
    protected void onEnable() {
        active = true;
        update();
    }

    @Override
    protected void onDisable() {
        active = false;
        blurFactor = 0f;
    }
}
