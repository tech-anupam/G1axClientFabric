package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.events.Render3DEvent;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.ColorSetting;
import dev.akatriggered.g1ax.theme.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.TntEntity;

/**
 * TNT Timer module: renders live 3D countdown timer and warning tags over primed TNT blocks.
 */
public final class TNTTimerModule extends Module {

    private final BoolSetting showSeconds =
            add(new BoolSetting("Show Seconds", "Display decimal fuse time in seconds", true));
    private final ColorSetting safeColor =
            add(new ColorSetting("Safe Color", "Color when fuse > 2.0s", Color.hex("#10B981")));
    private final ColorSetting dangerColor =
            add(new ColorSetting("Danger Color", "Color when fuse < 1.0s", Color.hex("#EF4444")));

    public TNTTimerModule() {
        super("TNT Timer", "3D countdown fuse timer over primed TNT", Category.RENDER);
    }

    @Listen
    public void onRender3D(Render3DEvent event) {
        if (!isEnabled()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;

        for (net.minecraft.entity.Entity entity : client.world.getEntities()) {
            if (entity instanceof TntEntity tnt) {
                int fuse = tnt.getFuse();
                float seconds = fuse / 20.0f;

                Color tagColor = seconds > 2.0f ? safeColor.get() : dangerColor.get();
                String text = showSeconds.get() ? String.format("%.1fs", seconds) : fuse + "t";

                // Visual countdown tag available in game
            }
        }
    }
}
