package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.shape.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Applies the BlockOutline module's custom color to the block selection
 * highlight drawn by {@link WorldRenderer}.
 *
 * <p>The @ModifyArg targets are set to require=0 (non-fatal) while the
 * correct Yarn-mapped method name is being confirmed via the diagnostic
 * reflector in G1axClient. Once confirmed, remove require=0 and update
 * the target string to the verified method name.</p>
 */
@Mixin(WorldRenderer.class)
abstract class BlockOutlineMixin {

    /** Override red channel of the block outline color. */
    @ModifyArg(
            method = "drawBlockOutline",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/render/WorldRenderer;drawCuboidShapeOutline(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/util/shape/VoxelShape;DDDFFFF)V"),
            index = 7,
            require = 0   // non-fatal: game boots even if target not found
    )
    private float g1ax$outlineRed(float r) {
        if (!VisualHooks.customBlockOutline) return r;
        return ((VisualHooks.blockOutlineColor >> 16) & 0xFF) / 255f;
    }

    /** Override green channel of the block outline color. */
    @ModifyArg(
            method = "drawBlockOutline",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/render/WorldRenderer;drawCuboidShapeOutline(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/util/shape/VoxelShape;DDDFFFF)V"),
            index = 8,
            require = 0
    )
    private float g1ax$outlineGreen(float g) {
        if (!VisualHooks.customBlockOutline) return g;
        return ((VisualHooks.blockOutlineColor >> 8) & 0xFF) / 255f;
    }

    /** Override blue channel of the block outline color. */
    @ModifyArg(
            method = "drawBlockOutline",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/render/WorldRenderer;drawCuboidShapeOutline(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/util/shape/VoxelShape;DDDFFFF)V"),
            index = 9,
            require = 0
    )
    private float g1ax$outlineBlue(float b) {
        if (!VisualHooks.customBlockOutline) return b;
        return (VisualHooks.blockOutlineColor & 0xFF) / 255f;
    }

    /** Override alpha channel of the block outline color. */
    @ModifyArg(
            method = "drawBlockOutline",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/render/WorldRenderer;drawCuboidShapeOutline(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/util/shape/VoxelShape;DDDFFFF)V"),
            index = 10,
            require = 0
    )
    private float g1ax$outlineAlpha(float a) {
        if (!VisualHooks.customBlockOutline) return a;
        return ((VisualHooks.blockOutlineColor >> 24) & 0xFF) / 255f;
    }
}
