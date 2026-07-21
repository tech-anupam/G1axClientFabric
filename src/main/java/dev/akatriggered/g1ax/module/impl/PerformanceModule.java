package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.hook.PerfHooks;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;

/**
 * Performance: the always-on optimization bundle. Groups the cheap,
 * safe-by-default switches (telemetry, tutorial) with the opt-in ones
 * (weather). Heavier tools (particle cap, entity culling, dynamic FPS)
 * stay separate modules with their own tuning.
 */
public final class PerformanceModule extends Module {

    private final BoolSetting telemetry =
            add(new BoolSetting("No telemetry", "Never send Mojang telemetry", true));
    private final BoolSetting tutorial =
            add(new BoolSetting("No tutorial", "Skip tutorial ticking and hints", true));
    private final BoolSetting weather =
            add(new BoolSetting("No weather render", "Skip rain and snow rendering", false));

    public PerformanceModule() {
        super("Performance", "Core optimization switches", Category.UTILITY);
        telemetry.onChange(v -> apply());
        tutorial.onChange(v -> apply());
        weather.onChange(v -> apply());
        setEnabled(true);
        activation().snapTo(1f);
        apply();
    }

    private void apply() {
        boolean on = isEnabled();
        PerfHooks.disableTelemetry = on && telemetry.get();
        PerfHooks.disableTutorial = on && tutorial.get();
        PerfHooks.disableWeatherRender = on && weather.get();
    }

    @Override
    protected void onEnable() {
        apply();
    }

    @Override
    protected void onDisable() {
        PerfHooks.disableTelemetry = false;
        PerfHooks.disableTutorial = false;
        PerfHooks.disableWeatherRender = false;
    }
}
