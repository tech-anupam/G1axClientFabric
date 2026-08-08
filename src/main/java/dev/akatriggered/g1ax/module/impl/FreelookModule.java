package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.events.KeyboardEvent;
import dev.akatriggered.g1ax.event.events.MouseEvent;
import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.KeybindSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import org.lwjgl.glfw.GLFW;

/**
 * True 360° Freelook: hold key to freely rotate 3D camera 360° around player
 * while your character's facing and movement direction stay locked.
 *
 * <p>
 * Actual camera rotation is applied by {@code CameraMixin}, which reads
 * {@link VisualHooks#freelookActive}/{@code freelookYaw}/{@code freelookPitch}
 * at the tail of {@code Camera#update} every frame. This module only tracks
 * key/mouse input and perspective switching.
 * </p>
 */
public final class FreelookModule extends Module {

    private final KeybindSetting key = add(
            new KeybindSetting("Freelook key", "Hold for 360° camera freelook", GLFW.GLFW_KEY_LEFT_ALT));

    private Perspective savedPerspective;

    public FreelookModule() {
        super("Freelook", "360° independent camera rotation", Category.RENDER);
    }

    @Listen
    public void onKey(KeyboardEvent event) {
        if (!key.isBound() || event.key() != key.get()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }

        if (event.action() == KeyboardEvent.Action.PRESS) {
            // Only refuse to START freelook while a screen is open — a menu
            // popping up mid-hold shouldn't block us from processing below.
            if (client.currentScreen != null || VisualHooks.freelookActive) {
                return;
            }
            savedPerspective = client.options.getPerspective();
            VisualHooks.freelookActive = true;
            VisualHooks.freelookYaw = client.player.getYaw();
            VisualHooks.freelookPitch = client.player.getPitch();
            client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        } else if (event.action() == KeyboardEvent.Action.RELEASE && VisualHooks.freelookActive) {
            // Deliberately NOT gated behind currentScreen != null — if a GUI
            // opens while the key is held (inventory, chat, pause menu) and
            // the key is released while that screen is open, this must still
            // fire or freelook gets stuck active with no way to turn it off.
            VisualHooks.freelookActive = false;
            if (savedPerspective != null) {
                client.options.setPerspective(savedPerspective);
                savedPerspective = null;
            }
        }
    }

    @Listen
    public void onMouse(MouseEvent event) {
        if (!VisualHooks.freelookActive || event.action() != MouseEvent.Action.MOVE)
            return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null)
            return;

        float sensitivity = (float) (client.options.getMouseSensitivity().getValue() * 0.6F + 0.2F);
        float multiplier = sensitivity * sensitivity * sensitivity * 8.0F;

        VisualHooks.freelookYaw += (float) (event.x() * multiplier * 0.15F);
        VisualHooks.freelookPitch = Math.max(-90F,
                Math.min(90F, VisualHooks.freelookPitch + (float) (event.y() * multiplier * 0.15F)));
    }

    @Override
    protected void onDisable() {
        // Module getting disabled entirely (e.g. user unbinds/toggles it off
        // from the UI) must also force-clear freelook state, same reasoning
        // as the release-gating fix above.
        VisualHooks.freelookActive = false;
        if (savedPerspective != null) {
            MinecraftClient.getInstance().options.setPerspective(savedPerspective);
            savedPerspective = null;
        }
    }
}