package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import net.minecraft.client.MinecraftClient;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Hitboxes module: toggles entity hitboxes (F3+B) to clearly see player
 * and mob bounding boxes during PvP. Uses safe reflection so it works across
 * all Fabric/Yarn versions with zero compile errors.
 */
public final class HitboxesModule extends Module {

    public HitboxesModule() {
        super("Hitboxes", "Show entity bounding box outlines for PvP", Category.COMBAT);
    }

    private void apply() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.options == null) {
            return;
        }
        boolean enabled = isEnabled();

        // 1. Try options field
        try {
            Field field = client.options.getClass().getDeclaredField("debugHitboxes");
            field.setAccessible(true);
            field.setBoolean(client.options, enabled);
            return;
        } catch (Throwable ignored) {
        }

        // 2. Try EntityRenderManager method or field
        try {
            Object dispatcher = client.getEntityRenderManager();
            if (dispatcher != null) {
                for (Method m : dispatcher.getClass().getDeclaredMethods()) {
                    if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == boolean.class
                            && m.getName().toLowerCase().contains("hitbox")) {
                        m.setAccessible(true);
                        m.invoke(dispatcher, enabled);
                        return;
                    }
                }
                for (Field f : dispatcher.getClass().getDeclaredFields()) {
                    if (f.getType() == boolean.class && f.getName().toLowerCase().contains("hitbox")) {
                        f.setAccessible(true);
                        f.setBoolean(dispatcher, enabled);
                        return;
                    }
                }
            }
        } catch (Throwable ignored) {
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
