package ua.ukrpolice;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import java.util.*;

@Mod(UkrPolice.MODID)
public class UkrPolice {
    public static final String MODID = "ukrpolice";

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<EntityType<CarEntity>> CAR = ENTITIES.register("car",
            () -> EntityType.Builder.<CarEntity>of(CarEntity::new, MobCategory.MISC)
                    .sized(2.0F, 1.5F).clientTrackingRange(10).build("car"));

    public static final Map<CarType, RegistryObject<Item>> CARS = new EnumMap<>(CarType.class);
    public static final List<RegistryObject<Item>> UNIFORM = new ArrayList<>();

    static {
        for (CarType type : CarType.values()) {
            CARS.put(type, ITEMS.register(type.id, () -> new CarItem(type, new Item.Properties().stacksTo(1))));
        }
        armor("police_cap", ArmorItem.Type.HELMET);
        armor("police_jacket", ArmorItem.Type.CHESTPLATE);
        armor("police_trousers", ArmorItem.Type.LEGGINGS);
        armor("police_boots", ArmorItem.Type.BOOTS);
    }

    private static void armor(String name, ArmorItem.Type type) {
        UNIFORM.add(ITEMS.register(name, () -> new ArmorItem(PoliceArmor.INSTANCE, type, new Item.Properties())));
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.ukrpolice"))
            .icon(() -> new ItemStack(CARS.get(CarType.POLICE_SEDAN).get()))
            .displayItems((params, out) -> {
                CARS.values().forEach(c -> out.accept(c.get()));
                UNIFORM.forEach(u -> out.accept(u.get()));
            }).build());

    public UkrPolice() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        ENTITIES.register(bus);
        TABS.register(bus);
    }
}
