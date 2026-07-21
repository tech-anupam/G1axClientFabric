package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fullbright gamma override. Intercepts {@link SimpleOption#getValue} ONLY
 * when called by LightmapTextureManager during rendering to calculate world
 * lighting.
 *
 * <p>By targeting LightmapTextureManager specifically, the option's value
 * remains normal (e.g. 1.0) when Minecraft saves options to {@code options.txt},
 * permanently resolving the "Value 8.0 outside of range [0.0:1.0]" error.</p>
 */
@Mixin(SimpleOption.class)
abstract class GammaMixin {

    @SuppressWarnings("unchecked")
    @Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
    private <T> void g1ax$fullbrightGamma(CallbackInfoReturnable<T> cir) {
        double override = VisualHooks.gammaOverride;
        if (override < 0) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.options != null && (Object) this == client.options.getGamma()) {
            // ONLY override when LightmapTextureManager is updating the lighting texture!
            // Any other caller (options screen, options serializer/saver) gets the vanilla bounded value.
            for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
                if (element.getClassName().contains("LightmapTextureManager")) {
                    cir.setReturnValue((T) Double.valueOf(override));
                    return;
                }
            }
        }
    }
}
