package dev.akatriggered.g1ax.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The G1ax kernel: owns the {@link ServiceRegistry}, boots every subsystem
 * under a crash guard, and exposes the single accessor the rest of the mod
 * uses to reach services.
 *
 * <p>Failure policy: a service that throws during {@code init} is logged,
 * evicted from the registry, and the boot continues. The game must never
 * crash because a G1ax subsystem failed.</p>
 */
public final class G1ax {

    private static final Logger LOGGER = LoggerFactory.getLogger("G1ax");

    private static volatile G1ax instance;

    private final ServiceRegistry registry = new ServiceRegistry();
    private final List<Service> started = new ArrayList<>();

    private G1ax() {
    }

    /** Boot the kernel. Called once from the Fabric entrypoint. */
    public static void boot() {
        if (instance != null) {
            LOGGER.warn("boot() called twice — ignoring.");
            return;
        }
        G1ax kernel = new G1ax();
        instance = kernel;
        kernel.registerServices();
        kernel.initServices();
        Runtime.getRuntime().addShutdownHook(new Thread(kernel::shutdownServices, "g1ax-shutdown"));
        LOGGER.info("G1ax kernel online — {} service(s) running.", kernel.started.size());
    }

    /** The running kernel, or null if boot failed/never happened. */
    public static G1ax get() {
        return instance;
    }

    public ServiceRegistry services() {
        return registry;
    }

    /**
     * Registration point for all subsystems. Order matters: services are
     * initialised top-to-bottom, so lower entries may depend on higher ones.
     */
    private void registerServices() {
        registry.register(dev.akatriggered.g1ax.event.EventBus.class,
                new dev.akatriggered.g1ax.event.EventBus());
        registry.register(dev.akatriggered.g1ax.config.ConfigManager.class,
                new dev.akatriggered.g1ax.config.ConfigManager());
        registry.register(dev.akatriggered.g1ax.theme.ThemeManager.class,
                new dev.akatriggered.g1ax.theme.ThemeManager());
        registry.register(dev.akatriggered.g1ax.anim.AnimationEngine.class,
                new dev.akatriggered.g1ax.anim.AnimationEngine());
        registry.register(dev.akatriggered.g1ax.render.Renderer.class,
                new dev.akatriggered.g1ax.render.Renderer());
        registry.register(dev.akatriggered.g1ax.font.FontManager.class,
                new dev.akatriggered.g1ax.font.FontManager());
        registry.register(dev.akatriggered.g1ax.module.ModuleManager.class,
                new dev.akatriggered.g1ax.module.ModuleManager());
        registry.register(dev.akatriggered.g1ax.hud.HudManager.class,
                new dev.akatriggered.g1ax.hud.HudManager());
        registry.register(dev.akatriggered.g1ax.promo.ModrinthCatalog.class,
                new dev.akatriggered.g1ax.promo.ModrinthCatalog());
        registry.register(dev.akatriggered.g1ax.gui.GuiService.class,
                new dev.akatriggered.g1ax.gui.GuiService());
        registry.register(dev.akatriggered.g1ax.waypoints.WaypointsManager.class,
                new dev.akatriggered.g1ax.waypoints.WaypointsManager());
        registry.register(dev.akatriggered.g1ax.render.AnimatedBackgroundManager.class,
                new dev.akatriggered.g1ax.render.AnimatedBackgroundManager());
        registry.register(dev.akatriggered.g1ax.hook.FabricBridge.class,
                new dev.akatriggered.g1ax.hook.FabricBridge());
        registry.register(dev.akatriggered.g1ax.cosmetics.AuraEngine.class,
                new dev.akatriggered.g1ax.cosmetics.AuraEngine());
    }

    private void initServices() {
        for (Map.Entry<Class<?>, Service> entry : registry.entries()) {
            Service service = entry.getValue();
            try {
                service.init(registry);
                started.add(service);
                LOGGER.info("Service '{}' initialised.", service.name());
            } catch (Throwable t) {
                registry.evict(entry.getKey());
                LOGGER.error("Service '{}' failed to initialise — running without it.", service.name(), t);
            }
        }
    }

    private void shutdownServices() {
        for (int i = started.size() - 1; i >= 0; i--) {
            Service service = started.get(i);
            try {
                service.shutdown();
            } catch (Throwable t) {
                LOGGER.error("Service '{}' failed to shut down cleanly.", service.name(), t);
            }
        }
    }
}
