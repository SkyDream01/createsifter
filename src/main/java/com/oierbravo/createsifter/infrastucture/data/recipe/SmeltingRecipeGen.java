package com.oierbravo.createsifter.infrastucture.data.recipe;

import com.google.gson.JsonParser;
import com.oierbravo.createsifter.ModConstants;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.util.concurrent.CompletableFuture;

public record SmeltingRecipeGen(PackOutput output) implements DataProvider {
    // The Big Reactors output can be external to the datagen item registry.
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        var recipe = ModConstants.asResource("blasting/yellorium_ingot");
        var recipePath = output.createRegistryElementsPathProvider(Registries.RECIPE).json(recipe);
        var advancementPath = output.createRegistryElementsPathProvider(Registries.ADVANCEMENT)
                .json(ModConstants.asResource("recipes/misc/blasting/yellorium_ingot"));
        var recipeJson = JsonParser.parseString("""
                {
                  "neoforge:conditions": [{"type":"neoforge:mod_loaded","modid":"bigreactors"}],
                  "type": "minecraft:blasting",
                  "category": "blocks",
                  "cookingtime": 100,
                  "experience": 0.0,
                  "ingredient": "create:crushed_raw_uranium",
                  "result": {"id":"bigreactors:yellorium_ingot"}
                }
                """);
        var advancementJson = JsonParser.parseString("""
                {
                  "neoforge:conditions": [{"type":"neoforge:mod_loaded","modid":"bigreactors"}],
                  "parent": "minecraft:recipes/root",
                  "criteria": {
                    "has_item": {
                      "conditions": {"items":[{"items":"create:crushed_raw_uranium"}]},
                      "trigger":"minecraft:inventory_changed"
                    },
                    "has_the_recipe": {
                      "conditions":{"recipes":"createsifter:blasting/yellorium_ingot"},
                      "trigger":"minecraft:recipe_unlocked"
                    }
                  },
                  "requirements": [["has_the_recipe","has_item"]],
                  "rewards": {"recipes":["createsifter:blasting/yellorium_ingot"]}
                }
                """);
        return CompletableFuture.allOf(DataProvider.saveStable(cache, recipeJson, recipePath),
                DataProvider.saveStable(cache, advancementJson, advancementPath));
    }

    @Override
    public String getName() {
        return "Create Sifter smelting recipes";
    }
}
