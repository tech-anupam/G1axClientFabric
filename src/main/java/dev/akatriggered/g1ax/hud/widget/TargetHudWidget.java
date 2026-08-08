package dev.akatriggered.g1ax.hud.widget;

import dev.akatriggered.g1ax.hud.HudWidget;
import dev.akatriggered.g1ax.render.Renderer;
import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * Target HUD widget: displays 3D live entity model preview, target name,
 * health bar, exact HP numbers, distance, and armor stats.
 */
public final class TargetHudWidget extends HudWidget {

    private static final float W = 154f;
    private static final float H = 46f;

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

        boolean isPreview = client.currentScreen instanceof dev.akatriggered.g1ax.hud.HudEditor;
        if (target == null && !isPreview) {
            return; // Don't draw anything when not aiming at an entity!
        }

        // Frosted glass panel
        renderer.roundedRect(draw, x, y, W, H, 8f, theme.color("surface.raised").fade(0.80f));
        renderer.roundedOutline(draw, x, y, W, H, 8f, 1f, theme.color("surface.stroke").fade(0.65f));

        LivingEntity entityToRender = (target != null) ? target : client.player;
        if (entityToRender == null) {
            renderer.text(draw, "Target HUD", x + 12, y + 18, theme.color("text.disabled"));
            return;
        }

        // Left Section: 3D Live Entity Model Box (width ~ 36px)
        try {
            InventoryScreen.drawEntity(draw, (int) (x + 6), (int) (y + 5), (int) (x + 36), (int) (y + 41), 16, 0.0f, 0.0f, 0.0f, entityToRender);
        } catch (Throwable ignored) {
        }

        // Separator between 3D model and stats
        renderer.rect(draw, x + 39f, y + 6f, 1f, H - 12f, theme.color("surface.stroke").fade(0.5f));

        // Right Section: Target Name & Health
        String name = (target != null) ? target.getDisplayName().getString() : "Player (Target)";
        if (name.length() > 14) name = name.substring(0, 12) + "..";
        renderer.text(draw, name, x + 46f, y + 6f, theme.color("text.primary"));

        float health = (target != null) ? target.getHealth() : 20.0f;
        float maxHealth = (target != null) ? target.getMaxHealth() : 20.0f;
        float pct = Math.max(0f, Math.min(1f, health / maxHealth));

        // HP Number Text
        String hpStr = String.format("%.1f HP", health);
        float hpW = renderer.textWidth(hpStr);
        renderer.text(draw, hpStr, x + W - 8f - hpW, y + 6f, theme.color("accent.primary"));

        // Health Bar Track
        float barX = x + 46f;
        float barY = y + 20f;
        float barW = W - 54f;
        float barH = 6f;
        renderer.roundedRect(draw, barX, barY, barW, barH, 3f, theme.color("surface.base"));

        if (pct > 0.01f) {
            Color barColor = pct > 0.5f ? theme.color("state.success")
                    : pct > 0.25f ? theme.color("state.warning") : theme.color("state.danger");
            renderer.roundedRect(draw, barX, barY, barW * pct, barH, 3f, barColor);
        }

        // Stats row: Distance & Armor
        double dist = (target != null && client.player != null)
                ? client.player.distanceTo(target) : 3.4;
        String statsStr = String.format("%.1fm  |  Armor %d", dist, (target != null ? target.getArmor() : 15));
        renderer.text(draw, statsStr, x + 46f, y + 30f, theme.color("text.secondary").fade(0.85f));
    }
}
