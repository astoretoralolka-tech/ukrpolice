package ua.ukrpolice.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ua.ukrpolice.CarType;
import ua.ukrpolice.UkrPolice;

@Mod.EventBusSubscriber(modid = UkrPolice.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        for (CarType.Body body : CarType.Body.values()) {
            e.registerLayerDefinition(CarModel.layer(body), () -> CarModel.create(body));
        }
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(UkrPolice.CAR.get(), CarRenderer::new);
    }
}
