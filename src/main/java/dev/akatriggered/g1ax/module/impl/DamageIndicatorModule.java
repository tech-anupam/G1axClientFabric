package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.events.Render2DEvent;
import dev.akatriggered.g1ax.event.events.TickEvent;
import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.ColorSetting;
import dev.akatriggered.g1ax.module.setting.FloatSetting;
import dev.akatriggered.g1ax.module.setting.IntSetting;
import dev.akatriggered.g1ax.theme.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Damage Indicators: smooth, Feather-style HUD damage direction arrows pointing
 * toward the relative direction from which the player took damage.
 *
 * <p>Listens for client player damage state transitions (hurtTime 0 -> >0),
 * calculates relative angle to attacker or damage source, and renders smooth
 * 2D rotated chevrons with zero blocky artifacts.</p>
 */
public final class DamageIndicatorModule extends Module {

    public static volatile DamageIndicatorModule INSTANCE;

    public record DamageMark(float relativeYaw, long timestamp) {}

    private final ColorSetting arrowColor =
            add(new ColorSetting("Arrow Color", "Directional arrow color", Color.hex("#EF4444")));
    private final FloatSetting scale =
            add(new FloatSetting("Size", "Indicator size multiplier", 1.0f, 0.5f, 2.5f, 0.1f));
    private final IntSetting duration =
            add(new IntSetting("Duration", "Indicator duration in seconds", 2, 1, 5));
    private final BoolSetting doubleChevron =
            add(new BoolSetting("Double Chevron", "Show twin chevron arrows (Feather style)", true));

    private final List<DamageMark> marks = new ArrayList<>();
    private boolean wasHurtLastTick = false;

    public DamageIndicatorModule() {
        super("Damage Indicators", "Directional arrow showing where damage came from", Category.HUD);
        INSTANCE = this;
    }

    @Listen
    public void onTick(TickEvent event) {
        if (!isEnabled()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            wasHurtLastTick = false;
            return;
        }

        PlayerEntity player = client.player;
        boolean isHurtNow = player.hurtTime > 0;

        // Detect new damage event transition (hurtTime flipped from 0 to >0)
        if (isHurtNow && !wasHurtLastTick) {
            LivingEntity attacker = player.getAttacker();
            if (attacker == null) {
                attacker = player.getPrimeAdversary();
            }

            if (attacker != null) {
                addDamagePos(attacker.getX(), attacker.getZ());
            } else {
                // Environmental / fallback damage (lava, fire, fall): indicator pointing straight ahead
                addDamageYaw(0f);
            }
        }

        wasHurtLastTick = isHurtNow;
    }

    public void addDamageYaw(float yawDegrees) {
        marks.add(new DamageMark(yawDegrees, System.currentTimeMillis()));
    }

    public void addDamagePos(double attackerX, double attackerZ) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        double dx = attackerX - client.player.getX();
        double dz = attackerZ - client.player.getZ();
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - client.player.getYaw() - 90.0);
        addDamageYaw(yaw);
    }

    @Listen
    public void onRender2D(Render2DEvent event) {
        if (!isEnabled() || marks.isEmpty()) return;

        long maxAge = duration.get() * 1000L;
        long now    = System.currentTimeMillis();
        marks.removeIf(m -> now - m.timestamp() > maxAge);

        DrawContext draw = (DrawContext) event.drawContext();
        float screenW    = draw.getScaledWindowWidth();
        float screenH    = draw.getScaledWindowHeight();
        float cx         = screenW / 2f;
        float cy         = screenH / 2f;

        float baseRadius = Math.min(screenW, screenH) * 0.20f * scale.get();

        for (DamageMark mark : marks) {
            float fade = 1f - (now - mark.timestamp()) / (float) maxAge;
            if (fade <= 0f) continue;

            Color col = arrowColor.get().fade(fade * 0.95f);

            // Screen direction angle: relative yaw 0 (front) -> screen angle -90 deg (TOP)
            float screenAngleRad = (float) Math.toRadians(-mark.relativeYaw() - 90f);

            draw.getMatrices().pushMatrix();
            draw.getMatrices().translate(cx, cy);
            draw.getMatrices().rotate(screenAngleRad);

            // In rotated local space: +X points outward toward damage direction
            renderChevron(draw, baseRadius, scale.get(), col);

            if (doubleChevron.get()) {
                Color col2 = arrowColor.get().fade(fade * 0.55f);
                renderChevron(draw, baseRadius + 14f * scale.get(), scale.get() * 0.8f, col2);
            }

            draw.getMatrices().popMatrix();
        }
    }

    private void renderChevron(DrawContext draw, float r, float s, Color col) {
        float armL = 14f * s;
        float thick = 3.5f * s;

        // Upper wing
        draw.getMatrices().pushMatrix();
        draw.getMatrices().translate(r, 0);
        draw.getMatrices().rotate((float) Math.toRadians(145));
        draw.fill(0, 0, (int) armL, (int) thick, col.argb());
        draw.getMatrices().popMatrix();

        // Lower wing
        draw.getMatrices().pushMatrix();
        draw.getMatrices().translate(r, 0);
        draw.getMatrices().rotate((float) Math.toRadians(-145));
        draw.fill(0, 0, (int) armL, (int) thick, col.argb());
        draw.getMatrices().popMatrix();
    }
}
