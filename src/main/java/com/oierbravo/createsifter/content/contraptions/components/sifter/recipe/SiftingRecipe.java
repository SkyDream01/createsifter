package com.oierbravo.createsifter.content.contraptions.components.sifter.recipe;

import com.oierbravo.createsifter.content.contraptions.components.meshes.IAdvancedMesh;
import com.oierbravo.createsifter.register.ModRecipes;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;

public record SiftingRecipe(Ingredient input, ItemStackTemplate mesh, List<ProcessingOutput> results,
                            int processingTime, boolean advancedSifter, boolean waterlogged,
                            List<SiftingRequirement> requirements) implements Recipe<SiftingRecipeInput> {
    public static final String ID = "sifting";
    private static final RecipeBookCategory CATEGORY = new RecipeBookCategory();

    @Override
    public boolean matches(SiftingRecipeInput stacks, Level level) {
        return input.test(stacks.input()) && stacks.mesh().is(mesh.item());
    }

    @Override
    public ItemStack assemble(SiftingRecipeInput input) {
        return results.isEmpty() ? ItemStack.EMPTY : results.getFirst().getStack();
    }

    public List<ItemStack> rollResults(RandomSource random) {
        return results.stream().map(result -> result.rollOutput(random)).filter(stack -> !stack.isEmpty()).toList();
    }

    public boolean requiresAdvancedSifter() {
        return advancedSifter || mesh.item().value() instanceof IAdvancedMesh;
    }

    @Override
    public RecipeSerializer<SiftingRecipe> getSerializer() {
        return ModRecipes.SIFTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<SiftingRecipe> getType() {
        return ModRecipes.SIFTING_TYPE.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return CATEGORY;
    }
}
