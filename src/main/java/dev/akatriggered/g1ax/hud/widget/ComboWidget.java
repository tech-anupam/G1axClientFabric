package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.gui.DrawContext;

/**
 * Combo Counter HUD widget: tracks consecutive melee hits dealt to entities
 * within a 2.5 second window. Resets when hit by an enemy or timer expires.
 */
public final class ComboWidget extends HudWidget {

    public static int comboHits = 0;
    public static long lastHitTime = 0;

    public ComboWidget() {
        super("combo", "Combo Counter");
        defaultPlacement(Anchor.TOP_LEFT, 10, 130);
    }

    public static void onHitEntity() {
        long now = System.currentTimeMillis();
        if (now - lastHitTime > 2500) {
            comboHits = 1;
        } else {
            comboHits++;
        }
        lastHitTime = now;
    }

    public static void onTakeDamage() {
        comboHits = 0;
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        long now = System.currentTimeMillis();
        if (now - lastHitTime > 2500) {
            comboHits = 0;
        }
        String value = comboHits > 0 ? comboHits + " Hits" : "0 Hits";
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "COMBO", value);
    }
}
