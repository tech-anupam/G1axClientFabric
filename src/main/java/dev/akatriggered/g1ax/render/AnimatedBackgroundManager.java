package dev.akatriggered.g1ax.render;

import dev.akatriggered.g1ax.core.Service;
import dev.akatriggered.g1ax.core.ServiceRegistry;
import dev.akatriggered.g1ax.theme.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Animated Background Engine: Auto-creates g1ax/backgrounds/ folder, decodes
 * live multi-frame
 * animated GIFs, and renders aspect-fill auto-resizing wallpapers or procedural
 * shaders.
 */
public final class AnimatedBackgroundManager implements Service {

    private static final Logger LOGGER = LoggerFactory.getLogger("G1ax/BG");

    public enum Preset {
        LANTERN_GIF("Cozy"),
        NIGHT_GIF("Nighty"),
        CUSTOM_WALLPAPER("Custom"),
        DEEP_SPACE("Space"),
        NEON_CYBER("Cyber"),
        OCEAN_ABYSS("Ocean"),
        SUNSET_FIRE("Sunset"),
        AURORA("Aurora"),
        MATRIX_RAIN("Matrix"),
        BLOODMOON("Bloodmoon");

        public final String displayName;

        Preset(String displayName) {
            this.displayName = displayName;
        }
    }

    private static final Identifier DYNAMIC_BG_ID = Identifier.of("g1ax", "dynamic_bg");
    private Preset activePreset = Preset.LANTERN_GIF;

    private final Map<Preset, List<NativeImageBackedTexture>> animatedFrames = new HashMap<>();
    private final Map<Preset, List<Integer>> frameDelaysMs = new HashMap<>();
    private final Map<Preset, Long> totalDurationMs = new HashMap<>();
    private final Map<Preset, NativeImageBackedTexture> staticTextures = new HashMap<>();

    private float animationTime = 0f;
    private NativeImageBackedTexture lastRegisteredTexture = null;

    @Override
    public String name() {
        return "animated-background-manager";
    }

    private boolean mediaPreloaded = false;

    @Override
    public void init(ServiceRegistry registry) {
        ensureBackgroundFolderExists();
        // Media assets will be preloaded lazily on the render thread during renderBackground()
        // when RenderSystem (GPU context) and ResourceManager are fully initialized.
    }

    public Preset getPreset() {
        return activePreset;
    }

    public void setPreset(Preset preset) {
        this.activePreset = preset;
        this.animationTime = 0f;
    }

    private void ensureBackgroundFolderExists() {
        MinecraftClient client = MinecraftClient.getInstance();
        File bgFolder = new File(client.runDirectory, "g1ax/backgrounds");
        if (!bgFolder.exists() && !bgFolder.mkdirs()) {
            LOGGER.warn("Failed to create backgrounds folder at {}", bgFolder.getAbsolutePath());
        }

        File readme = new File(bgFolder, "README.txt");
        if (!readme.exists()) {
            try (FileWriter writer = new FileWriter(readme)) {
                writer.write("""
                        =====================================================
                          G1AX CLIENT — CUSTOM BACKGROUND WALLPAPERS & GIFS
                        =====================================================

                        Drop any .png, .jpg, .jpeg, or .gif wallpaper files into
                        this folder:
                        g1ax/backgrounds/

                        G1ax Client will automatically detect and load your custom
                        wallpapers into the main menu background selector!
                        """);
            } catch (Throwable t) {
                LOGGER.warn("Failed to write backgrounds README", t);
            }
        }
    }

