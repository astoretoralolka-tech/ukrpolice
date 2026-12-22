package ua.ukrpolice.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import ua.ukrpolice.CarEntity;
import ua.ukrpolice.CarType;
import ua.ukrpolice.UkrPolice;
import java.util.EnumMap;
import java.util.Map;

public class CarRenderer extends EntityRenderer<CarEntity> {
    private static final ResourceLocation WHITE = new ResourceLocation(UkrPolice.MODID, "textures/entity/white.png");
    private final Map<CarType.Body, ModelPart> models = new EnumMap<>(CarType.Body.class);

    public CarRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        for (CarType.Body b : CarType.Body.values()) models.put(b, ctx.bakeLayer(CarModel.layer(b)));
    }

    @Override
    public ResourceLocation getTextureLocation(CarEntity car) { return WHITE; }

    @Override
    public void render(CarEntity car, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        CarType type = car.carType();
        ModelPart root = models.get(type.body);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));

        pose.pushPose();
        pose.scale(-1, -1, 1);
        pose.translate(0, -1.5, 0);
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutout(WHITE));
        draw(root, "paint", pose, vc, light, type.color);
        draw(root, "glass", pose, vc, light, 0x27405A);
        draw(root, "dark", pose, vc, light, 0x151515);
        draw(root, "hubs", pose, vc, light, 0xB8B8B8);
        draw(root, "head", pose, vc, light, 0xFFF6C8);
        draw(root, "tail", pose, vc, light, 0xC81010);
        if (type.police) {
            draw(root, "blue", pose, vc, light, 0x0B4EA2);
            draw(root, "yellow", pose, vc, light, 0xFFD500);
            // Мигалки: по черзі, коли ввімкнена сирена
            boolean on = car.siren();
            boolean phase = (car.tickCount / 4) % 2 == 0;
            draw(root, "lamp_red", pose, vc, on && phase ? 0xF000F0 : light, on && phase ? 0xFF2020 : 0x701010);
            draw(root, "lamp_blue", pose, vc, on && !phase ? 0xF000F0 : light, on && !phase ? 0x2060FF : 0x102070);
        }
        pose.popPose();

        // Українські номери спереду та ззаду
        for (int angle : new int[]{180, 0}) {
            float dist = 29.1F / 16F;
            if (type.police) {
                text(pose, buffers, light, angle, dist, 9F / 16, 0.014F, " " + car.plate() + " ", 0xFFFFFFFF, 0xFF0B3D91);
            } else {
                text(pose, buffers, light, angle, dist, 9F / 16, 0.012F, " " + car.plate() + " ", 0xFF000000, 0xFFFFFFFF);
                // Синя смуга UA з прапором ліворуч
                float half = getFont().width(" " + car.plate() + " ") * 0.012F / 2;
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(angle));
                pose.translate(-half - 0.09F, 0, 0);
                text(pose, buffers, light, 0, dist, 9F / 16, 0.012F, " UA", 0xFFFFD500, 0xFF0B4EA2);
                pose.popPose();
            }
        }
        if (type.police) {
            for (int angle : new int[]{90, -90}) {
                text(pose, buffers, light, angle, 15.5F / 16F, 13F / 16, 0.022F, "ПОЛІЦІЯ", 0xFF0B3D91, 0);
            }
        }
        pose.popPose();
        super.render(car, yaw, partial, pose, buffers, light);
    }

    private void draw(ModelPart root, String name, PoseStack pose, VertexConsumer vc, int light, int rgb) {
        root.getChild(name).render(pose, vc, light, OverlayTexture.NO_OVERLAY,
                (rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F, 1F);
    }

    private void text(PoseStack pose, MultiBufferSource buffers, int light, int angle, float dist, float y,
                      float scale, String s, int color, int background) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        pose.translate(0, y, dist);
        pose.scale(scale, -scale, scale);
        getFont().drawInBatch(s, -getFont().width(s) / 2F, 0, color, false, pose.last().pose(), buffers,
                Font.DisplayMode.NORMAL, background, light);
        pose.popPose();
    }
}
