package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

/**
 * Overrides the hurt-flash tint color when the HitColor module is active.
 *
 * <p>In 1.21.11, entity rendering uses a "render state" pattern where
 * {@code LivingEntityRenderer.updateRenderState()} populates a
 * {@code LivingEntityRenderState} before the actual draw call.
 * The hurt overlay color lives in a field on that state (commonly
 * {@code overlayColor} in Yarn mappings). We inject at RETURN of
 * {@code updateRenderState} and, if the entity is hurt, replace
 * whatever overlay color was set with our custom value.</p>
 */
@Mixin(LivingEntityRenderer.class)
abstract class HitColorMixin<E extends LivingEntity, S extends LivingEntityRenderState> {

    /** Cache the overlay color field to avoid repeated reflection lookups. */
    private static volatile Field g1ax$overlayColorField = null;
    private static volatile boolean g1ax$fieldSearched = false;

    @Inject(
            method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V",
            at = @At("RETURN")
    )
    private void g1ax$customHitColor(E entity, S state, float tickDelta, CallbackInfo ci) {
        if (!VisualHooks.customHitColor) return;
        if (entity.hurtTime <= 0) return; // entity is not being hurt

        // Locate the int overlay-color field once, then cache it.
        if (!g1ax$fieldSearched) {
            g1ax$fieldSearched = true;
            g1ax$overlayColorField = findOverlayColorField(state.getClass());
        }

        Field f = g1ax$overlayColorField;
        if (f == null) return;

        try {
            int existing = f.getInt(state);
            // Only replace if vanilla already put a non-zero overlay (the hurt flash).
            if (existing != 0) {
                f.setInt(state, VisualHooks.hitColorOverride);
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Walk the class hierarchy of {@code stateClass} looking for an {@code int}
     * field whose name contains "overlay" or "color" (case-insensitive).
     * This is robust against future Yarn renames.
     */
    private static Field findOverlayColorField(Class<?> stateClass) {
        // Try known Yarn-mapped names first for speed
        for (String name : new String[]{"overlayColor", "flashColor", "hurtColor", "tintColor", "overlay"}) {
            Field f = tryGetField(stateClass, name);
            if (f != null && (f.getType() == int.class || f.getType() == Integer.class)) {
                return f;
            }
        }
        // Fallback: scan all int fields in the hierarchy
        for (Class<?> cls = stateClass; cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field f : cls.getDeclaredFields()) {
                if ((f.getType() == int.class || f.getType() == Integer.class)) {
                    String lower = f.getName().toLowerCase();
                    if (lower.contains("overlay") || lower.contains("flash") || lower.contains("tint")) {
                        try {
                            f.setAccessible(true);
                            return f;
                        } catch (Throwable ignored) {}
                    }
                }
            }
        }
        return null;
    }

    private static Field tryGetField(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {}
        }
        return null;
    }
}
