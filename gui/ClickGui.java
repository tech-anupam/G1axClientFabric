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
import dev.akatriggered.g1ax.promo.ModrinthCatalog;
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
import net.minecraft.util.Util;

import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * The G1ax menu: one compact floating window with three tabs.
 *
 * <ul>
 *   <li><b>Mods</b> — category rail + module cards + settings pane.</li>
 *   <li><b>Widgets</b> — the SAME card layout for HUD widgets, plus an
 *   "Edit Layout" button that opens the drag editor.</li>
 *   <li><b>G1axMods</b> — the author's Modrinth catalogue, fetched live,
 *   each card opening the project page in the browser.</li>
 * </ul>
 */
public final class ClickGui extends UIRoot {

    private final ModuleManager modules;
    private final dev.akatriggered.g1ax.hud.HudManager hud;
    private final ModrinthCatalog catalog;
    private final GuiService gui;
    private final AnimatedValue entrance = new AnimatedValue(0f);

    private String activeTab;
    private Category activeCategory; // null = All (Mods tab)
    private Module openModule;
    private String searchQuery = "";

    private ScrollView content;

    // Window geometry, computed in rebuild.
    private float winX;
    private float winY;
    private float winW;
    private float winH;

    private static final float RAIL_W = 104;
    private static final float HEADER_H = 46;
    private static final float CARD_H = 40;

    public ClickGui(Renderer renderer, ThemeManager themes, AnimationEngine animations,
                    ModuleManager modules, dev.akatriggered.g1ax.hud.HudManager hud,
                    ModrinthCatalog catalog, GuiService gui, String initialTab) {
        super("G1ax Menu", renderer, themes, animations);
        this.modules = modules;
        this.hud = hud;
        this.catalog = catalog;
        this.gui = gui;
        this.activeTab = initialTab;
        entrance.animateTo(1f, 0.28f, Easing.CUBIC_OUT);
    }

    @Override
    public void close() {
        gui.saveNow();
        super.close();
    }

    private boolean hasRail() {
        return TabBar.TAB_MODS.equals(activeTab);
    }

    @Override
    protected void renderBackdrop(UIContext ctx, DrawContext draw) {
        entrance.update(lastDt);
        float in = entrance.get();
        // Dim wash over the (already blurred) game.
        ctx.renderer().rect(draw, 0, 0, width, height,
                ctx.theme().color("surface.base").fade(0.45f * in));

        // Window chrome behind the components.
        ctx.renderer().shadow(draw, winX, winY + 4, winW, winH, 10f, 14,
                ctx.theme().color("shadow").fade(in));
        ctx.renderer().roundedRect(draw, winX, winY, winW, winH, 10f,
                ctx.theme().color("surface.raised").fade(0.97f * in));
        ctx.renderer().roundedOutline(draw, winX, winY, winW, winH, 10f, 1f,
                ctx.theme().color("surface.stroke").fade(in));
        // Header separator; rail separator only on the Mods tab.
        ctx.renderer().rect(draw, winX + 1, winY + HEADER_H, winW - 2, 1,
                ctx.theme().color("surface.stroke").fade(0.7f * in));
        if (hasRail()) {
            ctx.renderer().rect(draw, winX + RAIL_W, winY + HEADER_H + 1, 1, winH - HEADER_H - 2,
                    ctx.theme().color("surface.stroke").fade(0.5f * in));
        }
    }

