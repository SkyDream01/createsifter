package com.oierbravo.createsifter.infrastucture.data.recipe;

import com.oierbravo.createsifter.ModConstants;
import com.oierbravo.createsifter.register.ModBlocks;
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.resources.Identifier;

public class MillingAndCrushingRecipeGen {
    public void buildRecipes(RecipeOutput pRecipeOutput) {
        createMilling("dust").require(Blocks.SAND).output(itemId(ModBlocks.DUST.get())).duration(200).build(pRecipeOutput);
        createMilling("soul_sand").require(Blocks.SOUL_SOIL).output(itemId(Blocks.SOUL_SAND)).duration(500).build(pRecipeOutput);
        createMilling("crushed_end_stone").require(Blocks.END_STONE).output(itemId(ModBlocks.CRUSHED_END_STONE.get())).duration(500).build(pRecipeOutput);
        createMilling("crushed_basalt").require(Blocks.BASALT).output(itemId(ModBlocks.CRUSHED_BASALT.get())).duration(500).build(pRecipeOutput);
        createMilling("crushed_netherrack").require(Blocks.NETHERRACK).output(itemId(ModBlocks.CRUSHED_NETHERRACK.get())).duration(500).build(pRecipeOutput);

        createCrushing("dust").require(Blocks.SAND).output(itemId(ModBlocks.DUST.get())).duration(100).build(pRecipeOutput);
        createCrushing("soul_sand").require(Blocks.SOUL_SOIL).output(itemId(Blocks.SOUL_SAND)).duration(100).build(pRecipeOutput);
        createCrushing("crushed_end_stone").require(Blocks.END_STONE).output(itemId(ModBlocks.CRUSHED_END_STONE.get())).duration(250).build(pRecipeOutput);
        createCrushing("crushed_basalt").require(Blocks.BASALT).output(itemId(ModBlocks.CRUSHED_BASALT.get())).duration(250).build(pRecipeOutput);
    }

    private static Identifier itemId(Block block) {
        return BuiltInRegistries.ITEM.getKey(block.asItem());
    }

    private static StandardProcessingRecipe.Builder<MillingRecipe> createMilling(String id) {
        return new StandardProcessingRecipe.Builder<>(MillingRecipe::new, ModConstants.asResource(id));
    }

    private static StandardProcessingRecipe.Builder<CrushingRecipe> createCrushing(String id) {
        return new StandardProcessingRecipe.Builder<>(CrushingRecipe::new, ModConstants.asResource(id));
    }
}
