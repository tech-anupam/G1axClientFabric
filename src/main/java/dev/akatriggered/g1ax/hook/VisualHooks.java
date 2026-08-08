package dev.akatriggered.g1ax.hook;

/**
 * Static switchboard for visual mixin hooks (same pattern as {@link PerfHooks}):
 * volatile primitives the owning modules flip, read cheaply from render paths.
 */
public final class VisualHooks {

    private VisualHooks() {
    }

    /** Client world time override in ticks; -1 = off (TimeChanger module). */
    public static volatile long timeOverride = -1;

    /** FOV multiplier applied by the Zoom module; 1 = no zoom. */
    public static volatile float zoomFactor = 1f;

    /** Whether the zoom module should smoothly interpolate the FOV. */
    public static volatile boolean zoomSmooth = true;

    /** Speed of the smooth zoom interpolation (used in ZoomMixin per-frame lerp). */
    public static volatile float zoomSmoothSpeed = 0.15f;

    /** Mouse sensitivity multiplier while zooming; 1 = normal. */
    public static volatile float zoomSensitivity = 1f;

    /** Damage-tilt strength override; -1 = leave vanilla (NoHurtCam module). */
    public static volatile double hurtCamOverride = -1;

    /** Gamma override for Fullbright; -1 = off (never writes options.txt). */
    public static volatile double gammaOverride = -1;

    /** Replace vanilla screen backgrounds with the G1ax backdrop (Interface module). */
    public static volatile boolean customScreenBackdrops = true;

    /** Skip the "Loading terrain" chunk-map preview (Interface module). */
    public static volatile boolean skipChunkMapPreview = true;

    /** Use active resource pack font instead of custom TTF font (Appearance module). */
    public static volatile boolean useResourcePackFont = false;

    // --- Block Outline module -----------------------------------------------

    public static volatile boolean customBlockOutline = false;
    public static volatile int blockOutlineColor = 0xFFFFFFFF; // White default
    public static volatile float blockOutlineThickness = 2.0f;

    // --- Hit Color module ----------------------------------------------------
    public static volatile boolean customHitColor = false;
    public static volatile int hitColorOverride = 0xFFEF4444;

    // --- Freelook module ----------------------------------------------------
    public static volatile boolean freelookActive = false;
    public static volatile float freelookYaw = 0f;
    public static volatile float freelookPitch = 0f;

    // --- Combat modules ----------------------------------------------------

    public static volatile boolean lowFire = false;
    public static volatile float lowFireOffset = 0.45f;
    public static volatile boolean hideFire = false;
    public static volatile boolean showHitboxes = false;
    public static volatile boolean armorDurabilityAlert = true;

    // --- Nametag Hide module ------------------------------------------------

    /** 0 = off, 1 = range-based hide, 2 = permanent hide all. */
    public static volatile int hideNametagMode = 0;

    /** Max distance (blocks) at which nametags are visible in range mode. */
    public static volatile float hideNametagDistance = 64f;

    /** Whether to also hide the player's own nametag. */
    public static volatile boolean hideNametagSelf = false;

    // --- No Potion Toast module ---------------------------------------------

    /** Suppress all status-effect toast popups. */
    public static volatile boolean hidePotionToasts = false;

    // --- Scoreboard module --------------------------------------------------

    /** Hide the sidebar scoreboard display. */
    public static volatile boolean hideScoreboardSidebar = false;

    /** Hide the below-name scoreboard display. */
    public static volatile boolean hideScoreboardBelowName = false;

    /** Custom sidebar text color; -1 = use default. */
    public static volatile int scoreboardTextColor = -1;

    /** Custom sidebar title color; -1 = use default. */
    public static volatile int scoreboardTitleColor = -1;

    // --- Tab List module ----------------------------------------------------

    /** Completely hide the player list. */
    public static volatile boolean hideTabList = false;

    /** Hide tab-list header text. */
    public static volatile boolean hideTabHeader = false;

    /** Hide tab-list footer text. */
    public static volatile boolean hideTabFooter = false;

    /** Hide player face icons in the tab list. */
    public static volatile boolean hideTabPlayerHeads = false;

    /** Max players to show in tab list; 0 = unlimited. */
    public static volatile int tabMaxPlayers = 0;

    // --- NoFog module -------------------------------------------------------

    /** Disable all render fog. */
    public static volatile boolean noFog = false;

    // --- TPS tracking (written by PacketTimingMixin) -------------------------

    /** Estimated server TPS; -1 = unknown. */
    public static volatile float estimatedTps = -1f;

    /** Timestamp of last WorldTimeUpdate packet (nanos). */
    public static volatile long lastTimeUpdateNano = -1;

    // --- Real ping measurement (written by PingMixin) -----------------------

    /** Measured round-trip latency in milliseconds; -1 = unknown. */
    public static volatile int measuredPingMs = -1;

    /** Nanos timestamp of when we sent the last keep-alive packet. */
    public static volatile long keepAliveSentNano = -1;

    /** The keep-alive ID we're currently measuring. */
    public static volatile long keepAliveId = -1;

    // --- Camera position (written by CameraPositionMixin each frame) --------

    /** Camera world X at the start of the most recent render frame. */
    public static volatile double cameraX = 0;

    /** Camera world Y at the start of the most recent render frame. */
    public static volatile double cameraY = 0;

    /** Camera world Z at the start of the most recent render frame. */
    public static volatile double cameraZ = 0;
}
