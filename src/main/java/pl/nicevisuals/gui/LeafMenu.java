package pl.nicevisuals.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Main client menu opened with Right Shift. */
public class LeafMenu extends Screen {
    public LeafMenu() { super(Text.literal("Leaf Client")); }

    @Override
    protected void init() {
        int x = width / 2 - 75, y = height / 2 - 50;
        button("Mody i wizualki", x, y, () -> client.setScreen(new ClickGui(this)));
        button("Edytor HUD", x, y + 24, () -> client.setScreen(new HudEditor(this)));
        button("Szafa", x, y + 48, () -> client.setScreen(new WardrobeScreen(this)));
        button("Ustawienia gry", x, y + 72, () -> client.setScreen(new OptionsScreen(this, client.options)));
        button("Zamknij", x, y + 104, this::close);
    }

    private void button(String label, int x, int y, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run()).dimensions(x, y, 150, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "LEAF CLIENT", width / 2, height / 2 - 72, 0xFF7EF095);
    }

    @Override public boolean shouldPause() { return false; }
}
