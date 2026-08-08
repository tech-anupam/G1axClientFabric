package dev.akatriggered.g1ax.core;

import dev.akatriggered.g1ax.theme.Color;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * G1ax Client Central Error Handler & Toast Notification Manager.
 *
 * <p>Intercepts exceptions across all modules, event listeners, and renderers,
 * prevents client crashes, formats clean 3-line console error summaries, and
 * queues smooth on-screen UI toast notifications for the player.</p>
 */
public final class ClientErrorHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger("G1ax/Guard");

    public record ToastNotification(
            String title,
            String message,
            Color accentColor,
            long createdAt
    ) {}

    private static final List<ToastNotification> activeToasts = new CopyOnWriteArrayList<>();

    /**
     * Reports an exception gracefully: logs a clean summary and pushes
     * an on-screen toast notification.
     *
     * @param component Source component name (e.g. "Aura Module", "HudWidget")
     * @param action    Action being performed (e.g. "onTick", "render2D")
     * @param t         Throwable instance caught
     */
    public static void handle(String component, String action, Throwable t) {
        String exType = t.getClass().getSimpleName();
        String message = t.getMessage() != null ? t.getMessage() : "Unexpected exception";

        // Clean console report
        LOGGER.warn("[G1ax Guard] ── Exception caught in {}#{}", component, action);
        LOGGER.warn("[G1ax Guard]   Cause: {} - {}", exType, message);
        LOGGER.warn("[G1ax Guard]   Action: System guarded. Execution safely skipped.");

        // On-screen notification toast
        notify("G1ax Notice • " + component, exType + ": " + message, Color.hex("#EF4444"));
    }

    /** Display a custom UI toast on screen. */
    public static void notify(String title, String message, Color accentColor) {
        activeToasts.add(new ToastNotification(title, message, accentColor, System.currentTimeMillis()));
        // Keep max 4 toasts queued
        while (activeToasts.size() > 4) {
            activeToasts.remove(0);
        }
    }

    /** Returns active toasts to render on screen. */
    public static List<ToastNotification> getActiveToasts() {
        long now = System.currentTimeMillis();
        activeToasts.removeIf(t -> now - t.createdAt() > 3800L); // 3.8s duration
        return new ArrayList<>(activeToasts);
    }
}
