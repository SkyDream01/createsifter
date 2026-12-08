package com.oierbravo.createsifter.compat.kubejs.recipe;

import com.mojang.serialization.Codec;
import com.oierbravo.createsifter.compat.kubejs.ProcessingOutputBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import dev.latvian.mods.kubejs.plugin.builtin.wrapper.ItemWrapper;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.filter.RecipeMatchContext;
import dev.latvian.mods.kubejs.recipe.match.ReplacementMatchInfo;
import dev.latvian.mods.rhino.type.TypeInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public enum ProcessingOutputComponent implements RecipeComponent<ProcessingOutput> {
    INSTANCE;

    private static final ResourceKey<RecipeComponentType<?>> TYPE =
            RecipeComponentType.key(Identifier.fromNamespaceAndPath("mechanicals", "processing_output"));

    @Override
    public ResourceKey<RecipeComponentType<?>> type() {
        return TYPE;
    }

    @Override
    public Codec<ProcessingOutput> codec() {
        return ProcessingOutput.CODEC_NEW;
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.of(ProcessingOutput.class).or(ItemWrapper.TYPE_INFO);
    }

    @Override
    public ProcessingOutput wrap(RecipeScriptContext context, Object from) {
        return from instanceof ProcessingOutput output
                ? output : ProcessingOutputBuilder.of(ItemWrapper.wrap(context.cx(), from));
    }

    @Override
    public boolean matches(RecipeMatchContext context, ProcessingOutput value, ReplacementMatchInfo match) {
        return dev.latvian.mods.kubejs.recipe.component.ItemStackComponent.ITEM_STACK.matches(context, value.getStack(), match);
    }
}
