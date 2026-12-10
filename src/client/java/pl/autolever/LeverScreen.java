package pl.autolever;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class LeverScreen extends Screen {
    public LeverScreen() {
        super(Component.literal("Auto Lever"));
    }

    @Override
    protected void init() {
        add(0, () -> "Auto stawianie: " + state(AutoLever.auto), () -> AutoLever.auto,
                () -> AutoLever.auto = !AutoLever.auto);
        add(1, () -> "Poziom nóg: " + state(AutoLever.feetOn), () -> AutoLever.feetOn,
                () -> AutoLever.feetOn = !AutoLever.feetOn);
        add(2, () -> "Poziom głowy: " + state(AutoLever.headOn), () -> AutoLever.headOn,
                () -> AutoLever.headOn = !AutoLever.headOn);
        add(3, () -> "Przerwa: " + AutoLever.delay + " ticki/ów", () -> true,
                () -> AutoLever.delay = AutoLever.delay == 2 ? 4 : AutoLever.delay == 4 ? 10 : 2);
        add(4, () -> "Napis na ekranie: " + state(AutoLever.hud), () -> AutoLever.hud,
                () -> AutoLever.hud = !AutoLever.hud);
    }

    private static String state(boolean on) {
        return on ? "WŁ." : "WYŁ.";
    }

    private void add(int row, Supplier<String> label, BooleanSupplier on, Runnable click) {
        addRenderableWidget(new ColorButton(width / 2 - 90, height / 2 - 55 + row * 24, label, on, click));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        int x = width / 2 - 102, y = height / 2 - 88;
        g.fill(x - 2, y - 2, x + 206, y + 178, 0xFF00E5FF);
        g.fillGradient(x, y, x + 204, y + 176, 0xF0240046, 0xF010002B);
        g.fillGradient(x, y, x + 204, y + 26, 0xFFF107A3, 0xFF7B2FF7);
        g.drawCenteredString(font, "AUTO LEVER", width / 2, y + 9, 0xFFFFFFFF);
        g.renderItem(new ItemStack(Items.LEVER), x + 8, y + 5);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private class ColorButton extends AbstractButton {
        private final Supplier<String> label;
        private final BooleanSupplier on;
        private final Runnable click;

        ColorButton(int x, int y, Supplier<String> label, BooleanSupplier on, Runnable click) {
            super(x, y, 180, 20, Component.literal(label.get()));
            this.label = label;
            this.on = on;
            this.click = click;
        }

        @Override
        public void onPress() {
            click.run();
            setMessage(Component.literal(label.get()));
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            int top = on.getAsBoolean() ? 0xFF00C853 : 0xFFE53935;
            int bottom = on.getAsBoolean() ? 0xFF00796B : 0xFF8E0038;
            if (isHoveredOrFocused()) g.fill(getX() - 1, getY() - 1, getX() + width + 1, getY() + height + 1, 0xFFFFEA00);
            g.fillGradient(getX(), getY(), getX() + width, getY() + height, top, bottom);
            g.drawCenteredString(font, label.get(), getX() + width / 2, getY() + 6, 0xFFFFFFFF);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }
}
