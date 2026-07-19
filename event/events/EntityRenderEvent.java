package dev.akatriggered.g1ax.event.events;

import dev.akatriggered.g1ax.event.Event;

/**
 * Fired for each entity about to be rendered. Cancelling skips rendering
 * that entity this frame.
 */
public final class EntityRenderEvent extends Event {

    private final Object entity;

    public EntityRenderEvent(Object entity) {
        this.entity = entity;
    }

    /** The entity being rendered; typed loosely to keep events MC-agnostic. */
    public Object entity() {
        return entity;
    }
}
