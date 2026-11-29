package pl.antekwiertarka.yngclient.module.visuals;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import pl.antekwiertarka.yngclient.module.Category;
import pl.antekwiertarka.yngclient.module.Module;

public class ChinaHatModule extends Module {
    private static final Identifier WHITE_TEXTURE = Identifier.ofVanilla("textures/misc/white.png");

    public ChinaHatModule() {
        super(
            "China Hat",
            "Dodaje stożkowy kapelusz nad głową Twojego gracza.",
            Category.VISUALS
        );
    }

    public void renderHat(MatrixStack matrices, PlayerEntity player, float tickDelta) {
        if (!isEnabled() || mc.player == null || player != mc.player) {
            return;
        }
        if (mc.options.getPerspective().isFirstPerson()) {
            return;
        }

        matrices.push();

        float yaw = player.bodyYaw;
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - yaw));

        double yOffset = player.getHeight() + 0.14;
        if (player.isSneaking()) {
            yOffset -= 0.25;
        }
        matrices.translate(0.0, yOffset, 0.0);

        long time = System.currentTimeMillis();
        float hue = ((time % 4000L) / 4000.0f);
        int rgb = java.awt.Color.HSBtoRGB(hue, 0.65f, 1.0f);
        int red = (rgb >> 16) & 0xFF;
        int green = (rgb >> 8) & 0xFF;
        int blue = rgb & 0xFF;
        int alpha = 190;

        float radius = 0.58f;
        float height = 0.28f;
        int segments = 32;

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        VertexConsumer buffer = mc.getBufferBuilders().getEntityVertexConsumers().getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEXTURE));

        for (int i = 0; i < segments; i++) {
            double angle1 = (2.0 * Math.PI * i) / segments;
            double angle2 = (2.0 * Math.PI * (i + 1)) / segments;

            float x1 = (float) (Math.cos(angle1) * radius);
            float z1 = (float) (Math.sin(angle1) * radius);
            float x2 = (float) (Math.cos(angle2) * radius);
            float z2 = (float) (Math.sin(angle2) * radius);

            buffer.vertex(matrix, 0.0f, height, 0.0f).color(red, green, blue, alpha).texture(0.5f, 0.5f).overlay(0).light(0xF000F0).normal(0.0f, 1.0f, 0.0f);
            buffer.vertex(matrix, x1, 0.0f, z1).color(red, green, blue, alpha).texture(0.0f, 0.0f).overlay(0).light(0xF000F0).normal(0.0f, 1.0f, 0.0f);
            buffer.vertex(matrix, x2, 0.0f, z2).color(red, green, blue, alpha).texture(1.0f, 0.0f).overlay(0).light(0xF000F0).normal(0.0f, 1.0f, 0.0f);
            buffer.vertex(matrix, 0.0f, height, 0.0f).color(red, green, blue, alpha).texture(0.5f, 1.0f).overlay(0).light(0xF000F0).normal(0.0f, 1.0f, 0.0f);
        }

        mc.getBufferBuilders().getEntityVertexConsumers().draw();
        matrices.pop();
    }
}
