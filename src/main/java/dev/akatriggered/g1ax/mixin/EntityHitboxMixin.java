package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.render.entity.EntityRenderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Intercepts EntityRenderManager during entity rendering pass to set
 * renderHitboxes to true when the G1ax Hitboxes module is active.
 */
@Mixin(EntityRenderManager.class)
abstract class EntityHitboxMixin {

    @Shadow
    private boolean renderHitboxes;

    @Inject(method = "shouldRender", at = @At("HEAD"))
    private void g1ax$forceHitboxes(CallbackInfoReturnable<Boolean> cir) {
        if (VisualHooks.showHitboxes) {
            this.renderHitboxes = true;
        }
    }
}
