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
import dev.akatriggered.g1ax.ui.widget.ScrollView;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Util;

import java.net.URI;
import java.util.List;

/**
 * Full-screen showcase of the author's Modrinth projects, opened from the
 * main menu's "G1AX CREATIONS" button. Features beautiful gradient cards
 * with hover glow, download counts, and clickable links.
 */
public final class G1axCreationsScreen extends UIRoot {

    private final ModrinthCatalog catalog;
    private final AnimatedValue entrance = new AnimatedValue(0f);

    /** Vibrant card accent colors, cycled per card for visual variety. */
    private static final Color[] CARD_ACCENTS = {
            Color.hex("#F59E42"), // amber
            Color.hex("#4CC38A"), // emerald
            Color.hex("#5CA8E5"), // blue
            Color.hex("#E5665C"), // coral
            Color.hex("#B48AE5"), // lavender
            Color.hex("#E5A84C"), // gold
            Color.hex("#5CE5C3"), // teal
            Color.hex("#E55C8A"), // rose
    };

    public G1axCreationsScreen(Renderer renderer, ThemeManager themes,
                               AnimationEngine animations, ModrinthCatalog catalog) {
        super("G1ax Creations", renderer, themes, animations);
        this.catalog = catalog;
        entrance.animateTo(1f, 0.5f, Easing.CUBIC_OUT);
    }

    @Override
    protected void renderBackdrop(UIContext ctx, DrawContext draw) {
        entrance.update(lastDt);
        float in = entrance.get();

        // Deep gradient backdrop.
        ctx.renderer().gradientV(draw, 0, 0, width, height,
                ctx.theme().color("surface.overlay"), ctx.theme().color("surface.base"));

        // Title block.
        float cx = width / 2f;
        float titleSize = 24f;
        String title = "G1AX CREATIONS";
        float bw = ctx.renderer().titleWidth(title, titleSize);
        ctx.renderer().title(draw, title, cx - bw / 2f, 28,
                titleSize, ctx.theme().color("accent.primary").fade(in));

        String sub = "Mods by tech.anupam — click to open on Modrinth";
        float sw = ctx.renderer().textWidth(sub);
        ctx.renderer().text(draw, sub, cx - sw / 2f, 62,
                ctx.theme().color("text.secondary").fade(0.8f * in));

        // Thin accent line under the title.
        ctx.renderer().rect(draw, cx - 80, 80, 160, 1,
                ctx.theme().color("accent.primary").fade(0.4f * in));
    }

    @Override
    protected void rebuild(int width, int height) {
        root().clearChildren();

        // Back button.
        UIComponent back = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                Color c = ctx.theme().color("text.secondary")
                        .lerp(ctx.theme().color("accent.primary"), hover.get());
                ctx.renderer().text(draw, "← Back", x, y + 3, c);
            }

