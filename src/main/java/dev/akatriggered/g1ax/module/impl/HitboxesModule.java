package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderManager;

import java.lang.reflect.Field;

/**
 * Hitboxes module: toggles entity hitboxes (F3+B equivalent) to clearly see
 * player and mob bounding boxes during PvP.
 */
public final class HitboxesModule extends Module {

    private static Field hitboxField = null;
    private static boolean fieldSearched = false;

    public HitboxesModule() {
        super("Hitboxes", "Show entity bounding box outlines for PvP", Category.COMBAT);
    }

    private void apply() {
        VisualHooks.showHitboxes = isEnabled();

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getEntityRenderDispatcher() == null)
            return;

        EntityRenderManager manager = client.getEntityRenderDispatcher();
        setHitboxField(manager, isEnabled());
    }

    private static void setHitboxField(EntityRenderManager manager, boolean enabled) {
        if (!fieldSearched) {
            fieldSearched = true;
            for (Field f : EntityRenderManager.class.getDeclaredFields()) {
                if (f.getType() == boolean.class) {
                    f.setAccessible(true);
                    hitboxField = f;
                    break;
                }
            }
        }

        if (hitboxField != null) {
            try {
                hitboxField.setBoolean(manager, enabled);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        apply();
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