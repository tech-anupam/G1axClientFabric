package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Low Fire Mixin: lowers or suppresses the first-person screen fire overlay
 * during combat using the exact 1.21.11 Yarn InGameOverlayRenderer descriptor.
 */
@Mixin(targets = "net.minecraft.client.gui.hud.InGameOverlayRenderer")
abstract class LowFireMixin {

    @Inject(
            method = "renderFireOverlay(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/texture/Sprite;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void g1ax$onRenderFireOverlay(MatrixStack matrices,
                                                 VertexConsumerProvider vertexConsumers,
                                                 Sprite sprite,
                                                 CallbackInfo ci) {
        if (!VisualHooks.lowFire) return;

        if (VisualHooks.hideFire) {
            ci.cancel(); // Completely hide fire overlay
            return;
        }

        // Shift fire overlay matrix downward so FOV remains clear
        matrices.push();
        float offset = VisualHooks.lowFireOffset; // e.g. 0.45f
        matrices.translate(0.0, -offset, 0.0);
    }

    @Inject(
            method = "renderFireOverlay(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/texture/Sprite;)V",
            at = @At("TAIL")
    )
    private static void g1ax$popFireOverlay(MatrixStack matrices,
                                            VertexConsumerProvider vertexConsumers,
                                            Sprite sprite,
                                            CallbackInfo ci) {
        if (VisualHooks.lowFire && !VisualHooks.hideFire) {
            matrices.pop();
        }
    }
}
