package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.FloatSetting;

/**
 * Item Physics: renders dropped items flat on the ground with a slow tumble,
 * instead of the vanilla floating + spinning behaviour.
 *
 * <p>The actual rendering is handled by {@code ItemPhysicsMixin} which reads
 * the two static volatile fields below to stay allocation-free on the render
 * thread.</p>
 */
public final class ItemPhysicsModule extends Module {

    // ── Static state read by ItemPhysicsMixin ─────────────────────────────────
    private static volatile boolean active = false;
    private static volatile float   rotSpeed = 1.0f;

    /** Called by ItemPhysicsMixin; no heap allocation. */
    public static boolean isActive()         { return active; }
    public static float   getRotationSpeed() { return rotSpeed; }

    // ── Settings ──────────────────────────────────────────────────────────────
    private final BoolSetting rotate =
            add(new BoolSetting("Tumble", "Items slowly tumble while lying flat", true));
    private final FloatSetting speed =
            add(new FloatSetting("Speed", "Tumble rotation speed", 1.0f, 0.1f, 5.0f, 0.1f));

    public ItemPhysicsModule() {
        super("Item Physics", "Dropped items lie flat and tumble realistically", Category.RENDER);
        rotate.onChange(r -> rotSpeed = r ? speed.get() : 0f);
        speed.onChange(s  -> { if (isEnabled() && rotate.get()) rotSpeed = s; });
    }

    @Override
    protected void onEnable() {
        active   = true;
        rotSpeed = rotate.get() ? speed.get() : 0f;
    }

    @Override
    protected void onDisable() {
        active   = false;
        rotSpeed = 0f;
    }
}
