package dev.akatriggered.g1ax;

import dev.akatriggered.g1ax.core.G1ax;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabric client entrypoint for G1ax Client.
 *
 * <p>Deliberately thin: all real work happens inside {@link G1ax#boot()},
 * which is fully crash-guarded. If the kernel fails to boot, the game keeps
 * running as vanilla and the failure is logged.</p>
 */
public final class G1axClient implements ClientModInitializer {

    public static final String MOD_ID   = "g1axclientsidemod";
    public static final String MOD_NAME = "G1ax Client";

    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    @Override
    public void onInitializeClient() {
        try {
            G1ax.boot();
            dev.akatriggered.g1ax.cosmetics.Cosmetic3DRenderer.init();
        } catch (Throwable t) {
            // Never let a client-framework failure take down the game.
            LOGGER.error("[G1ax] Kernel failed to boot — running without G1ax Client.", t);
        }
    }
}
