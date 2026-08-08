package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.Priority;
import dev.akatriggered.g1ax.event.events.KeyboardEvent;
import dev.akatriggered.g1ax.event.events.MouseEvent;
import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.FloatSetting;
import dev.akatriggered.g1ax.module.setting.KeybindSetting;
import org.lwjgl.glfw.GLFW;

/**
 * Zoom (OptiFine-style): hold the zoom key to magnify; scroll adjusts the
 * level while held.
 *
 * <p>The FOV interpolation is handled <em>per render frame</em> inside
 * {@link dev.akatriggered.g1ax.mixin.ZoomMixin} rather than in a TickEvent,
 * so the zoom glides at full frame rate instead of 20 Hz steps.</p>
 *
 * <p>This module only sets the target values in {@link VisualHooks}; the
 * ZoomMixin applies them smoothly each frame.</p>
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

    public ZoomModule() {
        super("Zoom", "Hold a key to zoom your view", Category.RENDER);
        // Keep VisualHooks in sync whenever settings change.
        smoothZoom.onChange(on -> VisualHooks.zoomSmooth = on);
        smoothSpeed.onChange(s -> VisualHooks.zoomSmoothSpeed = s);
    }

    @Listen(priority = Priority.HIGH)
    public void onKey(KeyboardEvent event) {
        if (!zoomKey.isBound() || event.key() != zoomKey.get()) {
            return;
        }
        if (event.action() == KeyboardEvent.Action.PRESS) {
            holding = true;
            targetLevel = strength.get();
        } else if (event.action() == KeyboardEvent.Action.RELEASE) {
            holding = false;
            targetLevel = 1f;
        }
        apply();
    }

    @Listen(priority = Priority.HIGH)
    public void onScroll(MouseEvent event) {
        if (holding && scrollAdjust.get() && event.action() == MouseEvent.Action.SCROLL) {
            targetLevel = Math.max(1.5f, Math.min(20f, targetLevel + (float) event.scrollDelta()));
            apply();
            event.cancel(); // don't switch hotbar slot while zooming
        }
    }

    private void apply() {
        float level = holding ? targetLevel : 1f;
        // ZoomMixin reads this as the *target* and lerps toward it per frame.
        VisualHooks.zoomFactor = level > 1f ? 1f / level : 1f;
        VisualHooks.zoomSmooth = smoothZoom.get();
        VisualHooks.zoomSmoothSpeed = smoothSpeed.get();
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
        targetLevel = 1f;
        VisualHooks.zoomFactor = 1f;
        VisualHooks.zoomSensitivity = 1f;
        VisualHooks.zoomSmooth = true;
    }
}
