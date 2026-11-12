package ru.bmd07.explosive_api.init;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.io.*;
import java.util.List;


public class Config {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXPLOSIVE_ITEMS;

    static {
        ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

        BUILDER.comment("General settings").push("general");

        // 'Map' of base G power values
        EXPLOSIVE_ITEMS = BUILDER
                .comment("This is a list of custom explosive items (modid:itemid number). They will be used to compute explosive power of other items")
                .defineList("explosiveItems",
                        List.of("minecraft:gunpowder 1", "minecraft:creeper_head 2", "minecraft:firework_rocket 1"),
                obj -> {
                    if (!(obj instanceof String str)) return false;

                    String[] parts = str.split(" ");
                    if (parts.length != 2) return false;

                    try {
                        Integer.parseInt(parts[1]);
                        return true;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                });

        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}