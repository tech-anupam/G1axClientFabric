package dev.akatriggered.g1ax.render;

import net.minecraft.client.texture.NativeImage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * GIF Frame Decoder: Extracts multi-frame sequences from animated GIF streams
 * into NativeImage frames for real-time live animated background playback.
 * Reads the real per-frame delay from GIF metadata instead of guessing.
 */
public final class GifDecoder {

    private static final Logger LOGGER = LoggerFactory.getLogger("G1ax/GifDecoder");

    /** Fallback delay when a frame's metadata is missing or unreadable. */
    private static final int DEFAULT_DELAY_MS = 100;

    public record GifFrame(NativeImage image, int delayMs) {
    }

    public static List<GifFrame> decodeGif(InputStream is) {
        List<GifFrame> frames = new ArrayList<>();
        try (ImageInputStream iis = ImageIO.createImageInputStream(is)) {
            if (iis == null) {
                LOGGER.warn("Could not open GIF stream (createImageInputStream returned null)");
                return frames;
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            if (!readers.hasNext()) {
                LOGGER.warn("No ImageReader available for GIF stream");
                return frames;
            }

            ImageReader reader = readers.next();
            reader.setInput(iis);

            int count = reader.getNumImages(true);
            for (int i = 0; i < count; i++) {
                BufferedImage frameImg;
                try {
                    frameImg = reader.read(i);
                } catch (Throwable t) {
                    LOGGER.warn("Failed to decode GIF frame {}, skipping", i, t);
                    continue;
                }
                if (frameImg == null)
                    continue;

                NativeImage nativeImg = toNativeImage(frameImg);
                int delayMs = readFrameDelayMs(reader, i);
                frames.add(new GifFrame(nativeImg, delayMs));
            }
            reader.dispose();

            if (frames.isEmpty()) {
                LOGGER.warn("GIF decoded with 0 usable frames");
            } else {
                LOGGER.info("Successfully decoded {} animated GIF frames.", frames.size());
            }
        } catch (Throwable t) {
            LOGGER.error("Failed to decode animated GIF frames", t);
        }
        return frames;
    }

    /**
     * Reads the GIF89a Graphic Control Extension's delayTime (in centiseconds,
     * 1/100 sec) for the given frame and converts to milliseconds. Falls back
     * to {@link #DEFAULT_DELAY_MS} if metadata is missing, malformed, or the
     * declared delay is 0/1 centisecond (GIF convention for "render as fast as
     * possible" — most viewers clamp this to avoid a strobing mess).
     */
    private static int readFrameDelayMs(ImageReader reader, int frameIndex) {
        try {
            IIOMetadata metadata = reader.getImageMetadata(frameIndex);
            if (metadata == null)
                return DEFAULT_DELAY_MS;

            Node root = metadata.getAsTree("javax_imageio_gif_image_1.0");
            if (root == null)
                return DEFAULT_DELAY_MS;

            NodeList children = root.getChildNodes();
            for (int i = 0; i < children.getLength(); i++) {
                Node node = children.item(i);
                if ("GraphicControlExtension".equals(node.getNodeName())) {
                    Node delayAttr = node.getAttributes().getNamedItem("delayTime");
                    if (delayAttr != null) {
                        int centis = Integer.parseInt(delayAttr.getNodeValue());
                        return centis <= 1 ? DEFAULT_DELAY_MS : centis * 10;
                    }
                }
            }
        } catch (Throwable t) {
            LOGGER.warn("Could not read frame delay for frame {}, using default {}ms", frameIndex, DEFAULT_DELAY_MS, t);
        }
        return DEFAULT_DELAY_MS;
    }

    private static NativeImage toNativeImage(BufferedImage img) {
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
                nativeImg.setColor(x, y, (a << 24) | (b << 16) | (g << 8) | r);
            }
        }
        return nativeImg;
    }
}