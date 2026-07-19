package dev.akatriggered.g1ax.gui;

import dev.akatriggered.g1ax.anim.AnimatedValue;
import dev.akatriggered.g1ax.anim.AnimationEngine;
import dev.akatriggered.g1ax.anim.Easing;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.theme.ThemeManager;
import dev.akatriggered.g1ax.ui.UIComponent;
import dev.akatriggered.g1ax.ui.UIContext;
import dev.akatriggered.g1ax.ui.UIRoot;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;

/**
 * The G1ax home screen, Lunar-style: centered wordmark over a dark ambient
 * backdrop with slow floating particles, a stack of pill buttons beneath,
 * and a version strip in the corners. Pure G1ax rendering — no vanilla
 * widgets, textures, or panorama.
 */
public final class MainMenu extends UIRoot {

    private final AnimatedValue entrance = new AnimatedValue(0f);

    /** Deterministic pseudo-random ambient particles (seeded, no RNG per frame). */
    private static final int PARTICLES = 48;

    public MainMenu(Renderer renderer, ThemeManager themes, AnimationEngine animations) {
        super("G1ax Home", renderer, themes, animations);
        entrance.animateTo(1f, 0.6f, Easing.CUBIC_OUT);
    }

    /** Layout: the logo + button stack is one vertically centered block. */
    private static final float BTN_H = 26;
    private static final float BTN_GAP = 10;
    private static final int BTN_COUNT = 4;
    private static final float LOGO_H = 78; // wordmark + subtitle + divider
    private static final float BLOCK_GAP = 18; // divider to first button

    /** Shrink factor for small windows: 1 = full size, down to 0.55. */
    private float layoutScale() {
        float full = LOGO_H + BLOCK_GAP + BTN_COUNT * (BTN_H + BTN_GAP) - BTN_GAP;
        float available = height - 36; // top+bottom margins
        return Math.max(0.55f, Math.min(1f, available / full));
    }

    private float blockHeight() {
        float s = layoutScale();
        return (LOGO_H + BLOCK_GAP) * s + BTN_COUNT * (BTN_H + BTN_GAP) * s - BTN_GAP * s;
    }

    private float blockTop() {
        // Bias slightly upward, clamp so nothing ever clips.
        return Math.max(18, (height - blockHeight()) * 0.42f);
    }

    @Override
    protected void renderBackdrop(UIContext ctx, DrawContext draw) {
        entrance.update(lastDt);
        float in = entrance.get();

        // Deep night gradient.
        ctx.renderer().gradientV(draw, 0, 0, width, height,
                ctx.theme().color("surface.overlay"), ctx.theme().color("surface.base"));

        // Slow ambient dust: position derived from a seeded hash + time.
        double t = System.nanoTime() / 1_000_000_000.0;
        Color dust = ctx.theme().color("text.secondary");
        for (int i = 0; i < PARTICLES; i++) {
            float seed = i * 127.31f;
            float px = frac(seed * 0.731f + (float) t * (0.006f + (i % 5) * 0.002f)) * width;
            float py = frac(seed * 0.377f + (float) t * (0.010f + (i % 3) * 0.003f)) * height;
            float size = 1f + (i % 3) * 0.5f;
            float twinkle = 0.25f + 0.2f * (float) Math.sin(t * 0.8 + seed);
            ctx.renderer().circle(draw, px, py, size, dust.fade(twinkle * in));
        }

        // Wordmark block, scaled with the layout so it never collides.
        float s = layoutScale();
        float cx = width / 2f;
        float logoY = blockTop();
        float titleSize = 30f * s;
        String brand = "G1AX";
        float bw = ctx.renderer().titleWidth(brand, titleSize);
        ctx.renderer().title(draw, brand, cx - bw / 2f, logoY,
                titleSize, ctx.theme().color("text.primary").fade(in));
        String sub = "C L I E N T";
        float subSize = 10f * s;
        float sw = ctx.renderer().titleWidth(sub, subSize);
        ctx.renderer().title(draw, sub, cx - sw / 2f, logoY + 36 * s, subSize,
                ctx.theme().color("accent.primary").fade(in));
        // Thin divider under the logo.
        ctx.renderer().rect(draw, cx - 70 * s, logoY + 54 * s, 140 * s, 1,
                ctx.theme().color("surface.stroke").fade(in));
    }

