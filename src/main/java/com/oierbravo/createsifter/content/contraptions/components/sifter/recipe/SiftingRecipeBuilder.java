package com.oierbravo.createsifter.content.contraptions.components.sifter.recipe;

import com.oierbravo.createsifter.ModConstants;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.triggers.RecipeUnlockedTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class SiftingRecipeBuilder {
    private final HolderGetter<Item> items;
    private final String name;
    private final List<ProcessingOutput> results = new ArrayList<>();
    private Ingredient input;
    private ItemStackTemplate mesh;
    private boolean waterlogged;
    private boolean advancedSifter;
    private int processingTime = 500;
    private List<SiftingRequirement> requirements = List.of();
    private String compatMod;

    public SiftingRecipeBuilder(HolderGetter<Item> items, String name) {
        this.items = items;
        this.name = name;
    }

    public SiftingRecipeBuilder require(Ingredient ingredient) {
        input = ingredient;
        return this;
    }

    public SiftingRecipeBuilder require(ItemLike item) {
        return require(Ingredient.of(item));
    }

    public SiftingRecipeBuilder require(TagKey<Item> tag) {
        return require(Ingredient.of(items.getOrThrow(tag)));
    }

    public SiftingRecipeBuilder requiredMesh(ItemLike item) {
        mesh = new ItemStackTemplate(item.asItem());
        return this;
    }

    public SiftingRecipeBuilder output(float chance, ItemLike item) {
        return output(chance, item, 1);
    }

    public SiftingRecipeBuilder output(float chance, ItemLike item, int count) {
        results.add(new ProcessingOutput(item.asItem(), count, chance));
        return this;
    }

    public SiftingRecipeBuilder output(float chance, Supplier<? extends ItemLike> item, int count) {
        return output(chance, item.get(), count);
    }

    public SiftingRecipeBuilder output(float chance, Identifier item, int count) {
        results.add(new ProcessingOutput(item, count, chance));
        return this;
    }

    public SiftingRecipeBuilder output(String mod, String item, float chance, int count) {
        return output(chance, Identifier.fromNamespaceAndPath(mod, item), count);
    }

    public SiftingRecipeBuilder waterlogged(boolean value) {
        waterlogged = value;
        return this;
    }

    public SiftingRecipeBuilder requiresAdvancedSifter(boolean value) {
        advancedSifter = value;
        return this;
    }

    public SiftingRecipeBuilder processingTime(int ticks) {
        processingTime = ticks;
        return this;
    }

    public SiftingRecipeBuilder withRequirements(List<SiftingRequirement> values) {
        requirements = List.copyOf(values);
        return this;
    }

    public SiftingRecipeBuilder forCompat(String modId) {
        compatMod = modId;
        return this;
    }

    public SiftingRecipe build() {
        if (input == null || mesh == null || results.isEmpty())
            throw new IllegalStateException("Missing input, mesh or output for sifting recipe " + name);
        return new SiftingRecipe(input, mesh, List.copyOf(results), processingTime, advancedSifter, waterlogged, requirements);
    }

    public void save(RecipeOutput output) {
        save(output, "sifting/");
    }

    public void saveCompat(RecipeOutput output) {
        if (compatMod == null)
            throw new IllegalStateException("Missing mod ID for sifting recipe " + name);
        save(output.withConditions(new ModLoadedCondition(compatMod)), "sifting/compat/");
    }

    private void save(RecipeOutput output, String path) {
        var key = ResourceKey.<Recipe<?>>create(Registries.RECIPE, ModConstants.asResource(path + name));
        var advancement = output.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(output.lookup(Registries.RECIPE).getOrThrow(key)))
                .rewards(AdvancementRewards.Builder.recipe(key))
                .build(ModConstants.asResource("recipes/sifting/" + name));
        output.accept(key, build(), advancement);
    }
}
