package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.Priority;
import dev.akatriggered.g1ax.event.events.KeyboardEvent;
import dev.akatriggered.g1ax.event.events.MouseEvent;
import dev.akatriggered.g1ax.event.events.TickEvent;
import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.FloatSetting;
import dev.akatriggered.g1ax.module.setting.KeybindSetting;
import org.lwjgl.glfw.GLFW;

/**
 * Zoom (OptiFine-style): hold the zoom key to magnify; scroll adjusts the
 * level while held. Smoothly interpolated so the FOV glides instead of
 * snapping. Optionally reduces mouse sensitivity for cinematic zoom.
 */
public final class ZoomModule extends Module {

    private final FloatSetting strength =
            add(new FloatSetting("Strength", "Zoom magnification", 4f, 2f, 10f, 0.5f));
    private final BoolSetting scrollAdjust =
            add(new BoolSetting("Scroll to adjust", "Mouse wheel changes zoom while held", true));
    private final BoolSetting smoothZoom =
            add(new BoolSetting("Smooth zoom", "Smoothly interpolate FOV changes", true));
    private final BoolSetting cinematicCamera =
            add(new BoolSetting("Cinematic camera", "Reduce mouse sensitivity while zooming", true));
    private final FloatSetting smoothSpeed =
            add(new FloatSetting("Smooth speed", "How fast the zoom interpolates", 0.15f, 0.05f, 0.5f, 0.01f));
    private final KeybindSetting zoomKey =
            add(new KeybindSetting("Zoom key", "Hold to zoom", GLFW.GLFW_KEY_C));

    private boolean holding;
    private float targetLevel;
    private float currentLevel = 1f;

    public ZoomModule() {
        super("Zoom", "Hold a key to zoom your view", Category.RENDER);
        setEnabled(true);
        activation().snapTo(1f);
    }

    @Listen(priority = Priority.HIGH)
    public void onKey(KeyboardEvent event) {
        if (!zoomKey.isBound() || event.key() != zoomKey.get()) {
            return;
        }
        if (event.action() == KeyboardEvent.Action.PRESS) {
            holding = true;
            targetLevel = strength.get();
            if (!smoothZoom.get()) {
                currentLevel = targetLevel;
            }
        } else if (event.action() == KeyboardEvent.Action.RELEASE) {
            holding = false;
            targetLevel = 1f;
            if (!smoothZoom.get()) {
                currentLevel = 1f;
            }
        }
        apply();
    }

    @Listen(priority = Priority.HIGH)
    public void onScroll(MouseEvent event) {
        if (holding && scrollAdjust.get() && event.action() == MouseEvent.Action.SCROLL) {
            targetLevel = Math.max(1.5f, Math.min(20f, targetLevel + (float) event.scrollDelta()));
            if (!smoothZoom.get()) {
                currentLevel = targetLevel;
            }
            apply();
            event.cancel(); // don't switch hotbar slot while zooming
        }
    }

    @Listen
    public void onTick(TickEvent event) {
        if (smoothZoom.get()) {
            float target = holding ? targetLevel : 1f;
            float speed = smoothSpeed.get();
            currentLevel += (target - currentLevel) * speed;
            // Snap when close enough to prevent perpetual drift.
            if (Math.abs(currentLevel - target) < 0.01f) {
                currentLevel = target;
            }
            apply();
        }
    }

    private void apply() {
        float level = currentLevel;
        VisualHooks.zoomFactor = level > 1f ? 1f / level : 1f;
        // Reduce sensitivity proportionally to zoom level for cinematic feel.
        if (cinematicCamera.get() && level > 1f) {
            VisualHooks.zoomSensitivity = 1f / level;
        } else {
            VisualHooks.zoomSensitivity = 1f;
        }
    }

    @Override
    protected void onDisable() {
        holding = false;
        currentLevel = 1f;
        targetLevel = 1f;
        VisualHooks.zoomFactor = 1f;
        VisualHooks.zoomSensitivity = 1f;
    }
}