    private static float frac(float v) {
        return v - (float) Math.floor(v);
    }

    @Override
    protected void rebuild(int width, int height) {
        root().clearChildren();
        MinecraftClient client = MinecraftClient.getInstance();

        float s = layoutScale();
        float cx = width / 2f;
        float btnW = 220 * s;
        float btnH = BTN_H * s;
        float btnGap = BTN_GAP * s;
        float firstY = blockTop() + (LOGO_H + BLOCK_GAP) * s;

        String[][] buttons = {
                {"SINGLEPLAYER", "sp", "1"},
                {"MULTIPLAYER", "mp", "0"},
                {"SETTINGS", "opts", "0"},
                {"QUIT", "quit", "0"},
        };
        float y = firstY;
        for (String[] entry : buttons) {
            final String label = entry[0];
            final String action = entry[1];
            final boolean primary = entry[2].equals("1");
            UIComponent pill = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    // Clean web card: small radius, flat fill, hairline stroke.
                    float r = 6f;
                    float grow = 1.5f * hover.get() - 1f * press.get();
                    float bx = x - grow;
                    float bw = width + 2 * grow;

                    Color accent = ctx.theme().color("accent.primary");
                    if (primary) {
                        Color bg = accent.lerp(Color.rgb(255, 255, 255), 0.08f * hover.get());
                        ctx.renderer().roundedRect(draw, bx, y, bw, height, r, bg);
                    } else {
                        Color bg = ctx.theme().color("surface.raised")
                                .lerp(ctx.theme().color("surface.overlay"), hover.get());
                        ctx.renderer().roundedRect(draw, bx, y, bw, height, r, bg);
                        ctx.renderer().roundedOutline(draw, bx, y, bw, height, r, 1f,
                                ctx.theme().color("surface.stroke")
                                        .lerp(accent, 0.55f * hover.get()));
                    }

                    Color text = primary ? Color.rgb(26, 18, 6)
                            : ctx.theme().color("text.secondary")
                            .lerp(ctx.theme().color("text.primary"), 0.4f + 0.6f * hover.get());
                    float tw = ctx.renderer().titleWidth(label, 9f);
                    ctx.renderer().title(draw, label, x + (width - tw) / 2f,
                            y + (height - 9f) / 2f, 9f, text);
                }

                @Override
                protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                    navigate(client, action);
                    return true;
                }
            };
            pill.setBounds(cx - btnW / 2, y, btnW, btnH);
            root().addChild(pill);
            y += btnH + btnGap;
        }

        // Corner strips, like a real client build stamp.
        UIComponent strip = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                ctx.renderer().text(draw, "G1ax Client 0.1.0 (1.21.11)", 10, height - 16,
                        ctx.theme().color("text.disabled"));
                String site = "anupambuilds.store";
                ctx.renderer().text(draw, site, width - ctx.renderer().textWidth(site) - 10,
                        height - 16, ctx.theme().color("text.disabled"));
            }
        };
        strip.setBounds(0, 0, 0, 0); // draws directly; no hit area
        root().addChild(strip);
    }

    private void navigate(MinecraftClient client, String action) {
        switch (action) {
            case "sp" -> client.setScreen(new SelectWorldScreen(this));
            case "mp" -> client.setScreen(new MultiplayerScreen(this));
            case "opts" -> client.setScreen(new OptionsScreen(this, client.options));
            case "quit" -> client.scheduleStop();
            default -> {
            }
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        // Home is the root screen; Esc does nothing here.
    }
}
