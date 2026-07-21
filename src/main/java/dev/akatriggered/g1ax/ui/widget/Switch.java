package dev.akatriggered.g1ax.ui.widget;

import dev.akatriggered.g1ax.anim.AnimatedValue;
import dev.akatriggered.g1ax.theme.Color;
import dev.akatriggered.g1ax.ui.UIComponent;
import dev.akatriggered.g1ax.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Pill toggle switch with an animated sliding knob. */
public class Switch extends UIComponent {

    private final Supplier<Boolean> state;
    private final Consumer<Boolean> onToggle;
    private final AnimatedValue toggleAnim = new AnimatedValue(0f).spring(500f, 32f);

    public Switch(Supplier<Boolean> state, Consumer<Boolean> onToggle) {
        this.state = state;
        this.onToggle = onToggle;
        hover.spring(420f, 30f);
    }

    @Override
    public void update(UIContext ctx, float dt) {
        super.update(ctx, dt);
        toggleAnim.springTo(state.get() ? 1f : 0f);
        toggleAnim.update(dt);
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        float on = toggleAnim.get();

        Color off = ctx.theme().color("surface.overlay");
        Color accent = ctx.theme().color("accent.primary");
        Color track = off.lerp(accent, on);

        // True pill track — semicircular ends stay crisp at any size.
        ctx.renderer().pill(draw, x, y, width, height, track);

        // Knob slides and slightly grows on hover.
        float knobR = height / 2f - 2 + hover.get();
        float knobX = x + height / 2f + on * (width - height);
        float knobY = y + height / 2f;
        ctx.renderer().circle(draw, knobX, knobY, knobR, Color.rgb(255, 255, 255).fade(0.95f));
    }

    @Override
    protected boolean onMouseDown(UIContext ctx, double mx, double my, int button) {
        if (button == 0) {
            return true; // Consume mouse down so parent card doesn't also register click
        }
        return false;
    }

    @Override
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        if (button == 0) {
            onToggle.accept(!state.get());
            return true;
        }
        return false;
    }
}
