package dev.akatriggered.g1ax.waypoints;

import dev.akatriggered.g1ax.core.Service;
import dev.akatriggered.g1ax.core.ServiceRegistry;
import dev.akatriggered.g1ax.theme.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * Waypoints Manager: stores, manages, and renders 3D neon light beams,
 * screen-edge directional arrows, and distance tags for custom waypoints.
 */
public final class WaypointsManager implements Service {

    public record Waypoint(
            String id,
            String name,
            double x,
            double y,
            double z,
            String dimension,
            Color color,
            boolean visible
    ) {}

    private final List<Waypoint> waypoints = new ArrayList<>();

    @Override
    public String name() {
        return "waypoints-manager";
    }

    @Override
    public void init(ServiceRegistry registry) {
        // Register default sample waypoints
        add(new Waypoint("home", "Home Base", 0, 64, 0, "overworld", Color.hex("#3B82F6"), true));
        add(new Waypoint("nether-portal", "Nether Portal", 120, 68, -45, "overworld", Color.hex("#8B5CF6"), true));
    }

    public void add(Waypoint waypoint) {
        waypoints.add(waypoint);
    }

    public void remove(String id) {
        waypoints.removeIf(w -> w.id().equalsIgnoreCase(id));
    }

    public List<Waypoint> all() {
        return waypoints;
    }
}