    public void preloadMediaAssets() {
        MinecraftClient client = MinecraftClient.getInstance();
        File gameDir = client.runDirectory;
        File bgFolder = new File(gameDir, "g1ax/backgrounds");

        loadMediaPreset(client, Preset.LANTERN_GIF, new File(bgFolder, "lantern.gif"), "backgrounds/lantern.gif",
                "lantern.gif");
        loadMediaPreset(client, Preset.NIGHT_GIF, new File(bgFolder, "night.gif"), "backgrounds/night.gif",
                "night.gif");
        loadMediaPreset(client, Preset.CUSTOM_WALLPAPER, new File(bgFolder, "bg.png"), "backgrounds/bg.png", "bg.png");

        LOGGER.info("Preload complete. Animated presets loaded: {}. Static presets loaded: {}.",
                animatedFrames.keySet(), staticTextures.keySet());
    }

    private void loadMediaPreset(MinecraftClient client, Preset preset, File userFile, String primaryJarPath,
            String fallbackJarPath) {
        if (userFile.exists() && userFile.isFile()) {
            if (loadTextureFromFile(client, preset, userFile)) {
                LOGGER.info("Loaded {} from user file {}", preset, userFile.getAbsolutePath());
                return;
            }
            LOGGER.warn("User file {} exists but failed to load, falling back to jar asset",
                    userFile.getAbsolutePath());
        }
        if (loadTextureFromJar(client, preset, primaryJarPath)) {
            LOGGER.info("Loaded {} from jar asset {}", preset, primaryJarPath);
            return;
        }
        if (loadTextureFromJar(client, preset, fallbackJarPath)) {
            LOGGER.info("Loaded {} from jar asset (fallback path) {}", preset, fallbackJarPath);
            return;
        }
        LOGGER.warn("No asset found for {} (checked user file, primary jar path '{}', fallback jar path '{}'). "
                + "Will render procedural background instead.",
                preset, primaryJarPath, fallbackJarPath);
    }

    private boolean loadTextureFromFile(MinecraftClient client, Preset preset, File file) {
        try (InputStream is = new FileInputStream(file)) {
            return decodeAndStore(preset, is, file.getName().toLowerCase().endsWith(".gif"), "file:" + file.getName());
        } catch (Throwable t) {
            LOGGER.error("Failed to load texture from file {}", file.getAbsolutePath(), t);
            return false;
        }
    }

    private boolean loadTextureFromJar(MinecraftClient client, Preset preset, String assetPath) {
        if (client != null && client.getResourceManager() != null) {
            try {
                Identifier id = Identifier.of("g1axclientsidemod", assetPath);
                var optResource = client.getResourceManager().getResource(id);
                if (optResource.isPresent()) {
                    try (InputStream is = optResource.get().getInputStream()) {
                        if (decodeAndStore(preset, is, assetPath.endsWith(".gif"), "jar:" + assetPath)) {
                            return true;
                        }
                    }
                } else {
                    LOGGER.debug("Resource manager has no resource for {}", id);
                }
            } catch (Throwable t) {
                LOGGER.warn("Resource manager lookup failed for jar path {}", assetPath, t);
            }
        }

        // Direct ClassLoader fallback for dev run or early boot, before resource
        // manager is populated.
        try (InputStream is = AnimatedBackgroundManager.class
                .getResourceAsStream("/assets/g1axclientsidemod/" + assetPath)) {
            if (is != null) {
                return decodeAndStore(preset, is, assetPath.endsWith(".gif"), "classloader:" + assetPath);
            } else {
                LOGGER.debug("ClassLoader fallback found nothing at /assets/g1axclientsidemod/{}", assetPath);
            }
        } catch (Throwable t) {
            LOGGER.warn("ClassLoader fallback failed for jar path {}", assetPath, t);
        }

        return false;
    }