    @Override
    protected void rebuild(int width, int height) {
        root().clearChildren();

        // Compact floating window — content, not takeover.
        winW = Math.min(560, width - 80);
        winH = Math.min(360, height - 70);
        winX = (width - winW) / 2f;
        winY = (height - winH) / 2f;

        // --- header ------------------------------------------------------
        UIComponent brand = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                float bw = ctx.renderer().title(draw, "G1AX", x, y + 4, 12f,
                        ctx.theme().color("text.primary"));
                ctx.renderer().title(draw, "CLIENT", x + bw + 5, y + 8, 7f,
                        ctx.theme().color("accent.primary"));
            }
        };
        brand.setBounds(winX + 16, winY + 13, 100, 20);
        root().addChild(brand);

        TabBar tabs = new TabBar(activeTab, tab -> {
            activeTab = tab;
            openModule = null;
            searchQuery = "";
            rebuild(ClickGui.this.width, ClickGui.this.height);
        });
        // Between brand and search; centered in the remaining space.
        tabs.setBounds(winX + (winW - TabBar.W) / 2f + 10, winY + (HEADER_H - TabBar.H) / 2f,
                TabBar.W, TabBar.H);
        root().addChild(tabs);

        if (!TabBar.TAB_G1AXMODS.equals(activeTab)) {
            TextField search = new TextField("Search...", q -> {
                searchQuery = q;
                openModule = null;
                refresh();
            });
            search.setBounds(winX + winW - 126, winY + (HEADER_H - 22) / 2f, 110, 22);
            search.setText(searchQuery);
            root().addChild(search);
        }

        // --- rail (Mods tab only) ---------------------------------------
        if (hasRail()) {
            buildRail();
        }

        // --- content ----------------------------------------------------
        float contentX = hasRail() ? winX + RAIL_W + 12 : winX + 14;
        content = new ScrollView();
        content.setBounds(contentX, winY + HEADER_H + 12,
                winX + winW - contentX - 12, winH - HEADER_H - 24);
        root().addChild(content);
        refresh();
    }

    private void buildRail() {
        float itemY = winY + HEADER_H + 12;
        for (int i = -1; i < Category.values().length; i++) {
            final Category cat = i < 0 ? null : Category.values()[i];
            if (cat == Category.HUD) {
                continue; // widgets live in their own tab now
            }
            final String label = cat == null ? "All" : cat.displayName();
            UIComponent item = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    boolean isActive = activeCategory == cat && searchQuery.isEmpty();
                    if (isActive) {
                        ctx.renderer().roundedRect(draw, x, y, width, height, 5f,
                                ctx.theme().color("accent.soft"));
                    } else if (hover.get() > 0.01f) {
                        ctx.renderer().roundedRect(draw, x, y, width, height, 5f,
                                ctx.theme().color("surface.overlay").fade(hover.get()));
                    }
                    Color text = isActive ? ctx.theme().color("accent.primary")
                            : ctx.theme().color("text.secondary")
                            .lerp(ctx.theme().color("text.primary"), hover.get());
                    ctx.renderer().text(draw, label, x + 10,
                            y + (height - ctx.renderer().textHeight()) / 2f, text);
                }

                @Override
                protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                    activeCategory = cat;
                    openModule = null;
                    searchQuery = "";
                    rebuild(ClickGui.this.width, ClickGui.this.height);
                    return true;
                }
            };
            item.setBounds(winX + 10, itemY, RAIL_W - 20, 22);
            root().addChild(item);
            itemY += 25;
        }
    }

    private void refresh() {
        if (content == null) {
            return; // rebuild() not finished yet
        }
        content.clearChildren();
        if (openModule != null) {
            buildSettings();
        } else if (TabBar.TAB_WIDGETS.equals(activeTab)) {
            buildWidgetCards();
        } else if (TabBar.TAB_G1AXMODS.equals(activeTab)) {
            buildCatalog();
        } else {
            buildModuleCards();
        }
    }

    // --- shared card builder ---------------------------------------------

    private interface Toggleable {
        String cardName();

        String cardDescription();

        boolean isOn();

        void setOn(boolean on);

        float glow();

        Module settingsModule(); // null = no settings
    }

    private void buildCardGrid(List<Toggleable> shown, float startY) {
        float areaW = content.width() - 6;
        int cols = areaW > 330 ? 2 : 1;
        float gap = 8;
        float cardW = (areaW - gap * (cols - 1)) / cols;
        float baseX = content.x();

        for (int i = 0; i < shown.size(); i++) {
            final Toggleable entry = shown.get(i);
            float cx = baseX + (i % cols) * (cardW + gap);
            float cy = startY + (float) (i / cols) * (CARD_H + gap);

            UIComponent card = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    float on = entry.glow();
                    Color bg = ctx.theme().color("surface.overlay").fade(0.55f)
                            .lerp(ctx.theme().color("surface.overlay"), hover.get());
                    ctx.renderer().roundedRect(draw, x, y, width, height, 6f, bg);
                    ctx.renderer().roundedOutline(draw, x, y, width, height, 6f, 1f,
                            ctx.theme().color("surface.stroke").fade(0.8f)
                                    .lerp(ctx.theme().color("accent.primary"), on));
                    ctx.renderer().text(draw, entry.cardName(), x + 11, y + 8,
                            ctx.theme().color("text.primary"));
                    ctx.renderer().text(draw, entry.cardDescription(), x + 11, y + 21,
                            ctx.theme().color("text.secondary").fade(0.75f));
                    if (entry.settingsModule() != null && !entry.settingsModule().settings().isEmpty()) {
                        Color dot = ctx.theme().color("text.disabled")
                                .lerp(ctx.theme().color("accent.primary"), hover.get());
                        float dy = y + height / 2f - 1;
                        for (int d = 0; d < 3; d++) {
                            ctx.renderer().rect(draw, x + width - 52 + d * 5, dy, 2, 2, dot);
                        }
                    }
                }

                @Override
                protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                    Module settings = entry.settingsModule();
                    boolean hasSettings = settings != null && !settings.settings().isEmpty();
                    boolean inSettings = hasSettings && mx > x + width - 62 && mx < x + width - 40;
                    if ((button == 1 || inSettings) && hasSettings) {
                        openModule = settings;
                        refresh();
                    } else if (button == 0) {
                        entry.setOn(!entry.isOn());
                    }
                    return true;
                }
            };
            card.setBounds(cx, cy, cardW, CARD_H);
            content.addChild(card);

            Switch toggle = new Switch(entry::isOn, entry::setOn);
            toggle.setBounds(cx + cardW - 36, cy + (CARD_H - 14) / 2f, 28, 14);
            content.addChild(toggle);
        }
        int rows = (shown.size() + cols - 1) / cols;
        content.setContentHeight(startY - content.y() + rows * (CARD_H + gap));
    }

    private void emptyLabel(String message) {
        Label empty = new Label(message).color("text.disabled");
        empty.setBounds(content.x(), content.y() + 6, content.width() - 6, 18);
        content.addChild(empty);
        content.setContentHeight(36);
    }

    // --- Mods tab --------------------------------------------------------

    private void buildModuleCards() {
        List<Module> mods = modules.all().stream()
                .filter(m -> m.category() != Category.HUD)
                .filter(m -> matchesSearch(m.displayName(), m.description()))
                .filter(m -> searchQuery.isEmpty()
                        ? (activeCategory == null || m.category() == activeCategory) : true)
                .toList();
        if (mods.isEmpty()) {
            emptyLabel(searchQuery.isEmpty() ? "Nothing here yet." : "No matches.");
            return;
        }
        buildCardGrid(mods.stream().<Toggleable>map(m -> new Toggleable() {
            public String cardName() {
                return m.displayName();
            }

            public String cardDescription() {
                return m.description();
            }

            public boolean isOn() {
                return m.isEnabled();
            }

            public void setOn(boolean on) {
                m.setEnabled(on);
            }

            public float glow() {
                return m.activation().get();
            }

            public Module settingsModule() {
                return m;
            }
        }).toList(), content.y());
    }

    // --- Widgets tab -----------------------------------------------------

    private void buildWidgetCards() {
        // "Edit Layout" action card pinned at the top.
        Button edit = new Button("Edit Layout", () ->
                gui.openHudEditor(MinecraftClient.getInstance())).accent();
        edit.setBounds(content.x(), content.y(), content.width() - 6, 24);
        content.addChild(edit);

        List<dev.akatriggered.g1ax.hud.HudWidget> widgets = hud.all().stream()
                .filter(w -> matchesSearch(w.displayName(), ""))
                .toList();
        if (widgets.isEmpty()) {
            emptyLabel("No matches.");
            return;
        }
        buildCardGrid(widgets.stream().<Toggleable>map(w -> new Toggleable() {
            public String cardName() {
                return w.displayName();
            }

            public String cardDescription() {
                return w.isEnabled() ? "Visible on your HUD" : "Hidden";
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

            public Module settingsModule() {
                return null;
            }
        }).toList(), content.y() + 32);
    }

    // --- G1axMods tab ----------------------------------------------------

    private void buildCatalog() {
        Label header = new Label("More mods by tech.anupam - click to open on Modrinth")
                .color("text.secondary");
        header.setBounds(content.x(), content.y(), content.width() - 6, 16);
        content.addChild(header);

        List<ModrinthCatalog.Project> projects = catalog.projects();
        if (projects == null) {
            emptyLabel(catalog.hasFailed() ? "Could not reach Modrinth." : "Loading catalogue...");
            return;
        }

        float areaW = content.width() - 6;
        float rowH = 44;
        float gap = 8;
        float baseX = content.x();
        float rowY = content.y() + 22;

        for (ModrinthCatalog.Project project : projects) {
            final ModrinthCatalog.Project p = project;
            UIComponent card = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    Color bg = ctx.theme().color("surface.overlay").fade(0.55f)
                            .lerp(ctx.theme().color("surface.overlay"), hover.get());
                    ctx.renderer().roundedRect(draw, x, y, width, height, 6f, bg);
                    ctx.renderer().roundedOutline(draw, x, y, width, height, 6f, 1f,
                            ctx.theme().color("surface.stroke").fade(0.8f)
                                    .lerp(ctx.theme().color("accent.primary"), 0.6f * hover.get()));
                    ctx.renderer().text(draw, p.title(), x + 11, y + 8,
                            ctx.theme().color("text.primary"));
                    // Trimmed description, single line.
                    String desc = p.description();
                    while (ctx.renderer().textWidth(desc) > width - 90 && desc.length() > 4) {
                        desc = desc.substring(0, desc.length() - 4) + "...";
                    }
                    ctx.renderer().text(draw, desc, x + 11, y + 24,
                            ctx.theme().color("text.secondary").fade(0.75f));
                    // Downloads badge.
                    String dl = formatDownloads(p.downloads());
                    float dw = ctx.renderer().textWidth(dl);
                    ctx.renderer().text(draw, dl, x + width - dw - 12, y + 8,
                            ctx.theme().color("accent.primary"));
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
            card.setBounds(baseX, rowY, areaW, rowH);
            content.addChild(card);
            rowY += rowH + gap;
        }
        content.setContentHeight(22 + projects.size() * (rowH + gap));
    }

    private static String formatDownloads(int downloads) {
        if (downloads >= 1000) {
            return String.format("%.1fk", downloads / 1000f);
        }
        return String.valueOf(downloads);
    }

    private boolean matchesSearch(String name, String description) {
        if (searchQuery.isEmpty()) {
            return true;
        }
        String q = searchQuery.toLowerCase(Locale.ROOT).trim();
        return name.toLowerCase(Locale.ROOT).contains(q)
                || description.toLowerCase(Locale.ROOT).contains(q);
    }

    // --- settings pane ---------------------------------------------------

    private void buildSettings() {
        Module mod = openModule;
        float baseX = content.x();
        float areaW = content.width() - 6;
        float rowY = content.y();

        UIComponent back = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                Color c = ctx.theme().color("text.secondary")
                        .lerp(ctx.theme().color("accent.primary"), hover.get());
                ctx.renderer().text(draw, "<  " + mod.displayName(), x, y + 3, c);
            }

            @Override
            protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                openModule = null;
                refresh();
                return true;
            }
        };
        back.setBounds(baseX, rowY, 180, 18);
        content.addChild(back);
        rowY += 28;

        // Toggle keybind — every module has one.
        Label bindLabel = new Label("Toggle Bind");
        bindLabel.setBounds(baseX, rowY, areaW / 2f, 20);
        content.addChild(bindLabel);
        KeybindButton bindButton = new KeybindButton(mod.keybind());
        bindButton.setBounds(baseX + areaW - 150, rowY, 150, 20);
        content.addChild(bindButton);
        rowY += 28;

        for (Setting<?> setting : mod.settings()) {
            if (!setting.isVisible()) {
                continue;
            }
            Label label = new Label(setting.settingName());
            label.setBounds(baseX, rowY, areaW / 2f, 20);
            content.addChild(label);

            float ctrlW = 150;
            float ctrlX = baseX + areaW - ctrlW;
            if (setting instanceof BoolSetting bool) {
                Switch sw = new Switch(bool::get, bool::set);
                sw.setBounds(baseX + areaW - 32, rowY + 3, 28, 14);
                content.addChild(sw);
            } else if (setting instanceof FloatSetting f) {
                Slider slider = new Slider(f.min(), f.max(), f.step(), "", f::get, f::set);
                slider.setBounds(ctrlX, rowY, ctrlW, 20);
                content.addChild(slider);
            } else if (setting instanceof IntSetting i) {
                Slider slider = new Slider(i.min(), i.max(), 1, "",
                        () -> (float) i.get(), v -> i.set(Math.round(v)));
                slider.setBounds(ctrlX, rowY, ctrlW, 20);
                content.addChild(slider);
            } else if (setting instanceof EnumSetting<?> e) {
                List<String> names = Arrays.stream(e.options()).map(Enum::name).toList();
                Cycler cycler = new Cycler(names, () -> e.get().name(), name -> setEnum(e, name));
                cycler.setBounds(ctrlX, rowY, ctrlW, 20);
                content.addChild(cycler);
            } else if (setting instanceof TextSetting t) {
                TextField field = new TextField("", t::set);
                field.setText(t.get());
                field.setBounds(ctrlX, rowY, ctrlW, 20);
                content.addChild(field);
            } else if (setting instanceof KeybindSetting k) {
                KeybindButton kb = new KeybindButton(k);
                kb.setBounds(ctrlX, rowY, ctrlW, 20);
                content.addChild(kb);
            } else if (setting instanceof dev.akatriggered.g1ax.module.setting.ColorSetting c) {
                // Preset swatch row: click a swatch to pick that color.
                Color[] presets = {
                        Color.rgb(255, 255, 255), Color.hex("#F59E42"), Color.hex("#4CC38A"),
                        Color.hex("#5CA8E5"), Color.hex("#E5665C"), Color.hex("#B48AE5"),
                };
                float sw = 18;
                float sx = ctrlX + ctrlW - presets.length * (sw + 4) + 4;
                for (Color preset : presets) {
                    final Color pc = preset;
                    UIComponent swatch = new UIComponent() {
                        @Override
                        protected void renderSelf(UIContext ctx, DrawContext draw) {
                            ctx.renderer().roundedRect(draw, x, y, width, height, 4f, pc);
                            boolean selected = c.get().argb() == pc.argb();
                            if (selected || hover.get() > 0.01f) {
                                ctx.renderer().roundedOutline(draw, x - 1.5f, y - 1.5f,
                                        width + 3, height + 3, 5f, 1.2f,
                                        selected ? ctx.theme().color("accent.primary")
                                                : ctx.theme().color("text.secondary").fade(hover.get()));
                            }
                        }

                        @Override
                        protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                            c.set(pc);
                            return true;
                        }
                    };
                    swatch.setBounds(sx, rowY + 1, sw, sw);
                    content.addChild(swatch);
                    sx += sw + 4;
                }
            }
            rowY += 28;
        }
        content.setContentHeight(56 + mod.settings().size() * 28);
    }

    private static <E extends Enum<E>> void setEnum(EnumSetting<E> setting, String name) {
        setting.set(Enum.valueOf(setting.get().getDeclaringClass(), name));
    }
}
