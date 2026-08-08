package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.ColorSetting;
import dev.akatriggered.g1ax.module.setting.EnumSetting;
import dev.akatriggered.g1ax.module.setting.IntSetting;
import dev.akatriggered.g1ax.theme.Color;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

import java.util.Arrays;

/**
 * Custom Crosshair module with 8 shapes (including freehand CUSTOM_DRAW signature canvas),
 * adjustable size, gap, thickness, outline, dynamic movement spread, and target highlight color.
 */
public final class CrosshairModule extends Module {

    public enum Style { DOT, CROSS, CIRCLE, SQUARE, ARROW, T_SHAPE, CROSS_DOT, CUSTOM_DRAW }

    public static final int GRID_SIZE = 16;

    private final EnumSetting<Style> style =
            add(new EnumSetting<>("Style", "Crosshair shape", Style.CUSTOM_DRAW));
    private final IntSetting size =
            add(new IntSetting("Size", "Crosshair size", 5, 2, 14));
    private final IntSetting gap =
            add(new IntSetting("Gap", "Center gap size", 2, 0, 8));
    private final IntSetting thickness =
            add(new IntSetting("Thickness", "Line thickness", 1, 1, 3));
    private final ColorSetting color =
            add(new ColorSetting("Color", "Crosshair color", Color.rgb(255, 255, 255)));
    private final BoolSetting outline =
            add(new BoolSetting("Outline", "Dark outline for high visibility", true));
    private final BoolSetting dynamicSpread =
            add(new BoolSetting("Dynamic Spread", "Expand gap when moving or attacking", true));
    private final BoolSetting targetHighlight =
            add(new BoolSetting("Target Highlight", "Red highlight when aiming at entities", true));

    /** 16x16 Custom freehand signature canvas matrix */
    private final boolean[][] customMatrix = new boolean[GRID_SIZE][GRID_SIZE];