    private boolean decodeAndStore(Preset preset, InputStream is, boolean isGif, String sourceLabel) {
        try {
            if (isGif) {
                List<GifDecoder.GifFrame> gifFrames = GifDecoder.decodeGif(is);
                if (gifFrames.isEmpty()) {
                    LOGGER.warn("GIF decode returned 0 frames for {}", sourceLabel);
                    return false;
                }

                List<NativeImageBackedTexture> textures = new ArrayList<>();
                List<Integer> delays = new ArrayList<>();
                long total = 0;
                for (int i = 0; i < gifFrames.size(); i++) {
                    GifDecoder.GifFrame f = gifFrames.get(i);
                    final int idx = i;
                    textures.add(
                            new NativeImageBackedTexture(() -> "g1ax_gif_" + preset.name() + "_" + idx, f.image()));
                    delays.add(f.delayMs());
                    total += f.delayMs();
                }
                animatedFrames.put(preset, textures);
                frameDelaysMs.put(preset, delays);
                totalDurationMs.put(preset, total);
                return true;
            }

            NativeImage image = readAnyImageFormat(is, sourceLabel);
            if (image == null)
                return false;

            NativeImageBackedTexture texture = new NativeImageBackedTexture(() -> "g1ax_bg_" + preset.name(), image);
            staticTextures.put(preset, texture);
            return true;
        } catch (Throwable t) {
            LOGGER.error("Failed to decode/store asset from {}", sourceLabel, t);
            return false;
        }
    }

    /**
     * Reads a static image. Tries {@link NativeImage#read(InputStream)} first (fast
     * native PNG
     * path used by vanilla), and falls back to a manual ImageIO decode for formats
     * it doesn't
     * support (e.g. JPEG). Buffers the stream so both attempts can read from the
     * start.
     */
    private static NativeImage readAnyImageFormat(InputStream is, String sourceLabel) {
        byte[] bytes;
        try {
            bytes = is.readAllBytes();
        } catch (Throwable t) {
            LOGGER.error("Failed to read image bytes from {}", sourceLabel, t);
            return null;
        }

        try {
            return NativeImage.read(new ByteArrayInputStream(bytes));
        } catch (Throwable t) {
            LOGGER.debug("NativeImage.read failed for {} (likely non-PNG), falling back to ImageIO", sourceLabel, t);
        }

        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img == null) {
                LOGGER.warn("ImageIO could not decode {} — unsupported or corrupt format", sourceLabel);
                return null;
            }

