package dev.akatriggered.g1ax.event.events;

import dev.akatriggered.g1ax.event.Event;

/** Client world lifecycle notifications. Not cancellable. */
public final class WorldEvent extends Event {

    public enum State { LOAD, UNLOAD }

    private final State state;

    public WorldEvent(State state) {
        this.state = state;
    }

    public State state() {
        return state;
    }
}