    public CrosshairModule() {
        super("Crosshair", "Custom crosshair styles & freehand signature drawing", Category.RENDER);

        loadPreset("CROSS");

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla ->
                (context, tickCounter) -> {
                    if (!isEnabled()) {
                        vanilla.render(context, tickCounter);
                        return;
                    }
                    try {
                        drawCrosshair(context);
                    } catch (Throwable t) {
                        vanilla.render(context, tickCounter);
                    }
                });
    }

    public Style getStyle() {
        return style.get();
    }

    public int getGridSize() {
        return GRID_SIZE;
    }

    public boolean getPixel(int r, int c) {
        if (r >= 0 && r < GRID_SIZE && c >= 0 && c < GRID_SIZE) return customMatrix[r][c];
        return false;
    }

    public void setPixel(int r, int c, boolean state) {
        if (r >= 0 && r < GRID_SIZE && c >= 0 && c < GRID_SIZE) {
            customMatrix[r][c] = state;
        }
    }

    public void togglePixel(int r, int c) {
        if (r >= 0 && r < GRID_SIZE && c >= 0 && c < GRID_SIZE) {
            customMatrix[r][c] = !customMatrix[r][c];
        }
    }

    public void clearMatrix() {
        for (int r = 0; r < GRID_SIZE; r++) {
            Arrays.fill(customMatrix[r], false);
        }
    }

    public void loadPreset(String preset) {
        clearMatrix();
        int mid1 = GRID_SIZE / 2 - 1; // 7
        int mid2 = GRID_SIZE / 2;     // 8

        switch (preset.toUpperCase()) {
            case "CROSS" -> {
                for (int i = 2; i < GRID_SIZE - 2; i++) {
                    customMatrix[i][mid1] = true;
                    customMatrix[i][mid2] = true;
                    customMatrix[mid1][i] = true;
                    customMatrix[mid2][i] = true;
                }
            }
            case "DOT" -> {
                customMatrix[mid1][mid1] = customMatrix[mid1][mid2] = true;
                customMatrix[mid2][mid1] = customMatrix[mid2][mid2] = true;
            }
            case "HEART" -> {
                int[][] heartPixels = {
                        {4,6},{4,7},{4,8},{4,9},
                        {5,5},{5,6},{5,7},{5,8},{5,9},{5,10},
                        {6,4},{6,5},{6,6},{6,7},{6,8},{6,9},{6,10},{6,11},
                        {7,4},{7,5},{7,6},{7,7},{7,8},{7,9},{7,10},{7,11},
                        {8,5},{8,6},{8,7},{8,8},{8,9},{8,10},
                        {9,6},{9,7},{9,8},{9,9},
                        {10,7},{10,8}
                };
                for (int[] p : heartPixels) {
                    customMatrix[p[0]][p[1]] = true;
                }
            }
            case "SMILE" -> {
                customMatrix[5][5] = customMatrix[5][10] = true;
                customMatrix[6][5] = customMatrix[6][10] = true;
                customMatrix[9][4] = customMatrix[9][11] = true;
                for (int c = 5; c <= 10; c++) customMatrix[10][c] = true;
            }
        }
    }

    private void drawCrosshair(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden || client.player == null) {
            return;
        }
        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;

        int s = size.get();
        int g = gap.get();
        int th = thickness.get();

        // Dynamic spread when moving or attacking
        if (dynamicSpread.get() && client.player != null) {
            if (client.player.isSprinting() || client.player.getVelocity().horizontalLength() > 0.05) {
                g += 2;
            }
            if (client.player.handSwinging) {
                g += 2;
            }
        }

        // Target highlight
        Color finalCol = color.get();
        if (targetHighlight.get() && client.crosshairTarget != null
                && client.crosshairTarget.getType() == HitResult.Type.ENTITY) {
            if (((EntityHitResult) client.crosshairTarget).getEntity() instanceof LivingEntity) {
                finalCol = Color.hex("#EF4444"); // Vibrant Red
            }
        }

        int argb = finalCol.argb();
        int shadow = 0xCC000000;
        int halfTh = th / 2;

        switch (style.get()) {
            case DOT -> {
                int r = Math.max(1, th);
                if (outline.get()) {
                    ctx.fill(cx - r - 1, cy - r - 1, cx + r + 1, cy + r + 1, shadow);
                }
                ctx.fill(cx - r, cy - r, cx + r, cy + r, argb);
            }
            case CROSS, CROSS_DOT -> {
                if (outline.get()) {
                    ctx.fill(cx - halfTh - 1, cy - g - s - 1, cx - halfTh + th + 1, cy - g + 1, shadow);
                    ctx.fill(cx - halfTh - 1, cy + g, cx - halfTh + th + 1, cy + g + s + 1, shadow);
                    ctx.fill(cx - g - s - 1, cy - halfTh - 1, cx - g + 1, cy - halfTh + th + 1, shadow);
                    ctx.fill(cx + g, cy - halfTh - 1, cx + g + s + 1, cy - halfTh + th + 1, shadow);
                }
                ctx.fill(cx - halfTh, cy - g - s, cx - halfTh + th, cy - g, argb);
                ctx.fill(cx - halfTh, cy + g, cx - halfTh + th, cy + g + s, argb);
                ctx.fill(cx - g - s, cy - halfTh, cx - g, cy - halfTh + th, argb);
                ctx.fill(cx + g, cy - halfTh, cx + g + s, cy - halfTh + th, argb);

                if (style.get() == Style.CROSS_DOT) {
                    if (outline.get()) ctx.fill(cx - 2, cy - 2, cx + 2, cy + 2, shadow);
                    ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, argb);
                }
            }
            case T_SHAPE -> {
                if (outline.get()) {
                    ctx.fill(cx - halfTh - 1, cy + g, cx - halfTh + th + 1, cy + g + s + 1, shadow);
                    ctx.fill(cx - g - s - 1, cy - halfTh - 1, cx - g + 1, cy - halfTh + th + 1, shadow);
                    ctx.fill(cx + g, cy - halfTh - 1, cx + g + s + 1, cy + g + s + 1, shadow);
                }
                ctx.fill(cx - halfTh, cy + g, cx - halfTh + th, cy + g + s, argb);
                ctx.fill(cx - g - s, cy - halfTh, cx - g, cy - halfTh + th, argb);
                ctx.fill(cx + g, cy - halfTh, cx + g + s, cy - halfTh + th, argb);
            }
            case SQUARE -> {
                int side = g + s;
                if (outline.get()) {
                    ctx.fill(cx - side - 1, cy - side - 1, cx + side + 1, cy - side + th + 1, shadow);
                    ctx.fill(cx - side - 1, cy + side - th - 1, cx + side + 1, cy + side + 1, shadow);
                    ctx.fill(cx - side - 1, cy - side - 1, cx - side + th + 1, cy + side + 1, shadow);
                    ctx.fill(cx + side - th - 1, cy - side - 1, cx + side + 1, cy + side + 1, shadow);
                }
                ctx.fill(cx - side, cy - side, cx + side, cy - side + th, argb);
                ctx.fill(cx - side, cy + side - th, cx + side, cy + side, argb);
                ctx.fill(cx - side, cy - side, cx - side + th, cy + side, argb);
                ctx.fill(cx + side - th, cy - side, cx + side, cy + side, argb);
            }
            case CIRCLE -> {
                int r = g + s;
                for (int i = -r; i <= r; i++) {
                    for (int j = -r; j <= r; j++) {
                        double dist = Math.sqrt(i * i + j * j);
                        if (dist >= r - th && dist <= r) {
                            ctx.fill(cx + i, cy + j, cx + i + 1, cy + j + 1, argb);
                        }
                    }
                }
            }
            case ARROW -> {
                if (outline.get()) {
                    ctx.fill(cx - s - 1, cy + s - 1, cx + s + 1, cy + s + 2, shadow);
                    ctx.fill(cx - 1, cy - s - 1, cx + 2, cy + s + 1, shadow);
                }
                ctx.fill(cx - s, cy + s, cx + s + 1, cy + s + 1, argb);
                ctx.fill(cx, cy - s, cx + 1, cy + s + 1, argb);
            }
            case CUSTOM_DRAW -> {
                int pxSize = Math.max(1, th);
                int half = GRID_SIZE / 2;

                // Pass 1: Draw clean perimeter outline ONLY on exposed edges (no internal grid lines)
                if (outline.get()) {
                    for (int r = 0; r < GRID_SIZE; r++) {
                        for (int c = 0; c < GRID_SIZE; c++) {
                            if (customMatrix[r][c]) {
                                int px = cx + (c - half) * pxSize;
                                int py = cy + (r - half) * pxSize;

                                boolean topEmpty    = (r == 0 || !customMatrix[r - 1][c]);
                                boolean bottomEmpty = (r == GRID_SIZE - 1 || !customMatrix[r + 1][c]);
                                boolean leftEmpty   = (c == 0 || !customMatrix[r][c - 1]);
                                boolean rightEmpty  = (c == GRID_SIZE - 1 || !customMatrix[r][c + 1]);

                                if (topEmpty)    ctx.fill(px - 1, py - 1, px + pxSize + 1, py, shadow);
                                if (bottomEmpty) ctx.fill(px - 1, py + pxSize, px + pxSize + 1, py + pxSize + 1, shadow);
                                if (leftEmpty)   ctx.fill(px - 1, py - 1, px, py + pxSize + 1, shadow);
                                if (rightEmpty)  ctx.fill(px + pxSize, py - 1, px + pxSize + 1, py + pxSize + 1, shadow);
                            }
                        }
                    }
                }

                // Pass 2: Draw solid filled shape (adjacent pixels merge seamlessly into one solid object)
                for (int r = 0; r < GRID_SIZE; r++) {
                    for (int c = 0; c < GRID_SIZE; c++) {
                        if (customMatrix[r][c]) {
                            int px = cx + (c - half) * pxSize;
                            int py = cy + (r - half) * pxSize;
                            ctx.fill(px, py, px + pxSize, py + pxSize, argb);
                        }
                    }
                }
            }
        }
    }
}
