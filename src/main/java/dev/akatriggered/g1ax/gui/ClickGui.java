package dev.akatriggered.g1ax.gui;

import dev.akatriggered.g1ax.anim.AnimatedValue;
import dev.akatriggered.g1ax.anim.AnimationEngine;
import dev.akatriggered.g1ax.anim.Easing;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.ModuleManager;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.EnumSetting;
import dev.akatriggered.g1ax.module.setting.FloatSetting;
import dev.akatriggered.g1ax.module.setting.IntSetting;
import dev.akatriggered.g1ax.module.setting.KeybindSetting;
import dev.akatriggered.g1ax.module.setting.Setting;
import dev.akatriggered.g1ax.module.setting.TextSetting;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.theme.ThemeManager;
import dev.akatriggered.g1ax.ui.UIComponent;
import dev.akatriggered.g1ax.ui.UIContext;
import dev.akatriggered.g1ax.ui.UIRoot;
import dev.akatriggered.g1ax.ui.widget.Button;
import dev.akatriggered.g1ax.ui.widget.Cycler;
import dev.akatriggered.g1ax.ui.widget.KeybindButton;
import dev.akatriggered.g1ax.ui.widget.Label;
import dev.akatriggered.g1ax.ui.widget.ScrollView;
import dev.akatriggered.g1ax.ui.widget.Slider;
import dev.akatriggered.g1ax.ui.widget.Switch;
import dev.akatriggered.g1ax.ui.widget.TextField;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * G1ax Click GUI — Lunar-inspired redesign.
 *
 * <ul>
 * <li>Wide floating window (680 × 440 target) with frosted glass surface</li>
 * <li>Left sidebar (140 px) with animated accent bar on the active
 * category</li>
 * <li>Full-width module cards with thick left-stripe glow when enabled</li>
 * <li>Settings panel slides in from the right with a spring animation</li>
 * <li>Mods and Widgets tabs in the header</li>
 * </ul>
 */
public final class ClickGui extends UIRoot {

    // ── Layout constants ─────────────────────────────────────────────────────

    private static final float SIDEBAR_W = 120f;
    private static final float HEADER_H = 44f;
    private static final float GRID_CARD_H = 76f;
    private static final float GRID_GAP = 8f;
    private static final float CARD_RADIUS = 7f;

    // ── Services ──────────────────────────────────────────────────────────────

    private final ModuleManager modules;
    private final dev.akatriggered.g1ax.hud.HudManager hud;
    private final GuiService gui;

    // ── State ─────────────────────────────────────────────────────────────────

    private String activeTab;
    private Category activeCategory; // null = All
    private Module openModule; // non-null = settings panel showing
    private String searchQuery = "";
    private int currentPage = 0;

    // ── Animation ─────────────────────────────────────────────────────────────

    /** 0→1 window entrance (scale+fade). */
    private final AnimatedValue entrance = new AnimatedValue(0f);
    /** 0→1 settings panel slide-in (from right). */
    private final AnimatedValue settingsSlide = new AnimatedValue(0f);

    // ── Window geometry (computed in rebuild) ─────────────────────────────────

    private float winX, winY, winW, winH;

    // ── Content area ──────────────────────────────────────────────────────────

    private ScrollView content;

    // ── Category accent colors ────────────────────────────────────────────────

    private static Color categoryColor(Category cat) {
        if (cat == null)
            return Color.hex("#6366F1"); // All = Indigo
        return switch (cat) {
            case COMBAT -> Color.hex("#EF4444"); // Red
            case MOVEMENT -> Color.hex("#10B981"); // Emerald
            case RENDER -> Color.hex("#3B82F6"); // Blue
            case HUD -> Color.hex("#F59E0B"); // Amber
            case UTILITY -> Color.hex("#8B5CF6"); // Purple
            case CLIENT -> Color.hex("#64748B"); // Slate
        };
    }

    // ── Constructor ──────────────────────────────────────────────────────────

