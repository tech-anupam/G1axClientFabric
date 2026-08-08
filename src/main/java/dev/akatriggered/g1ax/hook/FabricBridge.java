package dev.akatriggered.g1ax.hook;

import dev.akatriggered.g1ax.anim.AnimationEngine;
import dev.akatriggered.g1ax.core.Service;
import dev.akatriggered.g1ax.core.ServiceRegistry;
import dev.akatriggered.g1ax.event.EventBus;
import dev.akatriggered.g1ax.event.events.ChatEvent;
import dev.akatriggered.g1ax.event.events.ConnectionEvent;
import dev.akatriggered.g1ax.event.events.Render2DEvent;
import dev.akatriggered.g1ax.event.events.Render3DEvent;
import dev.akatriggered.g1ax.event.events.TickEvent;
import dev.akatriggered.g1ax.event.events.WorldEvent;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.util.Identifier;

/**
 * Bridges Fabric API callbacks into the G1ax {@link EventBus}. Game events
 * that Fabric already exposes cleanly are subscribed here; only hooks Fabric
 * does not provide (raw input, packets, screen swaps) use our own mixins.
 */
public final class FabricBridge implements Service {

    private static final Identifier OVERLAY_LAYER = Identifier.of("g1axclientsidemod", "overlay");

    private EventBus bus;
    private AnimationEngine animations;
    private boolean hadWorld;

    @Override
    public String name() {
        return "fabric-bridge";
    }

    @Override
    public void init(ServiceRegistry registry) {
        bus = registry.get(EventBus.class);
        animations = registry.find(AnimationEngine.class).orElse(null);

        ClientTickEvents.END_CLIENT_TICK.register(client -> bus.post(TickEvent.INSTANCE));

        // Combo Counter hit tracking
        net.fabricmc.fabric.api.event.player.AttackEntityCallback.EVENT
                .register((player, world, hand, entity, hitResult) -> {
                    if (world.isClient()) {
                        dev.akatriggered.g1ax.hud.widget.ComboWidget.onHitEntity();
                    }
                    return net.minecraft.util.ActionResult.PASS;
                });

        // Our overlay draws above the whole vanilla HUD; this pass also
        // drives the animation clock so all UI motion is delta-timed.
        HudElementRegistry.addLast(OVERLAY_LAYER, (context, tickCounter) -> {
            if (animations != null) {
                animations.tickFrame();
            }
            bus.post(new Render2DEvent(context, tickCounter.getTickProgress(true)));
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> bus.post(new Render3DEvent(context.matrices(), 0f)));

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) {
                bus.post(new ChatEvent(message.getString()));
            }
        });
        ClientReceiveMessageEvents.CHAT
                .register((message, signed, sender, params, timestamp) -> bus.post(new ChatEvent(message.getString())));

        // World load/unload derived from the world-change callback: null world
        // means we left to the menu, non-null means a (new) world is active.
        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((client, world) -> {
            if (hadWorld) {
                bus.post(new WorldEvent(WorldEvent.State.UNLOAD));
            }
            hadWorld = world != null;
            if (hadWorld) {
                bus.post(new WorldEvent(WorldEvent.State.LOAD));
            }
        });

        ClientPlayConnectionEvents.JOIN
                .register((handler, sender, client) -> bus.post(new ConnectionEvent(ConnectionEvent.State.JOIN)));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            bus.post(new ConnectionEvent(ConnectionEvent.State.DISCONNECT));
            // Reset per-server measurements so stale values don't carry over.
            VisualHooks.measuredPingMs = -1;
            VisualHooks.keepAliveSentNano = -1;
            VisualHooks.keepAliveId = -1;
            VisualHooks.estimatedTps = -1f;
            VisualHooks.lastTimeUpdateNano = -1;
        });
    }
}
