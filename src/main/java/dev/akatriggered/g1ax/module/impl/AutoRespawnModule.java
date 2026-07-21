package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.events.TickEvent;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import net.minecraft.client.MinecraftClient;

/**
 * Auto Respawn: automatically respawns your player immediately upon dying
 * in PvP / Survival without having to manually click "Respawn" on the death screen.
 */
public final class AutoRespawnModule extends Module {

    public AutoRespawnModule() {
        super("Auto Respawn", "Automatically respawn instantly when killed", Category.COMBAT);
    }

    @Listen
    public void onTick(TickEvent event) {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.player.isDead()) {
            client.player.requestRespawn();
        }
    }
}
