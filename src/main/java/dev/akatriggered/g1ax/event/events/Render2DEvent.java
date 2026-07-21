package dev.akatriggered.g1ax.event.events;

import dev.akatriggered.g1ax.event.Event;

/**
 * 2D overlay render pass, fired every frame after the vanilla HUD. This is
 * where the G1ax HUD widgets and notifications draw. Not cancellable.
 */
public final class Render2DEvent extends Event {

    private final Object drawContext;
    private final float tickDelta;

    public Render2DEvent(Object drawContext, float tickDelta) {
        this.drawContext = drawContext;
        this.tickDelta = tickDelta;
    }

    /** The active {@code DrawContext}; typed loosely to keep events MC-agnostic. */
    public Object drawContext() {
        return drawContext;
    }

    public float tickDelta() {
        return tickDelta;
    }
}
