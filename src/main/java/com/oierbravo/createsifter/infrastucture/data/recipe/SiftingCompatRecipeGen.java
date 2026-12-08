package com.oierbravo.createsifter.infrastucture.data.recipe;

import com.oierbravo.createsifter.register.ModBlocks;
import com.simibubi.create.AllItems;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;

public class SiftingCompatRecipeGen extends SiftingRecipeGen {
    public SiftingCompatRecipeGen(HolderGetter<Item> items) {
        super(items);
    }

    @Override
    public void buildRecipes(RecipeOutput recipeOutput) {
        createAndesite("enderio_dust").require(ModBlocks.DUST)
                .output("enderio","grains_of_infinity",.01f,1)
                .forCompat("enderio")
                .saveCompat(recipeOutput);
        createBrass("enderio_dust").require(ModBlocks.DUST)
                .output("enderio","grains_of_infinity",.05f,1)
                .forCompat("enderio")
                .saveCompat(recipeOutput);

        createAndesite("ae2_dust").require(ModBlocks.DUST)
                .output("ae2","sky_dust",.01f,1)
                .forCompat("ae2")
                .saveCompat(recipeOutput);
        createBrass("ae2_dust").require(ModBlocks.DUST)
                .output("ae2","sky_dust",.05f,1)
                .forCompat("ae2")
                .saveCompat(recipeOutput);

        createAndesite("ae2_sand").require(ModBlocks.DUST)
                .output("ae2","certus_quartz_crystal",.05f,1)
                .forCompat("ae2")
                .saveCompat(recipeOutput);
        createBrass("ae2_sand").require(ModBlocks.DUST)
                .output("ae2","certus_quartz_crystal",.1f,1)
                .forCompat("ae2")
                .saveCompat(recipeOutput);
        createAdvancedBrass("ae2_sand").require(ModBlocks.DUST)
                .output("ae2","certus_quartz_crystal",.1f,1)
                .output("ae2","charged_certus_quartz_crystal",.005f,1)
                .forCompat("ae2")
                .saveCompat(recipeOutput);

        createString("arch_leaves").require(ItemTags.LEAVES)
                .output("ars_nouveau","blue_archwood_sapling",.05f,1)
                .output("ars_nouveau","red_archwood_sapling",.05f,1)
                .output("ars_nouveau","green_archwood_sapling",.05f,1)
                .output("ars_nouveau","purple_archwood_sapling",.05f,1)
                .forCompat("ars_nouveau")
                .saveCompat(recipeOutput);

        createAndesite("arch_leaves").require(ItemTags.LEAVES)
                .output("ars_nouveau","blue_archwood_sapling",.1f,1)
                .output("ars_nouveau","red_archwood_sapling",.1f,1)
                .output("ars_nouveau","green_archwood_sapling",.1f,1)
                .output("ars_nouveau","purple_archwood_sapling",.1f,1)
                .forCompat("ars_nouveau")
                .saveCompat(recipeOutput);

        createString("aa_string_dirt").require(Blocks.DIRT)
                .output("actuallyadditions", "canola_seeds",0.05f,1)
                .output("actuallyadditions", "rice_seeds",0.05f,1)
                .output("actuallyadditions", "flax_seeds",0.05f,1)
                .forCompat("actuallyadditions")
                .saveCompat(recipeOutput);

        createAndesite("aa_dirt").require(Blocks.DIRT)
                .output("actuallyadditions", "canola_seeds",0.1f,1)
                .output("actuallyadditions", "rice_seeds",0.1f,1)
                .output("actuallyadditions", "flax_seeds",0.1f,1)
                .forCompat("actuallyadditions")
                .saveCompat(recipeOutput);

        createAndesite("aa_gravel").require(Blocks.GRAVEL)
                .output("actuallyadditions", "black_quartz",0.1f,1)
                .forCompat("actuallyadditions")
                .saveCompat(recipeOutput);

        createBrass("aa_gravel").require(Blocks.GRAVEL)
                .output("actuallyadditions", "black_quartz",0.2f,1)
                .forCompat("actuallyadditions")
                .saveCompat(recipeOutput);

        createBrass("br_gravel").require(Blocks.GRAVEL)
                .output(0.1f, AllItems.CRUSHED_URANIUM.get(), 1)
                .forCompat("bigreactors")
                .saveCompat(recipeOutput);

        createAdvancedBrass("br_gravel").require(Blocks.GRAVEL)
                .output(0.2f, AllItems.CRUSHED_URANIUM.get(), 1)
                .forCompat("bigreactors")
                .saveCompat(recipeOutput);


        createAndesite("fluxnetworks_dust").require(ModBlocks.DUST)
                .output("fluxnetworks","flux_dust",.01f,1)
                .forCompat("fluxnetworks")
                .saveCompat(recipeOutput);
        createBrass("fluxnetworks_dust").require(ModBlocks.DUST)
                .output("fluxnetworks","flux_dust",.05f,1)
                .forCompat("fluxnetworks")
                .saveCompat(recipeOutput);


        createString("fd_string_dirt").require(Blocks.DIRT)
                .output("farmersdelight", "cabbage_seeds",0.05f,1)
                .output("farmersdelight", "tomato_seeds",0.05f,1)
                .output("farmersdelight", "rice",0.05f,1)
                .forCompat("farmersdelight")
                .saveCompat(recipeOutput);

        createAndesite("fd_dirt").require(Blocks.DIRT)
                .output("farmersdelight", "cabbage_seeds",0.1f,1)
                .output("farmersdelight", "tomato_seeds",0.1f,1)
                .output("farmersdelight", "rice",0.1f,1)
                .forCompat("farmersdelight")
                .saveCompat(recipeOutput);
    }
}
