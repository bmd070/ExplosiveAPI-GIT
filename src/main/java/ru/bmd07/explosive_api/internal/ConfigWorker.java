package ru.bmd07.explosive_api.internal;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.config.ModConfigEvent;
import ru.bmd07.explosive_api.init.Config;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConfigWorker {
    private static final Map<ResourceLocation, Integer> CACHE = new ConcurrentHashMap<>();

    //Subscribers for update cache on loar/reload event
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

    //Updater
    public static void updateCache() {
        CACHE.clear();
        List<String> stringValues = (List<String>) Config.EXPLOSIVE_ITEMS.get();

        for (String str : stringValues) {
            String[] parts = str.split(" ");
            if (parts.length != 2) continue;

            ResourceLocation id = ResourceLocation.tryParse(parts[0]);
            if (id != null) {
                try {
                    int gPower = Integer.parseInt(parts[1]);
                    CACHE.put(id, gPower);
                } catch (NumberFormatException e) {
                    //Nothing
                }
            }
        }
    }

    //Returns map id-int from config. This is map of base values of G power
    public static Map<ResourceLocation, Integer> getAllBaseValues() {
        Map<ResourceLocation, Integer> allValues = new ConcurrentHashMap<>();

        allValues.putAll(CACHE);

        return allValues;
    }

    //Return G power from id
    public static int get(ResourceLocation id) {
        return CACHE.getOrDefault(id, 0);
    }

    //Returns bool if id exist in config
    public static boolean has(ResourceLocation id) {
        return CACHE.containsKey(id);
    }
}