            int w = img.getWidth();
            int h = img.getHeight();
            NativeImage nativeImg = new NativeImage(w, h, false);

            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int argb = img.getRGB(x, y);
                    int a = (argb >> 24) & 0xFF;
                    int r = (argb >> 16) & 0xFF;
                    int g = (argb >> 8) & 0xFF;
                    int b = argb & 0xFF;
                    int abgr = (a << 24) | (b << 16) | (g << 8) | r;
                    nativeImg.setColor(x, y, abgr);
                }
            }
            return nativeImg;
        } catch (Throwable t) {
            LOGGER.error("ImageIO fallback failed for {}", sourceLabel, t);
            return null;
        }
    }

    public boolean renderBackground(DrawContext ctx, int width, int height, float deltaSeconds) {
        animationTime += deltaSeconds;

        // 1. Live Animated GIF Playback (delay-accurate)
        List<NativeImageBackedTexture> gifFrames = animatedFrames.get(activePreset);
        if (gifFrames != null && !gifFrames.isEmpty()) {
            try {
                NativeImageBackedTexture tex = selectGifFrame(activePreset, gifFrames);
                if (tex != null && tex.getImage() != null) {
                    drawAspectFillTexture(ctx, tex, width, height);
                    return true;
                }
            } catch (Throwable t) {
                LOGGER.error("Error rendering GIF animation frame for {}", activePreset.name(), t);
            }
        }

        // 2. Static Texture Wallpaper
        NativeImageBackedTexture tex = staticTextures.get(activePreset);
        if (tex != null && tex.getImage() != null) {
            try {
                drawAspectFillTexture(ctx, tex, width, height);
                return true;
            } catch (Throwable t) {
                LOGGER.error("Error rendering background texture for {}", activePreset.name(), t);
            }
        }

        // 3. Procedural Shader Preset
        renderPresetBackground(ctx, width, height, animationTime, activePreset);
        return true;
    }

    /**
     * Picks the correct GIF frame for the current time using each frame's real
     * delay.
     */
    private NativeImageBackedTexture selectGifFrame(Preset preset, List<NativeImageBackedTexture> gifFrames) {
        List<Integer> delays = frameDelaysMs.get(preset);
        Long total = totalDurationMs.get(preset);
        if (delays == null || total == null || total <= 0) {
            // Shouldn't happen if decodeAndStore populated correctly, but don't crash.
            int idx = (int) ((animationTime * 10f) % gifFrames.size());
            return gifFrames.get(idx);
        }

        long elapsedMs = (long) (animationTime * 1000f) % total;
        long acc = 0;
        for (int i = 0; i < delays.size(); i++) {
            acc += delays.get(i);
            if (elapsedMs < acc) {
                return gifFrames.get(i);
            }
        }
        return gifFrames.get(gifFrames.size() - 1);
    }

    /**
     * Draws texture using Aspect-Fill auto-scaling to fit any window size cleanly
     * without black bars.
     */
    private void drawAspectFillTexture(DrawContext ctx, NativeImageBackedTexture tex, int width, int height) {
        // Only re-register when the texture actually changed (e.g. new GIF frame) —
        // registering the same texture every frame at 60+ fps is wasted GPU work.
        if (tex != lastRegisteredTexture) {
            MinecraftClient.getInstance().getTextureManager().registerTexture(DYNAMIC_BG_ID, tex);
            lastRegisteredTexture = tex;
        }

        int imgW = tex.getImage().getWidth();
        int imgH = tex.getImage().getHeight();

        float imgAspect = (float) imgW / (float) imgH;
        float winAspect = (float) width / (float) height;

        float drawW, drawH;
        float drawX, drawY;

        if (winAspect > imgAspect) {
            drawW = width;
            drawH = width / imgAspect;
            drawX = 0;
            drawY = (height - drawH) / 2f;
        } else {
            drawH = height;
            drawW = height * imgAspect;
            drawX = (width - drawW) / 2f;
            drawY = 0;
        }

        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, DYNAMIC_BG_ID,
                Math.round(drawX), Math.round(drawY),
                0f, 0f,
                Math.round(drawW), Math.round(drawH),
                imgW, imgH, 0xFFFFFFFF);
    }

    private void renderPresetBackground(DrawContext ctx, int width, int height, float time, Preset preset) {
        switch (preset) {
            case NEON_CYBER -> {
                Color base = Color.hsl(268, 0.65f, 0.08f);
                Color baseDeep = Color.hsl(280, 0.75f, 0.14f);
                ctx.fillGradient(0, 0, width, height, base.argb(), baseDeep.argb());
                Color neon = Color.hsl(262, 0.85f, 0.65f);
                for (int i = 0; i < 32; i++) {
                    float py = (height * 0.5f) + (float) Math.sin(time * 1.5 + i * 0.2) * 40f;
                    float px = (i / 32f) * width;
                    ctx.fill((int) px, (int) py, (int) (px + (width / 32f) + 1), (int) (py + 2),
                            neon.fade(0.4f).argb());
                }
            }
            case OCEAN_ABYSS -> {
                Color base = Color.hsl(205, 0.85f, 0.08f);
                Color baseDeep = Color.hsl(198, 0.9f, 0.15f);
                ctx.fillGradient(0, 0, width, height, base.argb(), baseDeep.argb());
                Color cyan = Color.hsl(190, 0.85f, 0.55f);
                for (int i = 0; i < 40; i++) {
                    float px = (float) ((i * 37.1 + time * 12) % width);
                    float py = (float) ((i * 83.7 + time * 18) % height);
                    ctx.fill((int) px, (int) py, (int) (px + 3), (int) (py + 3), cyan.fade(0.35f).argb());
                }
            }
            case SUNSET_FIRE -> {
                Color base = Color.hsl(5, 0.75f, 0.07f);
                Color baseDeep = Color.hsl(15, 0.7f, 0.15f);
                ctx.fillGradient(0, 0, width, height, base.argb(), baseDeep.argb());
                Color amber = Color.hsl(38, 0.9f, 0.55f);
                for (int i = 0; i < 40; i++) {
                    float px = (float) ((i * 43.1 + time * 15) % width);
                    float py = height - (float) ((i * 61.3 + time * 25) % height);
                    ctx.fill((int) px, (int) py, (int) (px + 2), (int) (py + 2), amber.fade(0.45f).argb());
                }
            }
            case AURORA -> {
                Color base = Color.hsl(230, 0.55f, 0.06f);
                Color baseDeep = Color.hsl(190, 0.5f, 0.1f);
                ctx.fillGradient(0, 0, width, height, base.argb(), baseDeep.argb());
                // Two overlapping wave bands in complementary hues, drifting independently.
                Color bandA = Color.hsl(150, 0.75f, 0.55f);
                Color bandB = Color.hsl(275, 0.7f, 0.6f);
                for (int i = 0; i < width; i += 6) {
                    float t = i / (float) width;
                    float yA = height * 0.35f + (float) Math.sin(t * 8f + time * 0.8f) * 50f;
                    float yB = height * 0.55f + (float) Math.cos(t * 6f - time * 0.6f) * 60f;
                    ctx.fill(i, (int) yA, i + 6, (int) yA + 3, bandA.fade(0.28f).argb());
                    ctx.fill(i, (int) yB, i + 6, (int) yB + 3, bandB.fade(0.22f).argb());
                }
            }
            case MATRIX_RAIN -> {
                Color base = Color.hsl(140, 0.9f, 0.03f);
                Color baseDeep = Color.hsl(140, 0.9f, 0.05f);
                ctx.fillGradient(0, 0, width, height, base.argb(), baseDeep.argb());
                Color glyph = Color.hsl(120, 0.9f, 0.55f);
                int columns = Math.max(1, width / 14);
                for (int i = 0; i < columns; i++) {
                    float px = i * 14f;
                    // Each column falls at its own speed/offset via a cheap hash of i.
                    float speed = 60f + (i * 37 % 90);
                    float py = ((time * speed) + (i * 53 % height)) % (height + 40) - 20;
                    Color c = glyph.fade(0.15f + 0.5f * ((i * 17) % 10) / 10f);
                    ctx.fill((int) px, (int) py, (int) px + 2, (int) py + 16, c.argb());
                }
            }
            case BLOODMOON -> {
                Color base = Color.hsl(0, 0.6f, 0.04f);
                Color baseDeep = Color.hsl(355, 0.7f, 0.1f);
                ctx.fillGradient(0, 0, width, height, base.argb(), baseDeep.argb());
                Color ember = Color.hsl(4, 0.85f, 0.45f);
                for (int i = 0; i < 44; i++) {
                    float px = (float) ((i * 61.7 + time * 6) % width);
                    float py = (float) ((i * 91.3 + time * 4) % height);
                    ctx.fill((int) px, (int) py, (int) (px + 2), (int) (py + 2), ember.fade(0.3f).argb());
                }
            }
            default -> {
                Color base = Color.hsl(226, 0.3f, 0.07f);
                Color baseDeep = Color.hsl(226, 0.25f, 0.11f);
                ctx.fillGradient(0, 0, width, height, base.argb(), baseDeep.argb());
                Color star = Color.hsl(239, 0.75f, 0.65f);
                for (int i = 0; i < 48; i++) {
                    float px = (float) ((i * 53.1 + time * 8) % width);
                    float py = (float) ((i * 97.3 + time * 5) % height);
                    ctx.fill((int) px, (int) py, (int) (px + 2), (int) (py + 2), star.fade(0.3f).argb());
                }
            }
        }
    }
}