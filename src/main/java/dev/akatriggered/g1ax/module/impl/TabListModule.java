package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.VisualHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.IntSetting;

/**
 * Tab-list customisation: hide the entire player list, or surgically
 * remove the header/footer, player heads, or limit the player count.
 */
public final class TabListModule extends Module {

    private final BoolSetting hideTabList =
            add(new BoolSetting("Hide tab list", "Completely hide the player list", false));
    private final BoolSetting hideHeader =
            add(new BoolSetting("Hide header", "Remove the header text above the player list", false));
    private final BoolSetting hideFooter =
            add(new BoolSetting("Hide footer", "Remove the footer text below the player list", false));
    private final BoolSetting hidePlayerHeads =
            add(new BoolSetting("Hide player heads", "Remove face icons from entries", false));
    private final IntSetting maxPlayers =
            add(new IntSetting("Max players", "Limit visible player count (0 = all)", 0, 0, 80));

    public TabListModule() {
        super("Tab List", "Customize or hide the player tab list", Category.HUD);
        hideHeader.visibleWhen(() -> !hideTabList.get());
        hideFooter.visibleWhen(() -> !hideTabList.get());
        hidePlayerHeads.visibleWhen(() -> !hideTabList.get());
        maxPlayers.visibleWhen(() -> !hideTabList.get());

        hideTabList.onChange(v -> apply());
        hideHeader.onChange(v -> apply());
        hideFooter.onChange(v -> apply());
        hidePlayerHeads.onChange(v -> apply());
        maxPlayers.onChange(v -> apply());
    }

    private void apply() {
        boolean on = isEnabled();
        VisualHooks.hideTabList = on && hideTabList.get();
        VisualHooks.hideTabHeader = on && hideHeader.get();
        VisualHooks.hideTabFooter = on && hideFooter.get();
        VisualHooks.hideTabPlayerHeads = on && hidePlayerHeads.get();
        VisualHooks.tabMaxPlayers = on ? maxPlayers.get() : 0;
    }

    @Override
    protected void onEnable() {
        apply();
    }

    @Override
    protected void onDisable() {
        VisualHooks.hideTabList = false;
        VisualHooks.hideTabHeader = false;
        VisualHooks.hideTabFooter = false;
        VisualHooks.hideTabPlayerHeads = false;
        VisualHooks.tabMaxPlayers = 0;
    }
}
