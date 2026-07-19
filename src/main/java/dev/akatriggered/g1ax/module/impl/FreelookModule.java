package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.events.KeyboardEvent;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.KeybindSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import org.lwjgl.glfw.GLFW;

/**
 * Freelook (lite): hold the key to swing to third-person front view;
 * release to snap back to your previous perspective. Client-side only —
 * your character's facing is unchanged.
 */
public final class FreelookModule extends Module {

    private final KeybindSetting key =
            add(new KeybindSetting("Freelook key", "Hold to look at yourself", GLFW.GLFW_KEY_LEFT_ALT));

    private Perspective saved;

    public FreelookModule() {
        super("Freelook", "Hold a key for third-person front view", Category.RENDER);
    }

    @Listen
    public void onKey(KeyboardEvent event) {
        if (!key.isBound() || event.key() != key.get()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.currentScreen != null) {
            return;
        }
        if (event.action() == KeyboardEvent.Action.PRESS && saved == null) {
            saved = client.options.getPerspective();
            client.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
        } else if (event.action() == KeyboardEvent.Action.RELEASE && saved != null) {
            client.options.setPerspective(saved);
            saved = null;
        }
    }

    @Override
    protected void onDisable() {
        if (saved != null) {
            MinecraftClient.getInstance().options.setPerspective(saved);
            saved = null;
        }
    }
}
