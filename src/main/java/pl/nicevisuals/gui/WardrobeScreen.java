package pl.nicevisuals.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import pl.nicevisuals.cosmetics.Cosmetics;

public class WardrobeScreen extends Screen {
    private final Screen parent;

    public WardrobeScreen(Screen parent) {
        super(Text.literal("Szafa"));
        this.parent = parent;
    }

    private static String next(String[] all, String current) {
        for (int i = 0; i < all.length; i++) if (all[i].equals(current)) return all[(i + 1) % all.length];
        return all[0];
    }

    @Override
    protected void init() {
        Cosmetics.Set s = Cosmetics.own();
        int x = width / 2 - 90, y = height / 2 - 40;
        button("Peleryna: " + s.cape(), x, y,
                () -> Cosmetics.setOwn(new Cosmetics.Set(next(Cosmetics.CAPES, s.cape()), s.hat(), s.wings())));
        button("Czapka: " + s.hat(), x, y + 24,
                () -> Cosmetics.setOwn(new Cosmetics.Set(s.cape(), next(Cosmetics.HATS, s.hat()), s.wings())));
        button("Skrzydła: " + s.wings(), x, y + 48,
                () -> Cosmetics.setOwn(new Cosmetics.Set(s.cape(), s.hat(), next(Cosmetics.WINGS, s.wings()))));
        addDrawableChild(ButtonWidget.builder(Text.literal("Wróć"), b -> close()).dimensions(x, y + 80, 180, 20).build());
    }

    private void button(String label, int x, int y, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            action.run();
            clearAndInit();
        }).dimensions(x, y, 180, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "SZAFA (F5 pokazuje Twoją postać)", width / 2, height / 2 - 62, 0xFF7EF095);
    }

    @Override public void close() { client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
