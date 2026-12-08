package com.oierbravo.createsifter.compat.kubejs.recipe;

import com.mojang.serialization.Codec;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRequirement;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.rhino.type.TypeInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public enum SiftingRequirementComponent implements RecipeComponent<SiftingRequirement> {
    INSTANCE;

    private static final ResourceKey<RecipeComponentType<?>> TYPE =
            RecipeComponentType.key(Identifier.fromNamespaceAndPath("mechanicals", "requirement"));

    @Override
    public ResourceKey<RecipeComponentType<?>> type() {
        return TYPE;
    }

    @Override
    public Codec<SiftingRequirement> codec() {
        return SiftingRequirement.CODEC;
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.of(SiftingRequirement.class);
    }
}
