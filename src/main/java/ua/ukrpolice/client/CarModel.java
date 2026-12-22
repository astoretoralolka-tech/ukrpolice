package ua.ukrpolice.client;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import ua.ukrpolice.CarType;
import ua.ukrpolice.UkrPolice;

/**
 * 3D-моделі кузовів. Кожна частина має свій колір.
 * Одиниці: 16 = 1 блок, перед авто в -Z, земля на y = 24, вісь Y спрямована вниз.
 */
public class CarModel {
    public static ModelLayerLocation layer(CarType.Body body) {
        return new ModelLayerLocation(new ResourceLocation(UkrPolice.MODID, body.name().toLowerCase(java.util.Locale.ROOT)), "main");
    }

    private static CubeListBuilder box(CubeListBuilder b, float x, float y, float z, float w, float h, float d) {
        return b.texOffs(0, 0).addBox(x, y, z, w, h, d);
    }

    private static void part(PartDefinition root, String name, CubeListBuilder cubes) {
        root.addOrReplaceChild(name, cubes, PartPose.ZERO);
    }

    public static LayerDefinition create(CarType.Body body) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Кабіна: початок, кінець і висота даху залежать від кузова
        float from = body == CarType.Body.SEDAN ? -9 : body == CarType.Body.SUV ? -10 : -17;
        float to = body == CarType.Body.SEDAN ? 14 : 27;
        float roof = body == CarType.Body.SEDAN ? 2 : body == CarType.Body.SUV ? 0 : -4;
        float len = to - from;

        CubeListBuilder paint = CubeListBuilder.create();
        box(paint, -15, 10, -28, 30, 10, 56);                 // нижня частина кузова
        box(paint, -13, roof, from, 26, 2, len);              // дах
        for (float z : new float[]{from, (from + to) / 2 - 1, to - 2}) { // стійки
            box(paint, -13.2F, roof + 2, z, 2, 8 - roof, 2);
            box(paint, 11.2F, roof + 2, z, 2, 8 - roof, 2);
        }
        box(paint, -17, 9, from, 2, 2, 3);                    // дзеркала
        box(paint, 15, 9, from, 2, 2, 3);
        part(root, "paint", paint);

        part(root, "glass", box(CubeListBuilder.create(), -12.8F, roof + 2, from + 0.2F, 25.6F, 8 - roof, len - 0.4F));

        CubeListBuilder dark = CubeListBuilder.create();
        for (float x : new float[]{-16, 12}) {
            for (float z : new float[]{-23, 13}) box(dark, x, 16, z, 4, 8, 10); // колеса
        }
        box(dark, -15.5F, 18, -29, 31, 2, 2);                 // бампери
        box(dark, -15.5F, 18, 27, 31, 2, 2);
        box(dark, -6, 12, -28.2F, 12, 3, 1);                  // решітка радіатора
        part(root, "dark", dark);

        CubeListBuilder hubs = CubeListBuilder.create();
        for (float x : new float[]{-16.3F, 15.3F}) {
            for (float z : new float[]{-20, 16}) box(hubs, x, 18, z, 1, 4, 4);
        }
        part(root, "hubs", hubs);

        CubeListBuilder head = CubeListBuilder.create();
        box(head, -13, 12, -28.4F, 5, 3, 1);
        box(head, 8, 12, -28.4F, 5, 3, 1);
        part(root, "head", head);

        CubeListBuilder tail = CubeListBuilder.create();
        box(tail, -14, 12, 27.4F, 5, 3, 1);
        box(tail, 9, 12, 27.4F, 5, 3, 1);
        part(root, "tail", tail);

        part(root, "blue", box(CubeListBuilder.create(), -15.2F, 15, -28.1F, 30.4F, 3, 56.2F));
        part(root, "yellow", box(CubeListBuilder.create(), -15.25F, 18, -28.15F, 30.5F, 1, 56.3F));

        float bar = (from + to) / 2 - 2;
        part(root, "lamp_red", box(CubeListBuilder.create(), 1, roof - 3, bar, 9, 3, 5));
        part(root, "lamp_blue", box(CubeListBuilder.create(), -10, roof - 3, bar, 9, 3, 5));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
