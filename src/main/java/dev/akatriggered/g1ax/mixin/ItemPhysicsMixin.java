package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.module.impl.ItemPhysicsModule;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Item Physics Mixin: intercepts the 1.21.11 item entity render call to apply
 * realistic flat-on-ground rotation.
 *
 * <p>In 1.21.11 the renderer API was refactored — the old
 * {@code (MatrixStack, VertexConsumerProvider, int)} render signature became
 * {@code (ItemEntityRenderState, MatrixStack, OrderedRenderCommandQueue,
 * CameraRenderState)}.</p>
 */
@Mixin(ItemEntityRenderer.class)
abstract class ItemPhysicsMixin {

    private static final String RENDER_DESC =
            "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;" +
            "Lnet/minecraft/client/util/math/MatrixStack;" +
            "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;" +
            "Lnet/minecraft/client/render/state/CameraRenderState;)V";

    @Inject(method = RENDER_DESC, at = @At("HEAD"))
    private void g1ax$applyPhysicsTransform(ItemEntityRenderState state,
                                             MatrixStack matrices,
                                             OrderedRenderCommandQueue queue,
                                             CameraRenderState cameraState,
                                             CallbackInfo ci) {
        if (!ItemPhysicsModule.isActive()) return;

        matrices.push();

        // ── 1. Drop to ground level (cancel vanilla hover) ────────────────────
        matrices.translate(0.0, -0.09, 0.0);

        // ── 2. Lay flat — tilt 90° around X ──────────────────────────────────
        org.joml.Quaternionf flatQ = new org.joml.Quaternionf()
                .rotationX((float) Math.toRadians(-90.0));
        matrices.multiply(flatQ);

        // ── 3. Slow tumble rotation around Z ─────────────────────────────────
        float rotSpeed = ItemPhysicsModule.getRotationSpeed();
        float seconds  = System.nanoTime() / 1_000_000_000f;
        float angle    = (seconds * rotSpeed * 90f) % 360f;
        org.joml.Quaternionf spinQ = new org.joml.Quaternionf()
                .rotationZ((float) Math.toRadians(angle));
        matrices.multiply(spinQ);
    }

    @Inject(method = RENDER_DESC, at = @At("TAIL"))
    private void g1ax$popPhysicsTransform(ItemEntityRenderState state,
                                           MatrixStack matrices,
                                           OrderedRenderCommandQueue queue,
                                           CameraRenderState cameraState,
                                           CallbackInfo ci) {
        if (!ItemPhysicsModule.isActive()) return;
        matrices.pop();
    }
}
