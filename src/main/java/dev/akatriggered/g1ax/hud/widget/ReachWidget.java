package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.hit.HitResult;

/**
 * Reach display: distance to the entity you last hit, shown for a short
 * hold so it's readable after the swing.
 */
public final class ReachWidget extends HudWidget {

    private double lastReach;
    private long lastHitTime;
    private boolean wasAttacking;

    public ReachWidget() {
        super("reach", "Reach Display");
        defaultPlacement(Anchor.BOTTOM_RIGHT, 10, 58);
        setEnabled(false);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        boolean attacking = client.options.attackKey.isPressed();
        if (attacking && !wasAttacking
                && client.crosshairTarget != null
                && client.crosshairTarget.getType() == HitResult.Type.ENTITY
                && client.player != null) {
            lastReach = client.crosshairTarget.getPos().distanceTo(client.player.getEyePos());
            lastHitTime = System.currentTimeMillis();
        }
        wasAttacking = attacking;

        boolean fresh = System.currentTimeMillis() - lastHitTime < 3000;
        String value = fresh ? String.format("%.2fm", lastReach) : "-";
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "REACH", value);
    }
}
