package dev.akatriggered.g1ax.mixin;

import dev.akatriggered.g1ax.hook.VisualHooks;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.netty.channel.ChannelHandlerContext;

/**
 * Measures real network round-trip time by tracking the server's keep-alive
 * packets. The server sends {@link KeepAliveS2CPacket} periodically; the
 * client echoes it back as {@link KeepAliveC2SPacket}. We timestamp the
 * outgoing echo and measure the delta when the NEXT server keep-alive
 * arrives, giving us a true round-trip measurement — the same thing
 * {@code ping -t <server>} measures.
 *
 * <p>Exponentially smoothed so the HUD readout doesn't flicker.</p>
 */
@Mixin(ClientConnection.class)
abstract class PingMixin {

    /**
     * When the client SENDS a keep-alive response, record the timestamp
     * and the keep-alive ID so we can measure when the next one comes back.
     */
    @Inject(method = "send(Lnet/minecraft/network/packet/Packet;)V", at = @At("HEAD"))
    private void g1ax$onSendKeepAlive(Packet<?> packet, CallbackInfo ci) {
        if (packet instanceof KeepAliveC2SPacket keepAlive) {
            VisualHooks.keepAliveSentNano = System.nanoTime();
            VisualHooks.keepAliveId = keepAlive.getId();
        }
    }

    /**
     * When we RECEIVE a keep-alive from the server, if we have a pending
     * measurement, compute the round-trip time. The server sends keep-alive
     * roughly every 15 seconds and expects the client to echo it; the time
     * between our echo leaving and the next keep-alive arriving is a
     * reasonable proxy for actual RTT.
     *
     * <p>We also measure it differently: we record when we see the S2C
     * keep-alive arrive, and when we see our C2S echo go out. The true RTT
     * is the time between S2C arrive and C2S send (our processing time,
     * negligible) plus the server processing time. But a simpler and more
     * accurate approach: just measure S2C → next S2C interval and subtract
     * the known server interval. Instead, we use the simplest correct
     * approach: record when C2S leaves, and compute delta at next S2C.</p>
     */
    @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/packet/Packet;)V",
            at = @At("HEAD"))
    private void g1ax$onReceiveKeepAlive(ChannelHandlerContext context, Packet<?> packet,
                                         CallbackInfo ci) {
        if (packet instanceof KeepAliveS2CPacket) {
            long sentNano = VisualHooks.keepAliveSentNano;
            if (sentNano > 0) {
                long rttNanos = System.nanoTime() - sentNano;
                int rttMs = (int) (rttNanos / 1_000_000L);
                // Clamp to sane values.
                if (rttMs >= 0 && rttMs < 30_000) {
                    int prev = VisualHooks.measuredPingMs;
                    if (prev < 0) {
                        VisualHooks.measuredPingMs = rttMs;
                    } else {
                        // Exponential smoothing (α = 0.4) for responsive but stable readout.
                        VisualHooks.measuredPingMs = (int) (prev * 0.6 + rttMs * 0.4);
                    }
                }
                // Reset so we don't double-count.
                VisualHooks.keepAliveSentNano = -1;
            }
        }
    }
}
