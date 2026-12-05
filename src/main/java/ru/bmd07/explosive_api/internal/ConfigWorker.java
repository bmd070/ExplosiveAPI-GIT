package ru.bmd07.explosive_api.internal;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.config.ModConfigEvent;
import ru.bmd07.explosive_api.init.Config;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConfigWorker {
    private static volatile Map<ResourceLocation, Double> CACHE = new ConcurrentHashMap<>();

    // Subscribers for update cache on loar/reload event
    @SubscribeEvent
    public static void onConfigLoad(final ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == Config.SPEC) {
            updateCache();
        }
    }

    @SubscribeEvent
    public static void onConfigReload(final ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == Config.SPEC) {
            updateCache();
        }
    }

    // Updater
    public static void updateCache() {
        Map<ResourceLocation, Double> newCache = new HashMap<>();
        CommentedConfig configMap = Config.EXPLOSIVE_ITEMS.get();

        for (UnmodifiableConfig.Entry entry : configMap.entrySet()) {
            ResourceLocation id = ResourceLocation.tryParse(entry.getKey());
            if (id != null && entry.getValue() instanceof Number num) {
                double gPower = num.doubleValue();
                if (Double.isFinite(gPower) && gPower > 0) {
                    newCache.put(id, gPower);
                }
            }
        }

        CACHE = Map.copyOf(newCache);
    }


    // Returns map id-double from config. This is map of base values of G power
    public static Map<ResourceLocation, Double> getAllBaseValues() {
        Map<ResourceLocation, Double> allValues = new ConcurrentHashMap<>();

        allValues.putAll(CACHE);

        return allValues;
    }

    // Return G power from id
    public static double get(ResourceLocation id) {
        return CACHE.getOrDefault(id, 0.0);
    }

    // Returns bool if id exist in config
    public static boolean has(ResourceLocation id) {
        return CACHE.containsKey(id);
    }
}
