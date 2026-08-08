package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.PerfHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;

/**
 * No Weather: suppresses all client-side rain and snow rendering.
 * Improves FPS during storms and keeps visibility clean.
 */
public final class NoWeatherModule extends Module {

    public NoWeatherModule() {
        super("No Weather", "Remove rain and snow visuals", Category.RENDER);
    }

    @Override
    protected void onEnable() {
        PerfHooks.disableWeatherRender = true;
    }

    @Override
    protected void onDisable() {
        PerfHooks.disableWeatherRender = false;
    }
}