    public ClickGui(Renderer renderer, ThemeManager themes, AnimationEngine animations,
            ModuleManager modules, dev.akatriggered.g1ax.hud.HudManager hud,
            GuiService gui, String initialTab) {
        super("G1ax Menu", renderer, themes, animations);
        this.modules = modules;
        this.hud = hud;
        this.gui = gui;
        this.activeTab = initialTab;
        entrance.animateTo(1f, 0.22f, Easing.CUBIC_OUT);
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @Override
    public void close() {
        gui.saveNow();
        super.close();
    }

    // ── Vector Icon Rendering Helpers ──────────────────────────────────────────

    private void drawCategoryIcon(UIContext ctx, DrawContext draw, Category cat, float cx, float cy, Color color) {
        if (cat == null) {
            // "ALL": 2x2 grid icon
            ctx.renderer().rect(draw, cx - 4f, cy - 4f, 3f, 3f, color);
            ctx.renderer().rect(draw, cx + 1f, cy - 4f, 3f, 3f, color);
            ctx.renderer().rect(draw, cx - 4f, cy + 1f, 3f, 3f, color);
            ctx.renderer().rect(draw, cx + 1f, cy + 1f, 3f, 3f, color);
        } else {
            switch (cat) {
                case COMBAT -> {
                    // Crossed slashes / Swords icon
                    ctx.renderer().rect(draw, cx - 4f, cy - 4f, 2f, 8f, color);
                    ctx.renderer().rect(draw, cx + 2f, cy - 4f, 2f, 8f, color);
                    ctx.renderer().rect(draw, cx - 4f, cy - 1f, 8f, 2f, color);
                }
                case MOVEMENT -> {
                    // Speed dashes icon
                    ctx.renderer().rect(draw, cx - 4f, cy - 3f, 5f, 2f, color);
                    ctx.renderer().rect(draw, cx - 2f, cy, 6f, 2f, color);
                    ctx.renderer().rect(draw, cx - 4f, cy + 3f, 4f, 2f, color);
                }
                case RENDER -> {
                    // Eye / Lens icon
                    ctx.renderer().roundedOutline(draw, cx - 5f, cy - 3f, 10f, 6f, 3f, 1f, color);
                    ctx.renderer().circle(draw, cx, cy, 1.5f, color);
                }
                case HUD -> {
                    // HUD screen icon: window + header strip
                    ctx.renderer().roundedOutline(draw, cx - 5f, cy - 4f, 10f, 8f, 2f, 1f, color);
                    ctx.renderer().rect(draw, cx - 4f, cy - 2f, 8f, 1.5f, color);
                }
                case UTILITY -> {
                    // Wrench / Tool icon
                    ctx.renderer().rect(draw, cx - 1f, cy - 4f, 2f, 8f, color);
                    ctx.renderer().rect(draw, cx - 3f, cy - 4f, 6f, 2f, color);
                    ctx.renderer().rect(draw, cx - 2f, cy + 2f, 4f, 2f, color);
                }
                case CLIENT -> {
                    // Gear / Settings icon
                    drawGearIcon(ctx, draw, cx, cy, color);
                }
            }
        }
    }

    private void drawGearIcon(UIContext ctx, DrawContext draw, float cx, float cy, Color color) {
        // Vector Gear: Center circle + 4 outer cog teeth ticks
        ctx.renderer().circle(draw, cx, cy, 2.2f, color);
        ctx.renderer().rect(draw, cx - 0.8f, cy - 4.5f, 1.6f, 2f, color);
        ctx.renderer().rect(draw, cx - 0.8f, cy + 2.5f, 1.6f, 2f, color);
        ctx.renderer().rect(draw, cx - 4.5f, cy - 0.8f, 2f, 1.6f, color);
        ctx.renderer().rect(draw, cx + 2.5f, cy - 0.8f, 2f, 1.6f, color);
    }

    // ── Backdrop (Glassmorphic) ─────────────────────────────────────────────

    @Override
    protected void renderBackdrop(UIContext ctx, DrawContext draw) {
        entrance.update(lastDt);
        settingsSlide.update(lastDt);

        float in = entrance.get();

        // 1. World Glass Overlay (Translucent dark overlay)
        ctx.renderer().rect(draw, 0, 0, width, height,
                Color.rgba(5, 7, 12, (int) (110 * in)));

        if (in < 0.01f)
            return;

        // 2. Window Drop Shadow Glow
        ctx.renderer().shadow(draw, winX, winY + 4, winW, winH, 18f, 28,
                Color.rgba(0, 0, 0, (int) (150 * in)));

        // 3. Main Glass Window Surface (Translucent 50% glass)
        ctx.renderer().roundedRect(draw, winX, winY, winW, winH, 10f,
                Color.rgba(14, 17, 26, (int) (125 * in)));

        // 4. Glass Ambient Highlight Stroke (Top/Outer light sheen)
        ctx.renderer().roundedOutline(draw, winX, winY, winW, winH, 10f, 1f,
                Color.rgba(255, 255, 255, (int) (45 * in)));

        // 5. Header Separator Line
        ctx.renderer().rect(draw, winX + 1, winY + HEADER_H, winW - 2, 1f,
                Color.rgba(255, 255, 255, (int) (22 * in)));

        // 6. Frosted Sidebar Surface (Mods tab only)
        if (TabBar.TAB_MODS.equals(activeTab)) {
            ctx.renderer().rect(draw, winX + SIDEBAR_W, winY + HEADER_H + 1, 1f, winH - HEADER_H - 2,
                    Color.rgba(255, 255, 255, (int) (20 * in)));

            ctx.renderer().roundedRect(draw,
                    winX + 1, winY + HEADER_H + 1,
                    SIDEBAR_W - 2, winH - HEADER_H - 2,
                    0f,
                    Color.rgba(10, 12, 18, (int) (80 * in)));
        }
    }

    // ── Rebuild ───────────────────────────────────────────────────────────────

    @Override
    protected void rebuild(int width, int height) {
        root().clearChildren();

        winW = Math.min(600, width - 40);
        winH = Math.min(320, height - 20);
        winX = (width - winW) / 2f;
        winY = (height - winH) / 2f;

        buildHeader();

        if (TabBar.TAB_MODS.equals(activeTab)) {
            buildSidebar();
        }

        float contentX = TabBar.TAB_MODS.equals(activeTab) ? winX + SIDEBAR_W + 8 : winX + 10;
        content = new ScrollView();
        content.setBounds(contentX, winY + HEADER_H + 6,
                winX + winW - contentX - 8, winH - HEADER_H - 12);
        root().addChild(content);

        refresh();
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private void buildHeader() {
        // Brand: "G1AX CLIENT"
        UIComponent brand = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                float bw = ctx.renderer().title(draw, "G1AX", x, y + 3, 13f,
                        ctx.theme().color("text.primary"));
                ctx.renderer().title(draw, "CLIENT", x + bw + 5, y + 7, 7.5f,
                        ctx.theme().color("accent.primary"));
            }
        };
        brand.setBounds(winX + 14, winY + 11, 110, 24);
        root().addChild(brand);

        // Tab bar (centered).
        TabBar tabs = new TabBar(activeTab, tab -> {
            activeTab = tab;
            openModule = null;
            searchQuery = "";
            currentPage = 0;
            rebuild(ClickGui.this.width, ClickGui.this.height);
        });
        tabs.setBounds(winX + (winW - TabBar.W) / 2f, winY + (HEADER_H - TabBar.H) / 2f,
                TabBar.W, TabBar.H);
        root().addChild(tabs);

        // Search bar.
        TextField search = new TextField("Search...", q -> {
            searchQuery = q;
            openModule = null;
            currentPage = 0;
            refresh();
        });
        search.setBounds(winX + winW - 130, winY + (HEADER_H - 22) / 2f, 116, 22);
        search.setText(searchQuery);
        root().addChild(search);
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────

    private void buildSidebar() {
        float itemY = winY + HEADER_H + 10;
        // "All" entry first, then each category.
        for (int i = -1; i < Category.values().length; i++) {
            final Category cat = i < 0 ? null : Category.values()[i];
            final String label = cat == null ? "All" : cat.displayName();
            final Color accent = categoryColor(cat);

            UIComponent item = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    boolean active = activeCategory == cat && searchQuery.isEmpty();
                    float h = hover.get();

                    // Hover/active background.
                    if (active) {
                        ctx.renderer().roundedRect(draw, x, y, width, height, 5f,
                                accent.fade(0.22f));
                    } else if (h > 0.01f) {
                        ctx.renderer().roundedRect(draw, x, y, width, height, 5f,
                                ctx.theme().color("surface.overlay").fade(h * 0.4f));
                    }

                    // Accent stripe on the left when active.
                    if (active) {
                        ctx.renderer().roundedRect(draw, x, y + 4, 3f, height - 8, 1.5f, accent);
                    }

                    // Category Vector Icon
                    float iconX = x + 14f;
                    float iconY = y + height / 2f;
                    Color iconCol = active ? accent : ctx.theme().color("text.secondary").fade(0.7f + h * 0.3f);
                    drawCategoryIcon(ctx, draw, cat, iconX, iconY, iconCol);

                    // Label text.
                    Color textCol = active
                            ? ctx.theme().color("text.primary")
                            : ctx.theme().color("text.secondary").lerp(ctx.theme().color("text.primary"), h);
                    ctx.renderer().text(draw, label, x + 28, y + (height - ctx.renderer().textHeight()) / 2f, textCol);
                }

                @Override
                protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                    activeCategory = cat;
                    openModule = null;
                    searchQuery = "";
                    currentPage = 0;
                    rebuild(ClickGui.this.width, ClickGui.this.height);
                    return true;
                }
            };
            item.setBounds(winX + 6, itemY, SIDEBAR_W - 12, 24);
            root().addChild(item);
            itemY += 26;
        }
    }

    // ── Content refresh ───────────────────────────────────────────────────────

    private void refresh() {
        if (content == null)
            return;
        content.clearChildren();

        settingsSlide.animateTo(openModule != null ? 1f : 0f, 0.18f, Easing.CUBIC_OUT);

        if (openModule != null) {
            buildSettings();
        } else if (TabBar.TAB_COSMETICS.equals(activeTab)) {
            buildCosmeticsCards();
        } else if (TabBar.TAB_WAYPOINTS.equals(activeTab)) {
            buildWaypointCards();
        } else if (TabBar.TAB_WIDGETS.equals(activeTab)) {
            buildWidgetCards();
        } else {
            buildModuleCards();
        }
    }

    // ── Waypoints Manager Tab ──────────────────────────────────────────────────

    private void buildWaypointCards() {
        var waypointsManager = dev.akatriggered.g1ax.core.G1ax.get() != null
                ? dev.akatriggered.g1ax.core.G1ax.get().services()
                        .get(dev.akatriggered.g1ax.waypoints.WaypointsManager.class)
                : null;
        if (waypointsManager == null)
            return;

        // "Quick Add Current Location" button
        Button addBtn = new Button("+ Quick Add Current Location", () -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null) {
                int count = waypointsManager.all().size() + 1;
                String dim = client.world != null ? client.world.getRegistryKey().getValue().getPath() : "overworld";
                waypointsManager.add(new dev.akatriggered.g1ax.waypoints.WaypointsManager.Waypoint(
                        "wp-" + System.currentTimeMillis(),
                        "Location #" + count,
                        Math.round(client.player.getX()),
                        Math.round(client.player.getY()),
                        Math.round(client.player.getZ()),
                        dim,
                        Color.hex("#3B82F6"),
                        true));
                refresh();
            }
        }).accent();
        addBtn.setBounds(content.x(), content.y() + 4f, content.width() - 8, 24);
        content.addChild(addBtn);

        var list = waypointsManager.all();
        float cardY = content.y() + 34f;
        float cardW = content.width() - 8;

        for (var wp : list) {
            UIComponent wpCard = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    ctx.renderer().roundedRect(draw, x, y, width, height, 6f, Color.rgba(20, 24, 36, 140));
                    ctx.renderer().roundedOutline(draw, x, y, width, height, 6f, 1f, Color.rgba(255, 255, 255, 25));

                    // Color indicator dot
                    ctx.renderer().circle(draw, x + 12, y + 15, 4f, wp.color());

                    // Waypoint Name & Coords + Dimension Badge
                    String dimName = wp.dimension().toUpperCase();
                    ctx.renderer().text(draw, wp.name() + "  [" + dimName + "]", x + 24, y + 6,
                            ctx.theme().color("text.primary"));
                    String coordsStr = String.format("X: %.0f  Y: %.0f  Z: %.0f", wp.x(), wp.y(), wp.z());
                    ctx.renderer().text(draw, coordsStr, x + 24, y + 18,
                            ctx.theme().color("text.secondary").fade(0.7f));
                }
            };
            wpCard.setBounds(content.x(), cardY, cardW, 32f);
            content.addChild(wpCard);

            // Delete button on the right of card
            Button delBtn = new Button("Delete", () -> {
                waypointsManager.remove(wp.id());
                refresh();
            });
            delBtn.setBounds(content.x() + cardW - 65f, cardY + 5f, 60f, 22f);
            content.addChild(delBtn);

            cardY += 36f;
        }

        content.setContentHeight(34f + list.size() * 36f + 8f);
    }

    // ── Cosmetics Tab ─────────────────────────────────────────────────────────

    private String activeCosmeticTab = "AURA";

    private void buildCosmeticsCards() {
        float baseX = content.x();
        float startY = content.y() + 4f;
        float areaW = content.width() - 8f;

        // Sub-tabs bar: AURA | WINGS | HATS | CAPE | PARTICLES | EMOTES
        String[] subTabs = {"AURA", "WINGS", "HATS", "CAPE", "PARTICLES", "EMOTES"};
        float subW = 68f;
        float subGap = 4f;
        float barW = subTabs.length * subW + (subTabs.length - 1) * subGap;

        UIComponent subTabBar = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                for (int i = 0; i < subTabs.length; i++) {
                    String tabName = subTabs[i];
                    float tx = x + i * (subW + subGap);
                    boolean isSel = activeCosmeticTab.equals(tabName);
                    boolean hov = ctx.mouseX() >= tx && ctx.mouseX() < tx + subW
                            && ctx.mouseY() >= y && ctx.mouseY() < y + height;

                    Color bg = isSel
                            ? ctx.theme().color("accent.soft")
                            : Color.rgba(18, 22, 32, (int) (140 + (hov ? 40 : 0)));
                    Color border = isSel
                            ? ctx.theme().color("accent.primary")
                            : Color.rgba(255, 255, 255, (int) (20 + (hov ? 30 : 0)));

                    ctx.renderer().roundedRect(draw, tx, y, subW, height, 5f, bg);
                    ctx.renderer().roundedOutline(draw, tx, y, subW, height, 5f, 1f, border);

                    Color textCol = isSel
                            ? ctx.theme().color("accent.primary")
                            : (hov ? ctx.theme().color("text.primary") : ctx.theme().color("text.secondary"));

                    float tw = ctx.renderer().textWidth(tabName);
                    ctx.renderer().text(draw, tabName, tx + (subW - tw) / 2f,
                            y + (height - ctx.renderer().textHeight()) / 2f, textCol);
                }
            }

            @Override
            protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                for (int i = 0; i < subTabs.length; i++) {
                    float tx = x + i * (subW + subGap);
                    if (mx >= tx && mx < tx + subW && my >= y && my < y + height) {
                        activeCosmeticTab = subTabs[i];
                        refresh();
                        return true;
                    }
                }
                return false;
            }
        };
        subTabBar.setBounds(baseX, startY, barW, 22f);
        content.addChild(subTabBar);

        float cardStartY = startY + 28f;

        if ("AURA".equals(activeCosmeticTab)) {
            var auras = dev.akatriggered.g1ax.cosmetics.AuraType.values();
            int cols = (areaW >= 420) ? 3 : 2;
            float cardW = (areaW - (cols - 1) * GRID_GAP) / cols;
            float cardH = 68f;

            for (int i = 0; i < auras.length; i++) {
                var aura = auras[i];
                int col = i % cols;
                int row = i / cols;
                float cx = baseX + col * (cardW + GRID_GAP);
                float cy = cardStartY + row * (cardH + GRID_GAP);

                UIComponent card = new UIComponent() {
                    @Override
                    protected void renderSelf(UIContext ctx, DrawContext draw) {
                        boolean isEquipped = dev.akatriggered.g1ax.cosmetics.AuraEngine.equipped == aura;
                        float h = hover.get();

                        Color cardBg = isEquipped
                                ? Color.rgba(245, 158, 11, (int) (35 + 25 * h))
                                : Color.rgba(18, 22, 32, (int) (140 + 40 * h));

                        Color outlineCol = isEquipped
                                ? Color.hex("#F59E0B")
                                : Color.rgba(255, 255, 255, (int) (20 + 35 * h));

                        ctx.renderer().roundedRect(draw, x, y, width, height, 7f, cardBg);
                        ctx.renderer().roundedOutline(draw, x, y, width, height, 7f, 1f, outlineCol);

                        // Left accent stripe if equipped
                        if (isEquipped) {
                            ctx.renderer().roundedRect(draw, x + 3f, y + 4f, 3f, height - 8f, 1.5f, Color.hex("#F59E0B"));
                        }

                        // Preset Color Icon Orb
                        Color orbCol = new Color(aura.defaultColor);
                        ctx.renderer().circle(draw, x + 20f, y + 24f, 9f, orbCol);

                        // Aura Name
                        Color titleCol = isEquipped ? Color.hex("#F59E0B") : ctx.theme().color("text.primary");
                        ctx.renderer().text(draw, aura.displayName, x + 36f, y + 12f, titleCol);

                        // Subtitle
                        ctx.renderer().text(draw, aura.subtitle, x + 36f, y + 25f, ctx.theme().color("text.secondary"));

                        // Intensity Badge (LOW, MEDIUM, HIGH, VERY HIGH)
                        Color badgeCol = switch (aura.intensity) {
                            case LOW       -> Color.hex("#10B981");
                            case MEDIUM    -> Color.hex("#3B82F6");
                            case HIGH      -> Color.hex("#F59E0B");
                            case VERY_HIGH -> Color.hex("#EF4444");
                        };
                        float badgeW = 60f;
                        float badgeX = x + width - badgeW - 8f;
                        float badgeY = y + height - 22f;
                        ctx.renderer().roundedRect(draw, badgeX, badgeY, badgeW, 15f, 3.5f, badgeCol.fade(0.22f));
                        ctx.renderer().roundedOutline(draw, badgeX, badgeY, badgeW, 15f, 3.5f, 1f, badgeCol.fade(0.5f));
                        float btw = ctx.renderer().textWidth(aura.intensity.label);
                        ctx.renderer().text(draw, aura.intensity.label, badgeX + (badgeW - btw) / 2f, badgeY + 2f, badgeCol);

                        // Equip status text
                        String statusStr = isEquipped ? "✓ EQUIPPED" : "EQUIP";
                        Color statusCol  = isEquipped ? Color.hex("#10B981") : ctx.theme().color("text.secondary");
                        ctx.renderer().text(draw, statusStr, x + 36f, y + 42f, statusCol);
                    }

                    @Override
                    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                        if (dev.akatriggered.g1ax.cosmetics.AuraEngine.equipped == aura) {
                            dev.akatriggered.g1ax.cosmetics.AuraEngine.equipped = null;
                        } else {
                            dev.akatriggered.g1ax.cosmetics.AuraEngine.equipped = aura;
                            // Enable Aura module
                            if (modules != null) {
                                modules.byId("aura").ifPresent(m -> m.setEnabled(true));
                            }
                        }
                        refresh();
                        return true;
                    }
                };
                card.setBounds(cx, cy, cardW, cardH);
                content.addChild(card);
            }

            int rows = (int) Math.ceil((double) auras.length / cols);
            content.setContentHeight(cardStartY + rows * (cardH + GRID_GAP) + 12f - content.y());
        } else {
            // Placeholder notice for upcoming cosmetic tabs
            UIComponent notice = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    ctx.renderer().roundedRect(draw, x, y, width, height, 8f, Color.rgba(18, 22, 32, 140));
                    ctx.renderer().roundedOutline(draw, x, y, width, height, 8f, 1f, Color.rgba(255, 255, 255, 25));
                    String text = activeCosmeticTab + " Cosmetics unlocked via G1ax Client!";
                    float tw = ctx.renderer().textWidth(text);
                    ctx.renderer().text(draw, text, x + (width - tw) / 2f, y + (height - ctx.renderer().textHeight()) / 2f, ctx.theme().color("accent.primary"));
                }
            };
            notice.setBounds(baseX, cardStartY, areaW, 80f);
            content.addChild(notice);
            content.setContentHeight(cardStartY + 90f - content.y());
        }
    }

    // ── Feather-Style Compact Glass Grid Card Builder ──────────────────────────

    private interface Toggleable {
        String cardName();

        String cardDescription();

        boolean isOn();

        void setOn(boolean on);

        float glow(); // 0-1 activation amount

        Color stripeColor(); // category accent color

        Module settingsModule(); // null = no settings
    }

    /**
     * Compact Feather-style glass card with category icon, clean title,
     * vector gear icon, and a translucent status button pill.
     */
    private UIComponent buildGridCard(Toggleable entry, float cx, float cy, float cardW) {
        UIComponent card = new UIComponent() {
            private final AnimatedValue enabledAnim = new AnimatedValue(entry.glow()).spring(280f, 24f);

            @Override
            public void update(UIContext ctx, float dt) {
                enabledAnim.springTo(entry.glow());
                enabledAnim.update(dt);
                super.update(ctx, dt);
            }

            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                float on = enabledAnim.get();
                float hov = hover.get();
                Color accent = entry.stripeColor();

                // 1. Translucent Glass Card Background (45% opacity)
                Color bg = Color.rgba(20, 24, 36, (int) (115 + hov * 35));
                ctx.renderer().roundedRect(draw, x, y, width, height, CARD_RADIUS, bg);

                // Border — subtle glass stroke
                Color border = Color.rgba(255, 255, 255, (int) (22 + on * 55 + hov * 35))
                        .lerp(accent, on * 0.4f);
                ctx.renderer().roundedOutline(draw, x, y, width, height, CARD_RADIUS, 1f, border);

                // 2. Clean Module Title (no dot color)
                ctx.renderer().text(draw, entry.cardName(), x + 12, y + 10,
                        ctx.theme().color("text.primary"));

                // Vector Gear Icon on top right
                Module settings = entry.settingsModule();
                boolean hasSettings = settings != null && !settings.settings().isEmpty();
                if (hasSettings) {
                    Color gearCol = ctx.theme().color("text.secondary").fade(0.6f + hov * 0.4f);
                    drawGearIcon(ctx, draw, x + width - 14f, y + 14f, gearCol);
                }

                // Subtitle / Short Description
                String desc = entry.cardDescription();
                if (desc.length() > 26)
                    desc = desc.substring(0, 24) + "..";
                ctx.renderer().text(draw, desc, x + 12, y + 24,
                        ctx.theme().color("text.secondary").fade(0.65f));

                // 3. Bottom Translucent Status Pill Button (y + 44, h 24)
                float btnY = y + 44;
                float btnH = 24f;

                Color statusBg = entry.isOn()
                        ? Color.hex("#10B981").fade(0.85f + hov * 0.15f) // Emerald Green
                        : Color.rgba(14, 17, 25, 170);
                if (hov > 0.01f && !entry.isOn()) {
                    statusBg = statusBg.lerp(Color.rgba(40, 48, 68, 200), hov);
                }

                ctx.renderer().roundedRect(draw, x + 6, btnY, width - 12, btnH, 5f, statusBg);

                String statusText = entry.isOn() ? "ENABLED" : "DISABLED";
                Color statusTextCol = entry.isOn()
                        ? Color.rgb(255, 255, 255)
                        : ctx.theme().color("text.disabled");

                float stX = x + width / 2f - ctx.renderer().textWidth(statusText) / 2f;
                float stY = btnY + (btnH - ctx.renderer().textHeight()) / 2f;
                ctx.renderer().text(draw, statusText, stX, stY, statusTextCol);
            }

            @Override
            protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                Module settings = entry.settingsModule();
                boolean hasSettings = settings != null && !settings.settings().isEmpty();

                // Top right settings area or right click -> open settings
                boolean topGearArea = hasSettings && mx >= x + width - 24 && my <= y + 26;
                if (button == 1 || topGearArea) {
                    if (hasSettings) {
                        openModule = settings;
                        refresh();
                    }
                } else if (button == 0) {
                    // Click card body / status pill -> toggle ON/OFF
                    entry.setOn(!entry.isOn());
                }
                return true;
            }
        };

        card.setBounds(cx, cy, cardW, GRID_CARD_H);
        content.addChild(card);
        return card;
    }

    // ── Pagination Controls ───────────────────────────────────────────────────

    private void buildPaginationBar(float barY, int totalPages) {
        if (totalPages <= 1)
            return;

        float areaW = content.width() - 8;
        float baseX = content.x();

        // Prev Button (<)
        Button prevBtn = new Button("< Prev", () -> {
            if (currentPage > 0) {
                currentPage--;
                refresh();
            }
        });
        prevBtn.setBounds(baseX, barY, 68, 22);
        if (currentPage == 0) {
            prevBtn.setEnabled(false);
        }
        content.addChild(prevBtn);

        // Next Button (>)
        Button nextBtn = new Button("Next >", () -> {
            if (currentPage < totalPages - 1) {
                currentPage++;
                refresh();
            }
        });
        nextBtn.setBounds(baseX + areaW - 68, barY, 68, 22);
        if (currentPage >= totalPages - 1) {
            nextBtn.setEnabled(false);
        }
        content.addChild(nextBtn);

        // Page Indicator
        final int pg = currentPage;
        final int maxPg = totalPages;
        UIComponent pageIndicator = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                String label = "Page " + (pg + 1) + " of " + maxPg;
                float tw = ctx.renderer().textWidth(label);
                ctx.renderer().text(draw, label, x + (width - tw) / 2f,
                        y + (height - ctx.renderer().textHeight()) / 2f,
                        ctx.theme().color("text.secondary"));
            }
        };
        pageIndicator.setBounds(baseX + 75, barY, areaW - 150, 22);
        content.addChild(pageIndicator);
    }

    // ── Module Grid Cards (Paginated) ─────────────────────────────────────────

    private void buildModuleCards() {
        List<Module> mods = modules.all().stream()
                .filter(m -> matchesSearch(m.displayName(), m.description()))
                .filter(m -> searchQuery.isEmpty()
                        ? (activeCategory == null || m.category() == activeCategory)
                        : true)
                .toList();

        if (mods.isEmpty()) {
            emptyLabel(searchQuery.isEmpty() ? "Nothing here yet." : "No matches for \"" + searchQuery + "\"");
            return;
        }

        int itemsPerPage = 6;
        int totalPages = Math.max(1, (int) Math.ceil((double) mods.size() / itemsPerPage));
        if (currentPage >= totalPages)
            currentPage = totalPages - 1;
        if (currentPage < 0)
            currentPage = 0;

        int startIndex = currentPage * itemsPerPage;
        int endIndex = Math.min(mods.size(), startIndex + itemsPerPage);

        float areaW = content.width() - 8;
        float baseX = content.x();
        float startY = content.y() + 6f; // Top padding so first row isn't clipped

        int cols = (areaW >= 400) ? 3 : 2;
        float cardW = (areaW - (cols - 1) * GRID_GAP) / cols;

        for (int i = startIndex; i < endIndex; i++) {
            int displayIdx = i - startIndex;
            Module mod = mods.get(i);
            final Color accent = categoryColor(mod.category());

            final Toggleable entry = new Toggleable() {
                public String cardName() {
                    return mod.displayName();
                }

                public String cardDescription() {
                    return mod.description();
                }

                public boolean isOn() {
                    return mod.isEnabled();
                }

                public void setOn(boolean on) {
                    mod.setEnabled(on);
                }

                public float glow() {
                    return mod.activation().get();
                }

                public Color stripeColor() {
                    return accent;
                }

                public Module settingsModule() {
                    return mod;
                }
            };

            int col = displayIdx % cols;
            int row = displayIdx / cols;
            float cx = baseX + col * (cardW + GRID_GAP);
            float cy = startY + row * (GRID_CARD_H + GRID_GAP);

            buildGridCard(entry, cx, cy, cardW);
        }

        int visibleRows = (int) Math.ceil((double) (endIndex - startIndex) / cols);
        float cardAreaH = 6f + visibleRows * (GRID_CARD_H + GRID_GAP);

        if (totalPages > 1) {
            buildPaginationBar(content.y() + cardAreaH + 4f, totalPages);
            content.setContentHeight(cardAreaH + 34f);
        } else {
            content.setContentHeight(cardAreaH + 8f);
        }
    }

    // ── Widget Grid Cards (Paginated) ─────────────────────────────────────────

    private void buildWidgetCards() {
        // "Edit Layout" pinned button at the top.
        Button edit = new Button("Edit HUD Layout", () -> gui.openHudEditor(MinecraftClient.getInstance())).accent();
        edit.setBounds(content.x(), content.y() + 4f, content.width() - 8, 24);
        content.addChild(edit);

        List<dev.akatriggered.g1ax.hud.HudWidget> widgets = hud.all().stream()
                .filter(w -> matchesSearch(w.displayName(), ""))
                .toList();

        if (widgets.isEmpty()) {
            emptyLabel("No matches.");
            return;
        }

        int itemsPerPage = 6;
        int totalPages = Math.max(1, (int) Math.ceil((double) widgets.size() / itemsPerPage));
        if (currentPage >= totalPages)
            currentPage = totalPages - 1;
        if (currentPage < 0)
            currentPage = 0;

        int startIndex = currentPage * itemsPerPage;
        int endIndex = Math.min(widgets.size(), startIndex + itemsPerPage);

        float areaW = content.width() - 8;
        float baseX = content.x();
        float startY = content.y() + 34;

        int cols = (areaW >= 400) ? 3 : 2;
        float cardW = (areaW - (cols - 1) * GRID_GAP) / cols;

        for (int i = startIndex; i < endIndex; i++) {
            int displayIdx = i - startIndex;
            var w = widgets.get(i);
            final Toggleable entry = new Toggleable() {
                public String cardName() {
                    return w.displayName();
                }

                public String cardDescription() {
                    return w.isEnabled() ? "Visible on HUD" : "Hidden";
                }

                public boolean isOn() {
                    return w.isEnabled();
                }

                public void setOn(boolean on) {
                    w.setEnabled(on);
                }

                public float glow() {
                    return w.isEnabled() ? 1f : 0f;
                }

                public Color stripeColor() {
                    return Color.hex("#F59E0B");
                }

                public Module settingsModule() {
                    return null;
                }
            };

            int col = displayIdx % cols;
            int row = displayIdx / cols;
            float cx = baseX + col * (cardW + GRID_GAP);
            float cy = startY + row * (GRID_CARD_H + GRID_GAP);

            buildGridCard(entry, cx, cy, cardW);
        }

        int visibleRows = (int) Math.ceil((double) (endIndex - startIndex) / cols);
        float cardAreaH = 34f + visibleRows * (GRID_CARD_H + GRID_GAP);

        if (totalPages > 1) {
            buildPaginationBar(content.y() + cardAreaH + 4f, totalPages);
            content.setContentHeight(cardAreaH + 34f);
        } else {
            content.setContentHeight(cardAreaH + 8f);
        }
    }

    // ── Settings panel ────────────────────────────────────────────────────────

    private void buildSettings() {
        Module mod = openModule;
        float baseX = content.x();
        float areaW = content.width() - 6;
        float rowY = content.y() + 6f;

        // 1. Premium Glass Header Card
        float headerH = 68f;
        UIComponent headerCard = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                ctx.renderer().roundedRect(draw, x, y, width, height, 8f, Color.rgba(20, 24, 36, 140));
                ctx.renderer().roundedOutline(draw, x, y, width, height, 8f, 1f, Color.rgba(255, 255, 255, 30));

                // Back arrow & Module Title
                Color accent = categoryColor(mod.category());
                ctx.renderer().text(draw, "<  " + mod.displayName(), x + 12, y + 10, ctx.theme().color("text.primary"));

                // Category badge
                ctx.renderer().roundedRect(draw, x + width - 82, y + 10, 70, 18, 4f, accent.fade(0.22f));
                ctx.renderer().roundedOutline(draw, x + width - 82, y + 10, 70, 18, 4f, 1f, accent.fade(0.5f));
                ctx.renderer().text(draw, mod.category().displayName().toUpperCase(), x + width - 74, y + 13, accent);

                // Module Description
                String desc = mod.description();
                if (desc.length() > 42)
                    desc = desc.substring(0, 40) + "..";
                ctx.renderer().text(draw, desc, x + 12, y + 32, ctx.theme().color("text.secondary").fade(0.7f));
            }

            @Override
            protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                if (mx >= x && mx <= x + 120 && my >= y && my <= y + 30) {
                    openModule = null;
                    refresh();
                    return true;
                }
                return false;
            }
        };
        headerCard.setBounds(baseX, rowY, areaW, headerH);
        content.addChild(headerCard);
        rowY += headerH + 10f;

        // Toggle Keybind Row
        if (mod.category() != Category.CLIENT) {
            UIComponent keybindCard = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    ctx.renderer().roundedRect(draw, x, y, width, height, 6f, Color.rgba(20, 24, 36, 110));
                    ctx.renderer().roundedOutline(draw, x, y, width, height, 6f, 1f, Color.rgba(255, 255, 255, 20));
                    ctx.renderer().text(draw, "Toggle Keybind", x + 12, y + 8, ctx.theme().color("text.primary"));
                }
            };
            keybindCard.setBounds(baseX, rowY, areaW, 30f);
            content.addChild(keybindCard);

            KeybindButton bindButton = new KeybindButton(mod.keybind());
            bindButton.setBounds(baseX + areaW - 130, rowY + 4f, 120, 22);
            content.addChild(bindButton);
            rowY += 36f;
        }

        // 2. Interactive Signature Draw Canvas (when Crosshair style is CUSTOM_DRAW)
        if (mod instanceof dev.akatriggered.g1ax.module.impl.CrosshairModule crosshair
                && crosshair.getStyle() == dev.akatriggered.g1ax.module.impl.CrosshairModule.Style.CUSTOM_DRAW) {

            float canvasH = 135f;
            UIComponent canvasCard = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    ctx.renderer().roundedRect(draw, x, y, width, height, 8f, Color.rgba(14, 18, 28, 160));
                    ctx.renderer().roundedOutline(draw, x, y, width, height, 8f, 1f,
                            ctx.theme().color("accent.primary").fade(0.4f));
                    ctx.renderer().text(draw, "Custom Signature Canvas (Click Cells to Draw)", x + 12, y + 8,
                            ctx.theme().color("text.primary"));

                    float cellSize = 12f;
                    float gap = 2f;
                    float gridW = 8 * (cellSize + gap) - gap;
                    float gridStartX = x + (width - gridW) / 2f;
                    float gridStartY = y + 24f;

                    for (int r = 0; r < 8; r++) {
                        for (int c = 0; c < 8; c++) {
                            float cx = gridStartX + c * (cellSize + gap);
                            float cy = gridStartY + r * (cellSize + gap);
                            boolean active = crosshair.getPixel(r, c);

                            Color cellBg = active ? ctx.theme().color("accent.primary") : Color.rgba(255, 255, 255, 15);
                            ctx.renderer().roundedRect(draw, cx, cy, cellSize, cellSize, 2f, cellBg);
                            if (active) {
                                ctx.renderer().roundedOutline(draw, cx, cy, cellSize, cellSize, 2f, 1f,
                                        Color.rgb(255, 255, 255));
                            }
                        }
                    }
                }

                @Override
                protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                    float cellSize = 12f;
                    float gap = 2f;
                    float gridW = 8 * (cellSize + gap) - gap;
                    float gridStartX = x + (width - gridW) / 2f;
                    float gridStartY = y + 24f;

                    for (int r = 0; r < 8; r++) {
                        for (int c = 0; c < 8; c++) {
                            float cx = gridStartX + c * (cellSize + gap);
                            float cy = gridStartY + r * (cellSize + gap);
                            if (mx >= cx && mx <= cx + cellSize && my >= cy && my <= cy + cellSize) {
                                crosshair.togglePixel(r, c);
                                return true;
                            }
                        }
                    }
                    return false;
                }
            };
            canvasCard.setBounds(baseX, rowY, areaW, canvasH);
            content.addChild(canvasCard);
            rowY += canvasH + 10f;
        }

        // 3. Settings Cards Rows
        final float ROW_H = 30f;
        final float ROW_GAP = 6f;
        final float ctrlW = 140f;

        for (Setting<?> setting : mod.settings()) {
            if (!setting.isVisible())
                continue;

            // Glass Row Card Container
            UIComponent rowCard = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    ctx.renderer().roundedRect(draw, x, y, width, height, 6f,
                            Color.rgba(20, 24, 36, (int) (110 + hover.get() * 30)));
                    ctx.renderer().roundedOutline(draw, x, y, width, height, 6f, 1f,
                            Color.rgba(255, 255, 255, (int) (20 + hover.get() * 20)));
                    ctx.renderer().text(draw, setting.settingName(), x + 12,
                            y + (height - ctx.renderer().textHeight()) / 2f, ctx.theme().color("text.primary"));
                }
            };
            rowCard.setBounds(baseX, rowY, areaW, ROW_H);
            content.addChild(rowCard);

            float ctrlX = baseX + areaW - ctrlW - 8f;

            if (setting instanceof BoolSetting bool) {
                Switch sw = new Switch(bool::get, bool::set);
                sw.setBounds(baseX + areaW - 36, rowY + (ROW_H - 14) / 2f, 28, 14);
                content.addChild(sw);
            } else if (setting instanceof FloatSetting f) {
                Slider slider = new Slider(f.min(), f.max(), f.step(), "", f::get, f::set);
                slider.setBounds(ctrlX, rowY + 4f, ctrlW, ROW_H - 8f);
                content.addChild(slider);
            } else if (setting instanceof IntSetting i) {
                Slider slider = new Slider(i.min(), i.max(), 1, "",
                        () -> (float) i.get(), v -> i.set(Math.round(v)));
                slider.setBounds(ctrlX, rowY + 4f, ctrlW, ROW_H - 8f);
                content.addChild(slider);
            } else if (setting instanceof EnumSetting<?> e) {
                List<String> names = Arrays.stream(e.options()).map(Enum::name).toList();
                Cycler cycler = new Cycler(names, () -> e.get().name(), name -> setEnum(e, name));
                cycler.setBounds(ctrlX, rowY + 4f, ctrlW, ROW_H - 8f);
                content.addChild(cycler);
            } else if (setting instanceof TextSetting t) {
                TextField field = new TextField("", t::set);
                field.setText(t.get());
                field.setBounds(ctrlX, rowY + 4f, ctrlW, ROW_H - 8f);
                content.addChild(field);
            } else if (setting instanceof KeybindSetting k) {
                KeybindButton kb = new KeybindButton(k);
                kb.setBounds(ctrlX, rowY + 4f, ctrlW, ROW_H - 8f);
                content.addChild(kb);
            } else if (setting instanceof dev.akatriggered.g1ax.module.setting.ColorSetting c) {
                // Compact Hex Code Field + Color Swatches
                TextField hexInput = new TextField("#HEX", text -> {
                    if (text.startsWith("#") && (text.length() == 7 || text.length() == 9)) {
                        try {
                            c.set(Color.hex(text));
                        } catch (Throwable ignored) {
                        }
                    }
                });
                hexInput.setText(String.format("#%06X", (0xFFFFFF & c.get().argb())));
                hexInput.setBounds(baseX + areaW - 62f, rowY + 4f, 55f, ROW_H - 8f);
                content.addChild(hexInput);

                Color[] presets = {
                        Color.rgb(255, 255, 255), Color.hex("#F59E42"), Color.hex("#4CC38A"),
                        Color.hex("#8B5CF6"), Color.hex("#EF4444")
                };
                float sw = 13f;
                float sgap = 3f;
                float sx = baseX + areaW - 130f;
                float sy = rowY + (ROW_H - sw) / 2f;
                for (Color preset : presets) {
                    final Color pc = preset;
                    UIComponent swatch = new UIComponent() {
                        @Override
                        protected void renderSelf(UIContext ctx, DrawContext draw) {
                            ctx.renderer().roundedRect(draw, x, y, width, height, 3f, pc);
                            boolean selected = c.get().argb() == pc.argb();
                            if (selected) {
                                ctx.renderer().roundedOutline(draw, x - 1f, y - 1f,
                                        width + 2, height + 2, 4f, 1f,
                                        ctx.theme().color("accent.primary"));
                            }
                        }

                        @Override
                        protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                            c.set(pc);
                            hexInput.setText(String.format("#%06X", (0xFFFFFF & pc.argb())));
                            return true;
                        }
                    };
                    swatch.setBounds(sx, sy, sw, sw);
                    content.addChild(swatch);
                    sx += sw + sgap;
                }
            }

            rowY += ROW_H + ROW_GAP;
        }

        content.setContentHeight(rowY - content.y() + 12);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void emptyLabel(String message) {
        Label empty = new Label(message).color("text.disabled");
        empty.setBounds(content.x(), content.y() + 8, content.width() - 4, 18);
        content.addChild(empty);
        content.setContentHeight(36);
    }

    private boolean matchesSearch(String name, String description) {
        if (searchQuery.isEmpty())
            return true;
        String q = searchQuery.toLowerCase(Locale.ROOT).trim();
        return name.toLowerCase(Locale.ROOT).contains(q)
                || description.toLowerCase(Locale.ROOT).contains(q);
    }

    private static <E extends Enum<E>> void setEnum(EnumSetting<E> setting, String name) {
        setting.set(Enum.valueOf(setting.get().getDeclaringClass(), name));
    }
}
