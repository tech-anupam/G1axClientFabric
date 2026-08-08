package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Captures the active camera / player position into {@link VisualHooks} at
 * the start of each render frame so that other mixins (e.g. NametagMixin)
 * can compute per-entity distances without needing a reference to Camera.
 *
 * <p>We use the player's entity position as a proxy for the camera position —
 * the difference is sub-block in first-person and irrelevant for nametag
 * range checks.</p>
 */
@Mixin(GameRenderer.class)
abstract class CameraPositionMixin {

    @Inject(
            method = "renderWorld",
            at = @At("HEAD")
    )
    private void g1ax$captureCameraPos(RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            VisualHooks.cameraX = client.player.getX();
            VisualHooks.cameraY = client.player.getY() + client.player.getEyeHeight(client.player.getPose());
            VisualHooks.cameraZ = client.player.getZ();
        }
    }
}
