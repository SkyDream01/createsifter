package com.oierbravo.createsifter.content.contraptions.components.sifter.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.List;

public class SiftingRecipeSerializer {
    private static final Codec<Ingredient> INPUT_CODEC = Codec.withAlternative(Ingredient.CODEC,
            Codec.PASSTHROUGH.flatXmap(input -> normalizeLegacyInput(input).read(Ingredient.CODEC),
                    ingredient -> com.mojang.serialization.DataResult.error(() -> "Use the 26.3 ingredient format")));

    public static final MapCodec<SiftingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            INPUT_CODEC.fieldOf("input").forGetter(SiftingRecipe::input),
            ItemStackTemplate.CODEC.fieldOf("mesh").forGetter(SiftingRecipe::mesh),
            ProcessingOutput.CODEC_NEW.listOf().fieldOf("results").forGetter(SiftingRecipe::results),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("processingTime", 500).forGetter(SiftingRecipe::processingTime),
            Codec.BOOL.optionalFieldOf("advancedSifter", false).forGetter(SiftingRecipe::advancedSifter),
            Codec.BOOL.optionalFieldOf("waterlogged", false).forGetter(SiftingRecipe::waterlogged),
            SiftingRequirement.CODEC.listOf().optionalFieldOf("requirements", List.of()).forGetter(SiftingRecipe::requirements)
    ).apply(instance, SiftingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SiftingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, SiftingRecipe::input,
            ItemStackTemplate.STREAM_CODEC, SiftingRecipe::mesh,
            ProcessingOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), SiftingRecipe::results,
            ByteBufCodecs.VAR_INT, SiftingRecipe::processingTime,
            ByteBufCodecs.BOOL, SiftingRecipe::advancedSifter,
            ByteBufCodecs.BOOL, SiftingRecipe::waterlogged,
            SiftingRequirement.STREAM_CODEC.apply(ByteBufCodecs.list()), SiftingRecipe::requirements,
            SiftingRecipe::new
    );

    public static final RecipeSerializer<SiftingRecipe> INSTANCE = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private static <T> Dynamic<T> normalizeLegacyInput(Dynamic<T> input) {
        var item = input.get("item").asString().result();
        if (item.isPresent())
            return input.createString(item.get());
        var tag = input.get("tag").asString().result();
        if (tag.isPresent())
            return input.createString("#" + tag.get());
        return input.asStreamOpt().result()
                .map(elements -> input.createList(elements.map(SiftingRecipeSerializer::normalizeLegacyInput)))
                .orElse(input);
    }
}
