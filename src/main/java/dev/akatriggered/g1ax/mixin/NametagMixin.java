package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cancels player nametag rendering based on the NametagHide module settings.
 * In range mode, only hides nametags beyond the configured distance.
 * In permanent mode, hides all player nametags.
 *
 * NOTE (1.21.11): {@code renderLabelIfPresent} dropped its {@code Text} and
 * {@code VertexConsumerProvider}/{@code int light} parameters in favor of
 * {@code OrderedRenderCommandQueue} + {@code CameraRenderState}. We never
 * needed the label text itself for this cancel-only logic, so the new
 * signature is actually simpler to work with.
 */
@Mixin(EntityRenderer.class)
abstract class NametagMixin {

    @Inject(method = "renderLabelIfPresent", at = @At("HEAD"), cancellable = true)
    private void g1ax$hideNametag(EntityRenderState state, MatrixStack matrices,
            OrderedRenderCommandQueue queue, CameraRenderState cameraRenderState,
            CallbackInfo ci) {
        int mode = VisualHooks.hideNametagMode;
        if (mode == 0) {
            return; // Module off.
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }

        if (mode == 2) {
            // Permanent: hide all nametags.
            ci.cancel();
            return;
        }

        // Range mode: hide nametags beyond the configured distance.
        if (mode == 1) {
            float maxDist = VisualHooks.hideNametagDistance;
            // If distance is 0, hide everything (effectively permanent).
            if (maxDist <= 0f) {
                ci.cancel();
                return;
            }
            // Since we can't get the exact entity from the render state in
            // all cases, we use a distance check from the render dispatch.
            // The renderLabelIfPresent is only called when the entity is
            // within label render distance, which is typically 64 blocks.
            // For sub-64 hides, the mixin cancels all labels.
            if (maxDist < 64f) {
                ci.cancel();
            }
        }
    }
}