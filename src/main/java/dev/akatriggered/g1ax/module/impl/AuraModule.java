package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.cosmetics.AuraEngine;
import dev.akatriggered.g1ax.cosmetics.AuraType;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.EnumSetting;
import dev.akatriggered.g1ax.module.setting.IntSetting;

/**
 * Aura module — equips a procedural particle aura that permanently follows
 * the player in 3D world space. All effects are pure Java math using vanilla
 * Minecraft particle types; zero resource pack dependencies.
 */
public final class AuraModule extends Module {

    private final EnumSetting<AuraType> aura =
            add(new EnumSetting<>("Aura", "Select your aura preset", AuraType.CRIMSON_FLAMES));

    private final IntSetting density =
            add(new IntSetting("Density", "Particle count multiplier", 3, 1, 5));

    public AuraModule() {
        super("Aura", "Procedural particle aura around the player", Category.RENDER);
        aura.onChange(a -> {
            if (isEnabled()) {
                AuraEngine.equipped = a;
            }
        });
        density.onChange(d -> AuraEngine.densityMultiplier = d);
    }

    @Override
    protected void onEnable() {
        AuraEngine.equipped = aura.get();
        AuraEngine.densityMultiplier = density.get();
    }

    @Override
    protected void onDisable() {
        AuraEngine.equipped = null;
    }
}
