package ru.bmd07.explosive_api.init;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.io.*;

public class Config {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.ConfigValue<CommentedConfig> EXPLOSIVE_ITEMS;

    static {
        ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

        BUILDER.comment("General settings").push("general");

        // 'Map' of base G power values
        EXPLOSIVE_ITEMS = BUILDER
                .comment(
                        "This is a list of custom explosive items (\"modid:itemid\" = number).",
                        "They will be used to compute explosive power of other items",
                        "Example: \"minecraft:gunpowder 1.0\""
                )
                .define("explosiveItems",
                        () -> {
                            CommentedConfig defaultMap = CommentedConfig.inMemory();
                            defaultMap.set("minecraft:gunpowder", 1.0);
                            defaultMap.set("minecraft:creeper_head", 2.0);
                            defaultMap.set("minecraft:firework_rocket", 1.0);
                            defaultMap.set("minecraft:firework_star", 1.0);
                            defaultMap.set("minecraft:end_crystal", 5.0);
                            defaultMap.set("minecraft:wind_charge", 0.1);
                            defaultMap.set("minecraft:creeper_spawn_egg", 2.0);
                            return defaultMap;
                        },
                obj -> {
                    if (!(obj instanceof UnmodifiableConfig config)) return false;

                    for (UnmodifiableConfig.Entry entry : config.entrySet()) {
                        if (ResourceLocation.tryParse(entry.getKey()) == null) return false;

                        if (!(entry.getValue() instanceof Number num)) return false;

                        double val = num.doubleValue();
                        if (!Double.isFinite(val) || val <= 0) return false;
                    }
                    return true;
                });

        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}