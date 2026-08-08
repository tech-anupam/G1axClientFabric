package dev.akatriggered.g1ax.gui;

import dev.akatriggered.g1ax.anim.AnimatedValue;
import dev.akatriggered.g1ax.anim.AnimationEngine;
import dev.akatriggered.g1ax.anim.Easing;
import dev.akatriggered.g1ax.promo.ModrinthCatalog;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.theme.ThemeManager;
import dev.akatriggered.g1ax.ui.UIComponent;
import dev.akatriggered.g1ax.ui.UIContext;
import dev.akatriggered.g1ax.ui.UIRoot;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;

import java.util.ArrayList;
import java.util.List;

/**
 * The G1ax home screen, Lunar-style: centered wordmark over a dark ambient
 * backdrop with slow floating particles, a stack of pill buttons beneath,
 * and a version strip in the corners. Pure G1ax rendering — no vanilla
 * widgets, textures, or panorama.
 */
public final class MainMenu extends UIRoot {

    private final ModrinthCatalog catalog;
    private final AnimatedValue entrance  = new AnimatedValue(0f);
    private final AnimatedValue presetFade = new AnimatedValue(1f); // cross-fade on preset switch
    private String lastPresetName = "";
    private float presetLabelTimer = 0f;

    /** Deterministic pseudo-random ambient particles (seeded, no RNG per frame). */
    private static final int PARTICLES = 48;

    public MainMenu(Renderer renderer, ThemeManager themes, AnimationEngine animations, ModrinthCatalog catalog) {
        super("G1ax Home", renderer, themes, animations);
        this.catalog = catalog;
        entrance.animateTo(1f, 0.6f, Easing.CUBIC_OUT);

        dev.akatriggered.g1ax.render.AnimatedBackgroundManager bgManager = dev.akatriggered.g1ax.core.G1ax.get() != null
                ? dev.akatriggered.g1ax.core.G1ax.get().services().find(dev.akatriggered.g1ax.render.AnimatedBackgroundManager.class).orElse(null)
                : null;
        if (bgManager != null) {
            bgManager.setPreset(dev.akatriggered.g1ax.render.AnimatedBackgroundManager.Preset.LANTERN_GIF);
        }
    }

    public MainMenu(Renderer renderer, ThemeManager themes, AnimationEngine animations) {
        this(renderer, themes, animations, null);
    }

    /** Layout: the logo + button stack is one vertically centered block. */
    private static final float BTN_H = 26;
    private static final float BTN_GAP = 10;
    private static final float LOGO_H = 78; // wordmark + subtitle + divider
    private static final float BLOCK_GAP = 18; // divider to first button

    private boolean isModMenuLoaded() {
        return FabricLoader.getInstance().isModLoaded("modmenu");
    }

    private int buttonCount() {
        int count = 5; // SINGLEPLAYER, MULTIPLAYER, G1AX CREATIONS, SETTINGS, QUIT
        if (isModMenuLoaded()) {
            count++; // MODS (ModMenu)
        }
        return count;
    }

    /** Shrink factor for small windows: 1 = full size, down to 0.55. */
    private float layoutScale() {
        int count = buttonCount();
        float full = LOGO_H + BLOCK_GAP + count * (BTN_H + BTN_GAP) - BTN_GAP;
        float available = height - 36; // top+bottom margins
        return Math.max(0.55f, Math.min(1f, available / full));
    }

    private float blockHeight() {
        float s = layoutScale();
        int count = buttonCount();
        return (LOGO_H + BLOCK_GAP) * s + count * (BTN_H + BTN_GAP) * s - BTN_GAP * s;
    }

    private float blockTop() {
        // Bias slightly upward, clamp so nothing ever clips.
        return Math.max(18, (height - blockHeight()) * 0.42f);
    }

