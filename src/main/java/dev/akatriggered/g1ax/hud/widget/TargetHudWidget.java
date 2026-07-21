package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * Target HUD widget: displays target entity's name, health bar, health percentage,
 * and distance when aiming at a player or mob.
 */
public final class TargetHudWidget extends HudWidget {

    private static final float W = 140;
    private static final float H = 36;

    public TargetHudWidget() {
        super("target-hud", "Target HUD");
        defaultPlacement(Anchor.TOP_LEFT, 10, 160);
        setEnabled(false);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        measured(W, H);

        MinecraftClient client = MinecraftClient.getInstance();
        LivingEntity target = null;
        if (client.crosshairTarget != null && client.crosshairTarget.getType() == HitResult.Type.ENTITY) {
            EntityHitResult hitResult = (EntityHitResult) client.crosshairTarget;
            if (hitResult.getEntity() instanceof LivingEntity living) {
                target = living;
            }
        }

        renderer.roundedRect(draw, x, y, W, H, 6f, theme.color("surface.raised").fade(0.85f));
        renderer.roundedOutline(draw, x, y, W, H, 6f, 1f, theme.color("surface.stroke").fade(0.6f));

        if (target == null) {
            renderer.text(draw, "Target HUD", x + 10, y + 11, theme.color("text.disabled"));
            return;
        }

        String name = target.getDisplayName().getString();
        float health = target.getHealth();
        float maxHealth = target.getMaxHealth();
        float pct = Math.max(0f, Math.min(1f, health / maxHealth));

        // Name
        renderer.text(draw, name, x + 8, y + 6, theme.color("text.primary"));

        // Health numerical readout
        String hpStr = String.format("%.1f/%.0f ❤", health, maxHealth);
        float hpW = renderer.textWidth(hpStr);
        renderer.text(draw, hpStr, x + W - 8 - hpW, y + 6, theme.color("accent.primary"));

        // Health bar track & fill
        float barX = x + 8;
        float barY = y + 22;
        float barW = W - 16;
        float barH = 6;
        renderer.roundedRect(draw, barX, barY, barW, barH, 3f, theme.color("surface.overlay"));
        if (pct > 0.01f) {
            Color barColor = pct > 0.5f ? theme.color("accent.primary")
                    : pct > 0.25f ? Color.hex("#F59E42") : Color.hex("#E5665C");
            renderer.roundedRect(draw, barX, barY, barW * pct, barH, 3f, barColor);
        }
    }
}
