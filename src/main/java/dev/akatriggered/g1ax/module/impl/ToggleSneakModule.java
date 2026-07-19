package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.events.KeyboardEvent;
import dev.akatriggered.g1ax.event.events.TickEvent;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Toggle Sneak: tap sneak once to hold it; tap again to release. Uses the
 * user's bound sneak key rather than hardcoding Shift.
 */
public final class ToggleSneakModule extends Module {

    private boolean latched;

    public ToggleSneakModule() {
        super("Toggle Sneak", "Sneak without holding the key", Category.MOVEMENT);
    }

    @Listen
    public void onKey(KeyboardEvent event) {
        if (event.action() != KeyboardEvent.Action.PRESS) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen != null) {
            return;
        }
        KeyBinding sneak = client.options.sneakKey;
        if (sneak.matchesKey(new KeyInput(event.key(), event.scancode(), event.modifiers()))) {
            latched = !latched;
        }
    }

    @Listen
    public void onTick(TickEvent event) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (latched && client.player != null && client.currentScreen == null) {
            client.options.sneakKey.setPressed(true);
        }
    }

    @Override
    protected void onDisable() {
        latched = false;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) {
            client.options.sneakKey.setPressed(
                    InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT));
        }
    }
}