    @Override
    protected void renderBackdrop(UIContext ctx, DrawContext draw) {
        entrance.update(lastDt);
        presetFade.update(lastDt);
        float in = entrance.get();

        // Animated Background Manager
        boolean videoRendered = false;
        var bgManager = dev.akatriggered.g1ax.core.G1ax.get() != null
                ? dev.akatriggered.g1ax.core.G1ax.get().services().get(dev.akatriggered.g1ax.render.AnimatedBackgroundManager.class)
                : null;
        if (bgManager != null) {
            videoRendered = bgManager.renderBackground(draw, (int) width, (int) height, lastDt);

            // Update cross-fade animation when preset changes
            String curPreset = bgManager.getPreset().name();
            if (!curPreset.equals(lastPresetName) && !lastPresetName.isEmpty()) {
                presetFade.snapTo(0f);
                presetFade.animateTo(1f, 0.45f, Easing.CUBIC_OUT);
            }
            lastPresetName = curPreset;
        }

        if (!videoRendered) {
            ctx.renderer().gradientV(draw, 0, 0, width, height,
                    ctx.theme().color("surface.overlay"), ctx.theme().color("surface.base"));
        }

        // Slow ambient dust: position derived from a seeded hash + time (procedural presets only).
        boolean isProcedural = bgManager == null ||
                bgManager.getPreset() == dev.akatriggered.g1ax.render.AnimatedBackgroundManager.Preset.DEEP_SPACE ||
                bgManager.getPreset() == dev.akatriggered.g1ax.render.AnimatedBackgroundManager.Preset.NEON_CYBER ||
                bgManager.getPreset() == dev.akatriggered.g1ax.render.AnimatedBackgroundManager.Preset.OCEAN_ABYSS ||
                bgManager.getPreset() == dev.akatriggered.g1ax.render.AnimatedBackgroundManager.Preset.SUNSET_FIRE;

        if (isProcedural) {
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

        List<String[]> buttonList = new ArrayList<>();
        buttonList.add(new String[]{"SINGLEPLAYER", "sp", "1"});
        buttonList.add(new String[]{"MULTIPLAYER", "mp", "0"});
        if (isModMenuLoaded()) {
            buttonList.add(new String[]{"MODS", "mods", "0"});
        }
        buttonList.add(new String[]{"G1AX CREATIONS", "creations", "0"});
        buttonList.add(new String[]{"SETTINGS", "opts", "0"});
        buttonList.add(new String[]{"QUIT", "quit", "0"});

        float y = firstY;
        for (String[] entry : buttonList) {
            final String label = entry[0];
            final String action = entry[1];
            final boolean primary = entry[2].equals("1");
            UIComponent pill = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    float r = 6f;
                    float grow = 1.5f * hover.get() - 1f * press.get();
                    float bx = x - grow;
                    float bw = width + 2 * grow;

                    Color accent = ctx.theme().color("accent.primary");
                    if (primary) {
                        Color bg = accent.lerp(Color.rgb(255, 255, 255), 0.08f * hover.get());
                        ctx.renderer().roundedRect(draw, bx, y, bw, height, r, bg);
                    } else if (action.equals("creations")) {
                        Color bg = ctx.theme().color("surface.raised")
                                .lerp(accent.fade(0.25f), hover.get());
                        ctx.renderer().roundedRect(draw, bx, y, bw, height, r, bg);
                        ctx.renderer().roundedOutline(draw, bx, y, bw, height, r, 1f,
                                accent.fade(0.4f + 0.6f * hover.get()));
                    } else {
                        Color bg = ctx.theme().color("surface.raised")
                                .lerp(ctx.theme().color("surface.overlay"), hover.get());
                        ctx.renderer().roundedRect(draw, bx, y, bw, height, r, bg);
                        ctx.renderer().roundedOutline(draw, bx, y, bw, height, r, 1f,
                                ctx.theme().color("surface.stroke")
                                        .lerp(accent, 0.55f * hover.get()));
                    }

                    Color text = primary ? Color.rgb(26, 18, 6)
                            : action.equals("creations") ? accent.lerp(ctx.theme().color("text.primary"), hover.get())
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

        // Corner version strip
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
        strip.setBounds(0, 0, 0, 0);
        root().addChild(strip);

        // ── Top-Right Square Theme Switcher Button ────────────────────────────
        var bgManager = dev.akatriggered.g1ax.core.G1ax.get() != null
                ? dev.akatriggered.g1ax.core.G1ax.get().services()
                        .get(dev.akatriggered.g1ax.render.AnimatedBackgroundManager.class)
                : null;

        if (bgManager != null) {
            float size = 24f;
            float btnX = width - size - 12f;
            float btnY = 12f;

            final var manager = bgManager;
            final dev.akatriggered.g1ax.render.AnimatedBackgroundManager.Preset[] presets =
                    dev.akatriggered.g1ax.render.AnimatedBackgroundManager.Preset.values();

            UIComponent themeBtn = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    Color accent = ctx.theme().color("accent.primary");
                    float hov = hover.get();

                    // Square glass button with rounded corners
                    Color bg = Color.rgba(14, 18, 28, (int) (150 + hov * 40));
                    ctx.renderer().roundedRect(draw, x, y, width, height, 6f, bg);
                    ctx.renderer().roundedOutline(draw, x, y, width, height, 6f, 1f,
                            Color.rgba(255, 255, 255, (int) (25 + hov * 30)).lerp(accent, hov * 0.4f));

                    // Palette / Theme Icon: 4 colored quadrant dots
                    float cx = x + width / 2f;
                    float cy = y + height / 2f;
                    Color c1 = Color.hex("#6366F1"); // Indigo
                    Color c2 = Color.hex("#8B5CF6"); // Purple
                    Color c3 = Color.hex("#06B6D4"); // Cyan
                    Color c4 = Color.hex("#F59E0B"); // Amber

                    ctx.renderer().circle(draw, cx - 3.5f, cy - 3.5f, 2f, c1);
                    ctx.renderer().circle(draw, cx + 3.5f, cy - 3.5f, 2f, c2);
                    ctx.renderer().circle(draw, cx - 3.5f, cy + 3.5f, 2f, c3);
                    ctx.renderer().circle(draw, cx + 3.5f, cy + 3.5f, 2f, c4);

                    // Hover Tooltip / Theme Name Badge
                    if (hov > 0.01f) {
                        String name = manager.getPreset().displayName;
                        String tooltip = "Theme: " + name;
                        float tw = ctx.renderer().textWidth(tooltip);
                        float tipW = tw + 12f;
                        float tipH = 18f;
                        float tipX = x - tipW - 6f;
                        float tipY = y + (height - tipH) / 2f;

                        ctx.renderer().roundedRect(draw, tipX, tipY, tipW, tipH, 4f, Color.rgba(10, 13, 20, (int) (210 * hov)));
                        ctx.renderer().roundedOutline(draw, tipX, tipY, tipW, tipH, 4f, 1f, Color.rgba(255, 255, 255, (int) (35 * hov)));
                        ctx.renderer().text(draw, tooltip, tipX + 6f, tipY + (tipH - ctx.renderer().textHeight()) / 2f,
                                ctx.theme().color("text.primary").fade(hov));
                    }
                }

                @Override
                protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                    int cur = manager.getPreset().ordinal();
                    cur = (cur + 1) % presets.length;
                    manager.setPreset(presets[cur]);
                    return true;
                }
            };
            themeBtn.setBounds(btnX, btnY, size, size);
            root().addChild(themeBtn);
        }
    }

    /** Converts DEEP_SPACE → "Deep Space" for display. */
    private static String formatPresetName(String enumName) {
        StringBuilder sb = new StringBuilder();
        for (String word : enumName.split("_")) {
            if (!word.isEmpty()) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(Character.toUpperCase(word.charAt(0)));
                sb.append(word.substring(1).toLowerCase());
            }
        }
        return sb.toString();
    }

    private void navigate(MinecraftClient client, String action) {
        switch (action) {
            case "sp" -> client.setScreen(new SelectWorldScreen(this));
            case "mp" -> client.setScreen(new MultiplayerScreen(this));
            case "mods" -> openModMenuScreen(client);
            case "creations" -> client.setScreen(new G1axCreationsScreen(ctx.renderer(), ctx.themes(), ctx.animations(), catalog));
            case "opts" -> client.setScreen(new OptionsScreen(this, client.options));
            case "quit" -> client.scheduleStop();
            default -> {
            }
        }
    }

    private void openModMenuScreen(MinecraftClient client) {
        try {
            Class<?> modsScreenClass = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
            Screen modsScreen = (Screen) modsScreenClass.getConstructor(Screen.class).newInstance(this);
            client.setScreen(modsScreen);
        } catch (Throwable t) {
            org.slf4j.LoggerFactory.getLogger("G1ax/MainMenu")
                    .error("Failed to open ModMenu screen", t);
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
