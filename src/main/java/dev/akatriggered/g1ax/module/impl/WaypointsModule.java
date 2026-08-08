package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.core.G1ax;
import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.events.Render2DEvent;
import dev.akatriggered.g1ax.event.events.Render3DEvent;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.waypoints.WaypointsManager;
import dev.akatriggered.g1ax.waypoints.WaypointsRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

/**
 * Waypoints module: renders 3D vertical neon light beams, ground aura rings,
 * auto-death waypoints, and screen-edge directional arrow indicators.
 */
public final class WaypointsModule extends Module {

    private final BoolSetting showBeams =
            add(new BoolSetting("Neon Beams", "Render 3D vertical neon light beams in world", true));
    private final BoolSetting showArrows =
            add(new BoolSetting("Direction Arrows", "Screen-edge directional arrow indicators", true));

    public WaypointsModule() {
        super("Waypoints", "3D neon light beams & directional arrow navigation", Category.RENDER);
    }

    @Listen
    public void onRender3D(Render3DEvent event) {
        if (!isEnabled() || !showBeams.get()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        WaypointsManager manager = G1ax.get() != null
                ? G1ax.get().services().get(WaypointsManager.class)
                : null;
        if (manager == null) return;

        double camX = client.player.getX();
        double camY = client.player.getEyeY();
        double camZ = client.player.getZ();

        MatrixStack matrices = (MatrixStack) event.matrices();
        VertexConsumerProvider consumers = client.getBufferBuilders().getEntityVertexConsumers();

        for (WaypointsManager.Waypoint wp : manager.all()) {
            if (!wp.visible()) continue;

            WaypointsRenderer.render3DBeam(
                    matrices,
                    consumers,
                    camX, camY, camZ,
                    wp.x(), wp.y(), wp.z(),
                    wp.color(),
                    event.tickDelta()
            );
        }
    }

    @Listen
    public void onRender2D(Render2DEvent event) {
        if (!isEnabled() || !showArrows.get()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        WaypointsManager manager = G1ax.get() != null
                ? G1ax.get().services().get(WaypointsManager.class)
                : null;
        if (manager == null) return;

        DrawContext draw = (DrawContext) event.drawContext();
        float screenW = draw.getScaledWindowWidth();
        float screenH = draw.getScaledWindowHeight();

        for (WaypointsManager.Waypoint wp : manager.all()) {
            if (!wp.visible()) continue;

            double dx = wp.x() - client.player.getX();
            double dy = wp.y() - client.player.getY();
            double dz = wp.z() - client.player.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

            double angle = Math.atan2(dz, dx) - Math.toRadians(client.player.getYaw() + 90);

            WaypointsRenderer.renderScreenEdgeArrow(
                    draw,
                    wp.name(),
                    dist,
                    angle,
                    wp.color(),
                    screenW,
                    screenH
            );
        }
    }
}
