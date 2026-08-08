package dev.akatriggered.g1ax.cosmetics;

/**
 * Defines all procedural code-based aura presets.
 * Every field is pure math — no resource packs, no textures, no OBJ models.
 *
 * The particle positions are computed from trigonometric functions each tick
 * and spawned as vanilla Minecraft particles so they carry with the player
 * seamlessly across movement, sprinting, jumping, and riding.
 */
public enum AuraType {

    // ── Flame / Fire ─────────────────────────────────────────────────────────
    CRIMSON_FLAMES(
            "Crimson Aura",
            "Crimson Flames",
            "Intertwined fire helixes spiraling from feet to head",
            Intensity.HIGH,
            0xFFCC2200,
            Shape.DUAL_HELIX,
            ParticleStyle.FLAME
    ),
    INFERNO(
            "Inferno Aura",
            "Inferno Burst",
            "Dense fire columns erupting from the ground",
            Intensity.VERY_HIGH,
            0xFFFF6600,
            Shape.COLUMN_BURST,
            ParticleStyle.FLAME
    ),
    PHOENIX(
            "Phoenix Aura",
            "Phoenix Rise",
            "Rising wing-shaped fire streams above the player",
            Intensity.HIGH,
            0xFFFF4400,
            Shape.WING_ARC,
            ParticleStyle.FLAME
    ),

    // ── Dragon / Epic ─────────────────────────────────────────────────────────
    DRAGON_ENERGY(
            "Dragon Aura",
            "Dragon Energy",
            "Crackling dragon-breath energy orbiting the player",
            Intensity.VERY_HIGH,
            0xFFFF8800,
            Shape.ORBIT_FAST,
            ParticleStyle.DRAGON
    ),

    // ── Quantum / Hyper ───────────────────────────────────────────────────────
    TESSERACT(
            "Quantum Tesseract",
            "4D Hypercube Projection",
            "Rotating 4D quantum hypercube geometry projecting around the body",
            Intensity.VERY_HIGH,
            0xFF00FFCC,
            Shape.HYPER_TESSERACT,
            ParticleStyle.SPARKLE
    ),
    BLACK_HOLE(
            "Singularity Void",
            "Accretion Singularity",
            "Swirling gravitational accretion disc orbiting an event horizon core",
            Intensity.VERY_HIGH,
            0xFF8800FF,
            Shape.BLACK_HOLE_ACCRETION,
            ParticleStyle.SOUL
    ),
    CELESTIAL(
            "Celestial Orbit",
            "Planetary System",
            "Solar orbital planes with revolving planetary satellites",
            Intensity.HIGH,
            0xFFFFDD00,
            Shape.CELESTIAL_ORBIT,
            ParticleStyle.SPARKLE
    ),
    CHAKRA_VORTEX(
            "Chakra Vortex",
            "Spiral Energy",
            "7-tier ascending chakra spiral energy vortex",
            Intensity.HIGH,
            0xFF00FF88,
            Shape.VORTEX_CHAKRA,
            ParticleStyle.SPARK
    ),
    CYBER_MATRIX(
            "Cyber Matrix",
            "Digital Rain",
            "Cascading digital matrix energy particles drifting around body",
            Intensity.MEDIUM,
            0xFF00FF44,
            Shape.CYBER_MATRIX,
            ParticleStyle.SPARK
    ),

    // ── Mist / Cloud ─────────────────────────────────────────────────────────
    MIST(
            "Mist Aura",
            "Floating Mist",
            "Soft cloud wisps drifting gently around the body",
            Intensity.LOW,
            0xFFAABBCC,
            Shape.FLOATING_WISPS,
            ParticleStyle.SMOKE
    ),
    SPECTRAL(
            "Spectral Aura",
            "Spectral Wisps",
            "Ghostly pale wisps phasing through the player",
            Intensity.MEDIUM,
            0xFF88AAFF,
            Shape.FLOATING_WISPS,
            ParticleStyle.SMOKE
    ),

    REALISTIC_SHADOW(
            "Human Shadow",
            "Ground Body Silhouette",
            "Realistic dark human silhouette shadow projected on the ground beneath player",
            Intensity.MEDIUM,
            0xFF111115,
            Shape.HUMAN_SHADOW,
            ParticleStyle.SMOKE
    ),

    // ── Shadow / Void ─────────────────────────────────────────────────────────
    SHADOW_VOID(
            "Shadow Aura",
            "Dark Wisps",
            "Dark soul-like wisps spiraling in from the void",
            Intensity.MEDIUM,
            0xFF6600AA,
            Shape.DUAL_HELIX,
            ParticleStyle.SOUL
    ),
    VOID_SPIRAL(
            "Void Aura",
            "Void Spiral",
            "Ominous void energy orbiting in tight rings",
            Intensity.HIGH,
            0xFF4400CC,
            Shape.ORBIT_RINGS,
            ParticleStyle.SOUL
    ),
    NEBULA(
            "Nebula Aura",
            "Nebula Cloud",
            "Deep space cosmic dust swirling in a nebula pattern",
            Intensity.MEDIUM,
            0xFF8800FF,
            Shape.SPIRAL_CLOUD,
            ParticleStyle.SOUL
    ),

