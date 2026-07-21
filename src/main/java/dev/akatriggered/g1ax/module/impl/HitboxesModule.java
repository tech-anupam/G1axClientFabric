package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import net.minecraft.client.MinecraftClient;

/**
 * Hitboxes module: toggles entity hitboxes (F3+B) to clearly see player
 * and mob bounding boxes during PvP.
 */
public final class HitboxesModule extends Module {

    public HitboxesModule() {
        super("Hitboxes", "Show entity bounding box outlines for PvP", Category.COMBAT);
    }

    private void apply() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.options != null) {
            client.options.debugHitboxes = isEnabled();
        }
    }

    @Override
    protected void onEnable() {
        apply();
    }

    @Override
    protected void onDisable() {
        apply();
    }
}
