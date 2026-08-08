package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.FloatSetting;
import net.minecraft.client.MinecraftClient;

/**
 * FOV Changer: lets you set a custom FOV independent of the game option
 * slider — useful for content creators or users who want a specific feel
 * (e.g. 90° for PvP, 70° for building) without touching the options menu.
 *
 * Does NOT affect sprinting/speed FOV pulses — keeps those natural.
 */
public final class FovChangerModule extends Module {

    private final FloatSetting fov =
            add(new FloatSetting("FOV", "Field of view in degrees", 90f, 30f, 120f, 1f));
    private final BoolSetting keepSprintPulse =
            add(new BoolSetting("Sprint pulse", "Allow FOV to pulse on sprint/speed", true));

    /** Exposed to ZoomMixin or a new FOV mixin to override the base FOV. */
    public static volatile float overrideFov = -1f;
    public static volatile boolean keepPulse = true;

    public FovChangerModule() {
        super("FOV Changer", "Set a custom field of view", Category.RENDER);
        fov.onChange(v -> { if (isEnabled()) overrideFov = v; });
        keepSprintPulse.onChange(v -> keepPulse = v);
    }

    @Override
    protected void onEnable() {
        overrideFov = fov.get();
        keepPulse   = keepSprintPulse.get();
    }

    @Override
    protected void onDisable() {
        overrideFov = -1f;
    }
}
