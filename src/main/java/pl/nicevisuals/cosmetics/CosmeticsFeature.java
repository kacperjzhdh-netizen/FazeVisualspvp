package pl.nicevisuals.cosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Draws capes, hats and wings as coloured quads. Units are skin pixels; y points down. */
public class CosmeticsFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier WHITE = Identifier.of("nicevisuals", "textures/white.png");

    public CosmeticsFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (state.invisible || mc.world == null || mc.player == null) return;
        Entity entity = mc.world.getEntityById(state.id);
        if (entity == null) return;
        Cosmetics.Set set = entity == mc.player ? Cosmetics.own() : Cosmetics.of(entity.getUuid());
        if (set == null) return;
        VertexConsumer vc = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE));
        float time = (System.currentTimeMillis() % 100_000L) / 1000f;

        if (!set.cape().equals("none")) {
            matrices.push();
            getContextModel().body.rotate(matrices);
            matrices.translate(0, 0, 3.2f / 16f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(6f + Math.min(1f, limbDistance) * 55f));
            cape(matrices, vc, light, set.cape(), time);
            matrices.pop();
        }
        if (!set.wings().equals("none")) {
            int color = set.wings().equals("leaf") ? 0xFF5FD97A : 0xFF2B2140;
            float flap = 25f + (float) Math.sin(time * 3f) * 15f;
            for (int side = -1; side <= 1; side += 2) {
                matrices.push();
                getContextModel().body.rotate(matrices);
                matrices.translate(side / 16f, 1f / 16f, 3.8f / 16f);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * flap));
                for (int col = 0; col < 12; col++) {
                    float x1 = side * col, x2 = side * (col + 1);
                    quad(matrices, vc, light, x1, col / 2f, x2, 12 - col / 2f, 0, color);
                }
                matrices.pop();
            }
        }
        if (!set.hat().equals("none")) {
            matrices.push();
            getContextModel().head.rotate(matrices);
            hat(matrices, vc, light, set.hat());
            matrices.pop();
        }
    }

    private static void cape(MatrixStack m, VertexConsumer vc, int light, String type, float time) {
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 10; x++) {
                quad(m, vc, light, x - 5, y, x - 4, y + 1, 0, capeColor(type, x, y, time));
            }
        }
    }

    private static int rgb(double r, double g, double b) {
        return 0xFF000000 | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    private static int clamp(double v) { return (int) Math.max(0, Math.min(255, v)); }

    private static int capeColor(String type, int x, int y, float t) {
        boolean tree = y >= 3 && y <= 10 && Math.abs(x - 4.5) <= (y - 3) / 2 + 0.5;
        switch (type) {
            case "leaf": return tree ? 0xFF9CF27F : 0xFF1F9D55;
            case "night": return tree ? 0xFF6C7CFF : 0xFF141A3A;
            case "ember": return tree ? 0xFFFFB13B : 0xFF5A1410;
            case "xmas":
                if (y >= 13) return 0xFFFFFFFF;
                if (y < 3 && (x == 4 || x == 5)) return 0xFFFFD24A;
                return tree ? 0xFF1F7A3D : 0xFFB3202A;
            case "aurora": {
                double wave = Math.sin(x / 2.0 + t) * 2.5;
                double glow = Math.exp(-Math.pow((y - 6 - wave) / 3.0, 2));
                return rgb(10 + glow * 90, 16 + glow * 230, 40 + glow * 150);
            }
            case "galaxy": {
                double swirl = Math.sin(Math.hypot(x - 4.5, y - 8) - t * 2 + Math.atan2(y - 8, x - 4.5) * 3);
                return rgb(60 + swirl * 50, 20, 120 + swirl * 80);
            }
            default: { // snow
                int row = (int) Math.floor(y - t * 4);
                boolean flake = Math.floorMod(x * 31 + row * 17, 23) == 0;
                return flake ? 0xFFFFFFFF : rgb(18, 40 + y * 4, 90 + y * 7);
            }
        }
    }

    private static void hat(MatrixStack m, VertexConsumer vc, int light, String type) {
        switch (type) {
            case "santa" -> {
                box(m, vc, light, -4.5f, -9.5f, -4.5f, 4.5f, -7.5f, 4.5f, 0xFFF4F4F4);
                box(m, vc, light, -3.5f, -12f, -3.5f, 3.5f, -9.5f, 3.5f, 0xFFC8222D);
                box(m, vc, light, -1f, -14.5f, -2f, 3f, -12f, 2f, 0xFFB3202A);
                box(m, vc, light, 2f, -16f, -1.2f, 4.5f, -13.5f, 1.3f, 0xFFFFFFFF);
            }
            case "cap" -> {
                box(m, vc, light, -4.5f, -9.5f, -4.5f, 4.5f, -7f, 4.5f, 0xFF1F9D55);
                box(m, vc, light, -4f, -7.5f, -8f, 4f, -7f, -4.5f, 0xFF12603A);
            }
            case "crown" -> {
                box(m, vc, light, -4.5f, -9f, -4.5f, 4.5f, -8f, 4.5f, 0xFF7EF095);
                for (int i = -4; i <= 3; i += 2) {
                    box(m, vc, light, i, -11f, -4.5f, i + 1, -9f, -3.5f, 0xFF7EF095);
                    box(m, vc, light, i, -11f, 3.5f, i + 1, -9f, 4.5f, 0xFF7EF095);
                }
            }
            case "antlers" -> {
                for (int side = -1; side <= 1; side += 2) {
                    stick(m, vc, light, side * 3f, -13f, side * 3.8f, -8f);
                    stick(m, vc, light, side * 3f, -12f, side * 6f, -11.2f);
                    stick(m, vc, light, side * 5.2f, -14f, side * 6f, -11.2f);
                }
            }
            default -> {}
        }
    }

    private static void stick(MatrixStack m, VertexConsumer vc, int light, float x1, float y1, float x2, float y2) {
        box(m, vc, light, Math.min(x1, x2), y1, -0.4f, Math.max(x1, x2), y2, 0.4f, 0xFF8A5A32);
    }

    private static void box(MatrixStack m, VertexConsumer vc, int light,
                            float x1, float y1, float z1, float x2, float y2, float z2, int c) {
        quad(m, vc, light, x1, y1, x2, y2, z1, c);
        quad(m, vc, light, x1, y1, x2, y2, z2, c);
        face(m, vc, light, c, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        face(m, vc, light, c, x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1);
        face(m, vc, light, c, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        face(m, vc, light, c, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2);
    }

    private static void quad(MatrixStack m, VertexConsumer vc, int light,
                             float x1, float y1, float x2, float y2, float z, int c) {
        face(m, vc, light, c, x1, y1, z, x2, y1, z, x2, y2, z, x1, y2, z);
    }

    private static void face(MatrixStack m, VertexConsumer vc, int light, int color, float... p) {
        MatrixStack.Entry e = m.peek();
        for (int i = 0; i < 12; i += 3) {
            vc.vertex(e, p[i] / 16f, p[i + 1] / 16f, p[i + 2] / 16f)
                    .color(color)
                    .texture(0.5f, 0.5f)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(light)
                    .normal(e, 0f, -1f, 0f);
        }
    }
}
