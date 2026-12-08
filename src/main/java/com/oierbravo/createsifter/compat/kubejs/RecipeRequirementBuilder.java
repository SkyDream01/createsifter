package com.oierbravo.createsifter.compat.kubejs;

import com.mojang.datafixers.util.Either;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRequirement;
import net.minecraft.resources.Identifier;

public final class RecipeRequirementBuilder {
    private RecipeRequirementBuilder() {}

    public static SiftingRequirement minY(int value) {
        return number("min_y", value);
    }

    public static SiftingRequirement maxY(int value) {
        return number("max_y", value);
    }

    public static SiftingRequirement minSpeed(float value) {
        return number("min_speed", value);
    }

    public static SiftingRequirement maxSpeed(float value) {
        return number("max_speed", value);
    }

    public static SiftingRequirement biome(String id) {
        return new SiftingRequirement(type("biome"), Either.right(Identifier.parse(id)));
    }

    public static SiftingRequirement biomeTag(String id) {
        return new SiftingRequirement(type("biome_tag"), Either.right(Identifier.parse(id.startsWith("#") ? id.substring(1) : id)));
    }

    private static SiftingRequirement number(String path, float value) {
        return new SiftingRequirement(type(path), Either.left(value));
    }

    private static Identifier type(String path) {
        return Identifier.fromNamespaceAndPath("mechanicals", path);
    }
}