            @Override
            protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                close();
                return true;
            }
        };
        back.setBounds(20, 30, 80, 20);
        root().addChild(back);

        // Scrollable card grid.
        ScrollView scroll = new ScrollView();
        float scrollTop = 92;
        scroll.setBounds(0, scrollTop, width, height - scrollTop - 10);
        root().addChild(scroll);

        List<ModrinthCatalog.Project> projects = catalog != null ? catalog.projects() : null;
        if (projects == null) {
            String msg = catalog != null && catalog.hasFailed()
                    ? "Could not reach Modrinth."
                    : "Loading projects...";
            UIComponent label = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    float tw = ctx.renderer().textWidth(msg);
                    ctx.renderer().text(draw, msg, x + (width - tw) / 2f, y + 20,
                            ctx.theme().color("text.disabled"));
                }
            };
            label.setBounds(0, scrollTop, width, 60);
            scroll.addChild(label);
            scroll.setContentHeight(80);
            return;
        }

        // Card grid — responsive columns.
        float padding = 24;
        float areaW = width - padding * 2;
        int cols = areaW > 680 ? 3 : areaW > 400 ? 2 : 1;
        float gap = 14;
        float cardW = (areaW - gap * (cols - 1)) / cols;
        float cardH = 100;

        for (int i = 0; i < projects.size(); i++) {
            final ModrinthCatalog.Project p = projects.get(i);
            final Color accent = CARD_ACCENTS[i % CARD_ACCENTS.length];
            float cx = padding + (i % cols) * (cardW + gap);
            float cy = scrollTop + 8 + (float) (i / cols) * (cardH + gap);

            UIComponent card = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    float h = hover.get();

                    // Card background with subtle gradient.
                    Color bgBase = ctx.theme().color("surface.raised").fade(0.92f);
                    Color bgHover = accent.fade(0.12f);
                    Color bg = bgBase.lerp(bgHover, h);
                    ctx.renderer().roundedRect(draw, x, y, width, height, 10f, bg);

                    // Accent left stripe.
                    ctx.renderer().roundedRect(draw, x, y, 4, height, 2f,
                            accent.fade(0.6f + 0.4f * h));

                    // Hover glow outline.
                    if (h > 0.01f) {
                        ctx.renderer().roundedOutline(draw, x, y, width, height, 10f, 1.2f,
                                accent.fade(0.5f * h));
                    } else {
                        ctx.renderer().roundedOutline(draw, x, y, width, height, 10f, 1f,
                                ctx.theme().color("surface.stroke").fade(0.5f));
                    }

                    // Title.
                    ctx.renderer().title(draw, p.title(), x + 16, y + 14, 10f,
                            ctx.theme().color("text.primary"));

                    // Description (truncated to fit).
                    String desc = p.description();
                    float maxDescW = width - 32;
                    while (ctx.renderer().textWidth(desc) > maxDescW && desc.length() > 4) {
                        desc = desc.substring(0, desc.length() - 4) + "...";
                    }
                    ctx.renderer().text(draw, desc, x + 16, y + 38,
                            ctx.theme().color("text.secondary").fade(0.8f));

                    // Downloads badge.
                    String dl = formatDownloads(p.downloads());
                    String dlLabel = "↓ " + dl;
                    float dlW = ctx.renderer().textWidth(dlLabel);
                    float badgeX = x + width - dlW - 20;
                    float badgeY = y + height - 28;
                    ctx.renderer().roundedRect(draw, badgeX - 6, badgeY - 3,
                            dlW + 12, 18, 4f, accent.fade(0.15f));
                    ctx.renderer().text(draw, dlLabel, badgeX, badgeY,
                            accent.lerp(ctx.theme().color("text.primary"), 0.3f));

                    // "Open" hint on hover.
                    if (h > 0.3f) {
                        String hint = "Click to open →";
                        float hw = ctx.renderer().textWidth(hint);
                        ctx.renderer().text(draw, hint, x + 16, y + height - 26,
                                ctx.theme().color("text.disabled").fade(h));
                    }
                }

                @Override
                protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                    try {
                        Util.getOperatingSystem().open(URI.create(p.url()));
                    } catch (Exception ignored) {
                    }
                    return true;
                }
            };
            card.setBounds(cx, cy, cardW, cardH);
            scroll.addChild(card);
        }

        int rows = (projects.size() + cols - 1) / cols;
        scroll.setContentHeight(8 + rows * (cardH + gap) + 20);
    }

    private static String formatDownloads(int downloads) {
        if (downloads >= 1_000_000) {
            return String.format("%.1fM", downloads / 1_000_000f);
        }
        if (downloads >= 1000) {
            return String.format("%.1fk", downloads / 1000f);
        }
        return String.valueOf(downloads);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        MinecraftClient client = MinecraftClient.getInstance();
        // Return to the main menu, not vanilla title screen.
        client.setScreen(null); // triggers TitleScreen → gets replaced by MainMenu
    }
}
