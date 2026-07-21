package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tracks the interval between server {@code WorldTimeUpdateS2CPacket}s
 * (sent every 20 ticks = 1 second at full TPS) to estimate server TPS.
 * Smoothed exponentially so the HUD readout doesn't flicker.
 */
@Mixin(ClientPlayNetworkHandler.class)
abstract class PacketTimingMixin {

    @Inject(method = "onWorldTimeUpdate", at = @At("HEAD"))
    private void g1ax$trackTimeUpdate(WorldTimeUpdateS2CPacket packet, CallbackInfo ci) {
        long now = System.nanoTime();
        long last = VisualHooks.lastTimeUpdateNano;
        VisualHooks.lastTimeUpdateNano = now;
        if (last > 0) {
            double elapsedSeconds = (now - last) / 1_000_000_000.0;
            if (elapsedSeconds > 0.01 && elapsedSeconds < 10.0) {
                // 20 ticks per time_update packet at full TPS.
                float instantTps = (float) (20.0 / elapsedSeconds);
                float prev = VisualHooks.estimatedTps;
                if (prev < 0) {
                    VisualHooks.estimatedTps = instantTps;
                } else {
                    // Exponential smoothing (α = 0.3).
                    VisualHooks.estimatedTps = prev * 0.7f + instantTps * 0.3f;
                }
            }
        }
    }
}
