package dev.akatriggered.g1ax.ui.widget;

import dev.akatriggered.g1ax.anim.AnimatedValue;
import dev.akatriggered.g1ax.ui.UIComponent;
import dev.akatriggered.g1ax.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

/**
 * Clipped vertical scroll container with eased smooth scrolling and a
 * fading scrollbar. Children are laid out by the caller in content
 * coordinates; this component translates them by the animated offset.
 */
public class ScrollView extends UIComponent {

    private final AnimatedValue offset = new AnimatedValue(0f).spring(380f, 32f);
    private float contentHeight;
    private float lastAppliedOffset;

    /** Total height of the laid-out content, set by whoever fills the view. */
    public void setContentHeight(float contentHeight) {
        this.contentHeight = contentHeight;
        clampTarget();
    }

    public float offset() {
        return offset.get();
    }

    private float maxOffset() {
        return Math.max(0, contentHeight - height);
    }

    private void clampTarget() {
        float clamped = Math.max(0, Math.min(maxOffset(), offset.target()));
        if (clamped != offset.target()) {
            offset.springTo(clamped);
        }
    }

    @Override
    public void update(UIContext ctx, float dt) {
        offset.update(dt);
        // Shift children by the delta since last frame, keeping their layout
        // in absolute coordinates so hit-testing keeps working.
        float shift = lastAppliedOffset - offset.get();
        if (shift != 0) {
            for (UIComponent child : children()) {
                child.setPosition(child.x(), child.y() + shift);
            }
            lastAppliedOffset = offset.get();
        }
        super.update(ctx, dt);
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        ctx.renderer().pushClip(draw, x, y, width, height);
    }

    @Override
    protected void renderOverlay(UIContext ctx, DrawContext draw) {
        ctx.renderer().popClip(draw);

        // Scrollbar: only when content overflows; fades in when hovered or active.
        float max = maxOffset();
        if (max <= 0) {
            return;
        }
        float alpha = 0.15f + 0.5f * hover.get();
        float barH = Math.max(24, height * (height / contentHeight));
        float barY = y + (height - barH) * (offset.get() / max);
        ctx.renderer().roundedRect(draw, x + width - 6, barY, 3, barH, 1.5f,
                ctx.theme().color("accent.primary").fade(alpha));
    }

    @Override
    protected boolean onScroll(UIContext ctx, double delta) {
        offset.springTo(Math.max(0, Math.min(maxOffset(), offset.target() - (float) delta * 40f)));
        return true;
    }
}
