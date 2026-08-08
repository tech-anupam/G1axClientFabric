package dev.akatriggered.g1ax.waypoints;

import dev.akatriggered.g1ax.theme.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

/**
 * 3D & 2D Waypoints Renderer.
 *
 * <p>3D beam rendering is intentionally skipped in this build — 1.21.11 reorganised
 * the RenderLayer / RenderSetup / RenderPipeline stack significantly, so the
 * correct approach for colored geometry requires a {@code RenderPipeline} wrapping
 * a POSITION_COLOR shader that is registered via the data-pack system. That work
 * will be implemented once the pipeline API stabilises (see TODO below). The 2D
 * screen-edge arrows still work perfectly via {@link DrawContext}.</p>
 *
 * TODO: Implement 3D beams using RenderLayer.of(name, RenderSetup) with a custom
 *       RenderPipeline that uses the POSITION_COLOR vertex format once the
 *       appropriate render-pipeline builder is documented for 1.21.11.
 */
public final class WaypointsRenderer {

    /**
     * Called from the Render3DEvent to draw a vertical beacon beam above a waypoint.
     *
     * <p>Currently a no-op while the 1.21.11 RenderLayer API is being mapped.
     * 2D screen-edge arrows ({@link #renderScreenEdgeArrow}) still provide
     * directional waypoint navigation and are fully functional.</p>
     */
    @SuppressWarnings("unused")
    public static void render3DBeam(MatrixStack matrices, VertexConsumerProvider consumers,
                                    double cameraX, double cameraY, double cameraZ,
                                    double wpX, double wpY, double wpZ, Color color, float tickDelta) {
        // 3D beam rendering deferred — see class javadoc above.
    }

    /**
     * Render a Screen-Edge Directional Navigation Arrow + Distance Pill.
     * Fully functional for all 1.21.x builds.
     */
    public static void renderScreenEdgeArrow(DrawContext draw, String name, double distance,
                                             double angle, Color color, float screenW, float screenH) {
        float edgeRadiusX = screenW * 0.40f;
        float edgeRadiusY = screenH * 0.35f;

        float cx = screenW / 2f + (float) Math.cos(angle) * edgeRadiusX;
        float cy = screenH / 2f + (float) Math.sin(angle) * edgeRadiusY;

        cx = Math.max(60f, Math.min(screenW - 60f, cx));
        cy = Math.max(32f, Math.min(screenH - 32f, cy));

        MinecraftClient client = MinecraftClient.getInstance();
        String distStr = distance >= 1000
                ? String.format("%.1fkm", distance / 1000.0)
                : String.format("%.0fm", distance);
        String label = name + "  " + distStr;

        int textW = client.textRenderer.getWidth(label);
        float pillW = textW + 26f;
        float pillH = 20f;

        float px = cx - pillW / 2f;
        float py = cy - pillH / 2f;

        int bgArgb     = Color.rgba(12, 16, 26, 215).argb();
        int accentArgb = color.argb();

        // Glass Navigation Badge fill
        draw.fill((int) px, (int) py, (int)(px + pillW), (int)(py + pillH), bgArgb);

        // Border via 4 individual fills
        draw.fill((int) px, (int) py, (int)(px + pillW), (int)(py + 1), accentArgb);
        draw.fill((int) px, (int)(py + pillH - 1), (int)(px + pillW), (int)(py + pillH), accentArgb);
        draw.fill((int) px, (int) py, (int)(px + 1), (int)(py + pillH), accentArgb);
        draw.fill((int)(px + pillW - 1), (int) py, (int)(px + pillW), (int)(py + pillH), accentArgb);

        // Label text
        draw.drawText(client.textRenderer, label, (int)(px + 6), (int)(py + 6),
                Color.rgb(255, 255, 255).argb(), true);

        // Direction arrow pointer (ASCII safe)
        draw.drawText(client.textRenderer, ">", (int)(px + pillW - 13), (int)(py + 4), accentArgb, true);
    }
}
