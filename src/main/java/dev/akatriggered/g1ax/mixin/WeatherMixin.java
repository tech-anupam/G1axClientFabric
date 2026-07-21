package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.PerfHooks;
import net.minecraft.client.render.WeatherRendering;
import net.minecraft.client.render.state.WeatherRenderState;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Weather optimization: skips building rain/snow geometry entirely when
 * disabled — precipitation is one of the worst per-frame allocators during
 * storms. Splash particles/sounds are left alone (cheap, and useful cues).
 */
@Mixin(WeatherRendering.class)
abstract class WeatherMixin {

    @Inject(method = "buildPrecipitationPieces", at = @At("HEAD"), cancellable = true)
    private void g1ax$skipPrecipitation(World world, int ticks, float tickProgress,
                                        Vec3d cameraPos, WeatherRenderState state, CallbackInfo ci) {
        if (PerfHooks.disableWeatherRender) {
            ci.cancel();
        }
    }
}
