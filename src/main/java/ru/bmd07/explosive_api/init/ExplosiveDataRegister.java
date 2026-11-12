package ru.bmd07.explosive_api.init;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ru.bmd07.explosive_api.Explosive_api;
import com.mojang.serialization.Codec;

public class ExplosiveDataRegister {
    // Creation DCT
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Explosive_api.MODID);

    // Registry components
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> GPOWER_EXPLOSIVEAPI_PROPERTIES =
            DATA_COMPONENT_TYPES.register(
                    "gpower_explosiveapi_properties",
                    () -> DataComponentType.<Integer>builder()
                            .persistent(Codec.INT)
                            .build());

    // Link to EventBus
    public static void register(IEventBus modEventBus) {
        DATA_COMPONENT_TYPES.register(modEventBus);
    }
}
