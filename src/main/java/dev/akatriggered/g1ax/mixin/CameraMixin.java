package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.spongepowered.asm.mixin.Shadow;

/**
 * Injects at the tail of {@link Camera#update} so freelook's yaw/pitch are
 * applied AFTER vanilla has already derived them from the focused entity.
 *
 * 1.21.11 signature: update(World, Entity, boolean, boolean, float) — note
 * the first param is World, not BlockView as in older versions. Mixin
 * injection matches by descriptor, so this must be exact or the mixin
 * silently fails to apply (Fabric will log an "unable to locate target" —
 * check your log for that if freelook still doesn't rotate the view).
 */
@Mixin(Camera.class)
public abstract class CameraMixin {

    /**
     * Vanilla's setRotation(yaw, pitch) rebuilds the internal rotation
     * Quaternion from the yaw/pitch fields.
     */
    @Shadow
    public abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;ZZF)V", at = @At("TAIL"))
    private void g1ax$applyFreelook(World area, Entity focusedEntity, boolean thirdPerson,
            boolean inverseView, float tickProgress, CallbackInfo ci) {
        if (!VisualHooks.freelookActive)
            return;
        this.setRotation(VisualHooks.freelookYaw, VisualHooks.freelookPitch);
    }
}