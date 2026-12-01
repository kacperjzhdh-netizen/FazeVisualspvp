package pl.nicevisuals.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import pl.nicevisuals.NiceVisualsClient;
import pl.nicevisuals.module.Module;
import pl.nicevisuals.setting.NumSetting;
import pl.nicevisuals.setting.Setting;

/** Drag the boxes of enabled HUD elements with the mouse. */
public class HudEditor extends Screen {
    private static final int W = 70, H = 12;
    private final Screen parent;
    private NumSetting dragX, dragY;
    private double offX, offY;

    public HudEditor(Screen parent) {
        super(Text.literal("HUD Editor"));
        this.parent = parent;
    }

    private static NumSetting find(Module m, String name) {
        for (Setting s : m.settings) if (s instanceof NumSetting n && n.name.equals(name)) return n;
        return null;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x66000000);
        boolean any = false;
        for (Module m : NiceVisualsClient.modules.modules) {
            NumSetting x = find(m, "X"), y = find(m, "Y");
            if (!m.isEnabled() || x == null || y == null) continue;
            any = true;
            int px = x.asInt(), py = y.asInt();
            ctx.fill(px - 2, py - 2, px + W, py + H, 0xAA143D26);
            ctx.drawBorder(px - 2, py - 2, W + 2, H + 2, 0xFF7EF095);
            ctx.drawTextWithShadow(textRenderer, m.name, px, py, 0xFFFFFFFF);
        }
        String hint = any ? "Przeciągnij elementy myszką. ESC zapisuje." : "Włącz najpierw elementy HUD w menu Mody.";
        ctx.drawCenteredTextWithShadow(textRenderer, hint, width / 2, height - 30, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Module m : NiceVisualsClient.modules.modules) {
            NumSetting x = find(m, "X"), y = find(m, "Y");
            if (button != 0 || !m.isEnabled() || x == null || y == null) continue;
            if (mx >= x.value - 2 && mx < x.value + W && my >= y.value - 2 && my < y.value + H) {
                dragX = x;
                dragY = y;
                offX = mx - x.value;
                offY = my - y.value;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragX == null) return false;
        dragX.value = Math.max(dragX.min, Math.min(Math.min(dragX.max, width - W), mx - offX));
        dragY.value = Math.max(dragY.min, Math.min(Math.min(dragY.max, height - H), my - offY));
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragX = null;
        dragY = null;
        return true;
    }

    @Override
    public void close() {
        NiceVisualsClient.modules.save();
        client.setScreen(parent);
    }

    @Override public boolean shouldPause() { return false; }
}
