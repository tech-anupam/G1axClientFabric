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
 *
 * <ul>
 *   <li>Mode 0 — off (passthrough).</li>
 *   <li>Mode 1 — range-based: hide nametags whose entity is beyond the
 *       configured distance from the camera. Distance is computed using the
 *       camera world position stored by {@link CameraPositionMixin} and the
 *       entity render position exposed by {@link EntityRenderState} in the
 *       Yarn-mapped fields {@code x}, {@code y}, {@code z}.</li>
 *   <li>Mode 2 — permanent: hide all nametags.</li>
 * </ul>
 *
 * NOTE (1.21.11): {@code renderLabelIfPresent} dropped its {@code Text} and
 * {@code VertexConsumerProvider}/{@code int light} parameters in favor of
 * {@code OrderedRenderCommandQueue} + {@code CameraRenderState}.
 */
@Mixin(EntityRenderer.class)
abstract class NametagMixin {

    @Inject(method = "renderLabelIfPresent", at = @At("HEAD"), cancellable = true)
    private void g1ax$hideNametag(EntityRenderState state, MatrixStack matrices,
            OrderedRenderCommandQueue queue, CameraRenderState cameraRenderState,
            CallbackInfo ci) {
        int mode = VisualHooks.hideNametagMode;
        if (mode == 0) {
            return; // Module off — never touch vanilla rendering.
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }

        if (mode == 2) {
            // Permanent mode: suppress every nametag.
            ci.cancel();
            return;
        }

        // Range mode (mode == 1): hide nametags beyond the configured distance.
        if (mode == 1) {
            float maxDist = VisualHooks.hideNametagDistance;
            if (maxDist <= 0f) {
                // Distance 0 effectively means "hide all".
                ci.cancel();
                return;
            }

            // EntityRenderState carries the entity's world-space render position.
            // We compare squared distances to avoid the sqrt when possible.
            double dx = state.x - VisualHooks.cameraX;
            double dy = state.y - VisualHooks.cameraY;
            double dz = state.z - VisualHooks.cameraZ;
            double distSq = dx * dx + dy * dy + dz * dz;
            double maxDistSq = (double) maxDist * maxDist;

            if (distSq > maxDistSq) {
                ci.cancel();
            }
        }
    }
}