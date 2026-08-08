package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.event.EventBus;
import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.events.MouseEvent;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.IntSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * Custom Particles module: custom particle density multiplier, critical hit particles,
 * and sharpness star bursts.
 */
public final class ParticleCustomizerModule extends Module {

    private final IntSetting multiplier =
            add(new IntSetting("Multiplier", "Particle count multiplier", 2, 1, 5));
    private final BoolSetting alwaysCrit =
            add(new BoolSetting("Always Crit", "Spawn critical hit sparks on attack", true));
    private final BoolSetting alwaysSharp =
            add(new BoolSetting("Always Sharpness", "Spawn magic sharpness stars on attack", true));

    public ParticleCustomizerModule() {
        super("Particle Customizer", "Customize hit particles & multipliers", Category.RENDER);
    }

    @Listen
    public void onMouse(MouseEvent event) {
        if (!isEnabled() || event.button() != 0 || event.action() != MouseEvent.Action.PRESS) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        if (client.crosshairTarget != null && client.crosshairTarget.getType() == HitResult.Type.ENTITY) {
            Entity target = ((EntityHitResult) client.crosshairTarget).getEntity();
            if (target == null) return;

            int count = multiplier.get();
            double x = target.getX();
            double y = target.getBodyY(0.5);
            double z = target.getZ();

            for (int i = 0; i < count; i++) {
                if (alwaysCrit.get()) {
                    client.particleManager.addParticle(
                            ParticleTypes.CRIT,
                            x + (Math.random() - 0.5) * 0.5,
                            y + (Math.random() - 0.5) * 0.5,
                            z + (Math.random() - 0.5) * 0.5,
                            (Math.random() - 0.5) * 0.4,
                            0.1 + Math.random() * 0.2,
                            (Math.random() - 0.5) * 0.4
                    );
                }
                if (alwaysSharp.get()) {
                    client.particleManager.addParticle(
                            ParticleTypes.ENCHANTED_HIT,
                            x + (Math.random() - 0.5) * 0.5,
                            y + (Math.random() - 0.5) * 0.5,
                            z + (Math.random() - 0.5) * 0.5,
                            (Math.random() - 0.5) * 0.4,
                            0.1 + Math.random() * 0.2,
                            (Math.random() - 0.5) * 0.4
                    );
                }
            }
        }
    }
}