    // ── Crystal / Nature ──────────────────────────────────────────────────────
    EMERALD_CRYSTALS(
            "Emerald Aura",
            "Emerald Crystals",
            "Floating crystal shards orbiting in geometric patterns",
            Intensity.MEDIUM,
            0xFF00CC44,
            Shape.ORBIT_RINGS,
            ParticleStyle.SPARKLE
    ),
    TOXIC(
            "Toxic Aura",
            "Toxic Spores",
            "Bubbling poison spores rising and popping around the player",
            Intensity.MEDIUM,
            0xFF44FF00,
            Shape.BUBBLE_RISE,
            ParticleStyle.SPARKLE
    ),

    // ── Water / Ocean ─────────────────────────────────────────────────────────
    OCEAN_WAVES(
            "Ocean Aura",
            "Ocean Waves",
            "Gentle water droplets surging in wave patterns",
            Intensity.LOW,
            0xFF0088FF,
            Shape.WAVE_RING,
            ParticleStyle.DRIP
    ),
    FROST(
            "Frost Aura",
            "Arctic Frost",
            "Ice crystal snowflakes spiraling down around the player",
            Intensity.MEDIUM,
            0xFF88DDFF,
            Shape.SNOWFALL,
            ParticleStyle.SPARKLE
    ),
    ICEBREAKER(
            "Icebreaker Aura",
            "Icebreaker Shards",
            "Explosive ice shards bursting outward from the player",
            Intensity.HIGH,
            0xFF00CCFF,
            Shape.ORBIT_FAST,
            ParticleStyle.SPARKLE
    ),

    // ── Solar / Light ─────────────────────────────────────────────────────────
    SOLAR_FLARE(
            "Solar Aura",
            "Solar Flare",
            "Radiant solar energy flares pulsing from the core",
            Intensity.VERY_HIGH,
            0xFFFFCC00,
            Shape.PULSE_RING,
            ParticleStyle.FLAME
    ),
    ECLIPSE(
            "Eclipse Aura",
            "Eclipse Burst",
            "Dark-light dual-tone corona ring pulsing outward",
            Intensity.MEDIUM,
            0xFFFF8800,
            Shape.PULSE_RING,
            ParticleStyle.SOUL
    ),
    LIGHTNING(
            "Lightning Aura",
            "Storm Charge",
            "Electric sparks crackling in orbital arcs",
            Intensity.VERY_HIGH,
            0xFFFFFF00,
            Shape.ORBIT_FAST,
            ParticleStyle.SPARK
    ),

    // ── Special ───────────────────────────────────────────────────────────────
    RAINBOW(
            "Rainbow Aura",
            "Rainbow Wave",
            "Full spectrum color cycling ring expanding outward",
            Intensity.HIGH,
            0xFFFF0088,
            Shape.WAVE_RING,
            ParticleStyle.SPARKLE
    ),
    BLOOD_MOON(
            "Blood Moon Aura",
            "Blood Moon",
            "Crescent arc of crimson particles arcing over the head",
            Intensity.MEDIUM,
            0xFFCC0033,
            Shape.CRESCENT_ARC,
            ParticleStyle.FLAME
    ),
    STORM(
            "Storm Aura",
            "Thunder Storm",
            "Swirling storm clouds with lightning spark bursts",
            Intensity.VERY_HIGH,
            0xFF8899AA,
            Shape.SPIRAL_CLOUD,
            ParticleStyle.SMOKE
    ),
    CHAOS(
            "Chaos Aura",
            "Chaos Burst",
            "Random explosive multi-color particle eruptions",
            Intensity.VERY_HIGH,
            0xFFFF00FF,
            Shape.RANDOM_BURST,
            ParticleStyle.SPARK
    );

    // ── Enums ─────────────────────────────────────────────────────────────────

    public enum Intensity {
        LOW("LOW"),
        MEDIUM("MEDIUM"),
        HIGH("HIGH"),
        VERY_HIGH("VERY HIGH");

        public final String label;
        Intensity(String label) { this.label = label; }
    }

    public enum Shape {
        DUAL_HELIX,
        ORBIT_RINGS,
        ORBIT_FAST,
        FLOATING_WISPS,
        WAVE_RING,
        PULSE_RING,
        COLUMN_BURST,
        BUBBLE_RISE,
        SNOWFALL,
        WING_ARC,
        CRESCENT_ARC,
        SPIRAL_CLOUD,
        RANDOM_BURST,
        HYPER_TESSERACT,
        BLACK_HOLE_ACCRETION,
        CELESTIAL_ORBIT,
        VORTEX_CHAKRA,
        CYBER_MATRIX,
        HUMAN_SHADOW
    }

    public enum ParticleStyle {
        FLAME,
        SMOKE,
        SOUL,
        SPARKLE,
        DRIP,
        DRAGON,
        SPARK
    }

    // ── Fields ────────────────────────────────────────────────────────────────

    public final String displayName;
    public final String subtitle;
    public final String description;
    public final Intensity intensity;
    public final int defaultColor; // ARGB
    public final Shape shape;
    public final ParticleStyle style;

    AuraType(String displayName, String subtitle, String description,
             Intensity intensity, int defaultColor, Shape shape, ParticleStyle style) {
        this.displayName = displayName;
        this.subtitle = subtitle;
        this.description = description;
        this.intensity = intensity;
        this.defaultColor = defaultColor;
        this.shape = shape;
        this.style = style;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
