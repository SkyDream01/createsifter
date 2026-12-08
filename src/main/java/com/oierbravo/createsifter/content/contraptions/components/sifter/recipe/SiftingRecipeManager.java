package com.oierbravo.createsifter.content.contraptions.components.sifter.recipe;

import com.oierbravo.createsifter.ModConstants;
import com.oierbravo.createsifter.content.contraptions.components.sifter.AbstractSifterBlockEntity;
import com.oierbravo.createsifter.register.ModRecipes;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Stream;

public class SiftingRecipeManager {
    private static volatile RecipeMap clientRecipes = RecipeMap.EMPTY;

    public static void setClientRecipes(RecipeMap recipes) {
        clientRecipes = recipes;
    }

    private static RecipeMap recipes(Level level) {
        return level instanceof ServerLevel server
                ? server.getServer().getRecipeManager().recipeMap()
                : clientRecipes;
    }

    public static List<SiftingRecipe> forMachine(AbstractSifterBlockEntity sifter) {
        Level level = sifter.getLevel();
        if (level == null)
            return List.of();

        return matchingInputs(level, SiftingRecipeInput.fromSifter(sifter))
                .filter(recipe -> recipe.waterlogged() == sifter.isWaterlogged())
                .filter(recipe -> sifter.isAdvancedSifter() || !recipe.requiresAdvancedSifter())
                .filter(recipe -> recipe.requirements().stream().allMatch(requirement ->
                        requirement.test(level, sifter.getBlockPos(), sifter.getAbsSpeed())))
                .toList();
    }

    public static List<SiftingRecipe> forHand(Level level, BlockPos pos, SiftingRecipeInput input, boolean waterlogged) {
        return matchingInputs(level, input)
                .filter(recipe -> recipe.waterlogged() == waterlogged && !recipe.requiresAdvancedSifter())
                .filter(recipe -> recipe.requirements().stream().allMatch(requirement ->
                        !requirement.isSpeedRequirement() && requirement.test(level, pos, 0)))
                .toList();
    }

    public static List<Component> missingRequirements(AbstractSifterBlockEntity sifter) {
        Level level = sifter.getLevel();
        if (level == null || !forMachine(sifter).isEmpty())
            return List.of();

        return matchingInputs(level, SiftingRecipeInput.fromSifter(sifter)).map(recipe -> {
            List<Component> missing = new ArrayList<>();
            if (recipe.waterlogged() != sifter.isWaterlogged()) {
                String key = recipe.waterlogged() ? "mechanicals.ui.recipe_requirement.waterlogged.tooltip.missing"
                        : "createsifter.recipe.requirement.dry";
                missing.add(Component.translatable(key));
            }
            if (recipe.requiresAdvancedSifter() && !sifter.isAdvancedSifter())
                missing.add(Component.translatable("mechanicals.ui.recipe_requirement.advanced_sifter.tooltip.missing"));
            recipe.requirements().stream()
                    .filter(requirement -> !requirement.test(level, sifter.getBlockPos(), sifter.getAbsSpeed()))
                    .map(SiftingRequirement::description).forEach(missing::add);
            return missing;
        }).min(Comparator.comparingInt(List::size)).orElse(List.of());
    }

    private static Stream<SiftingRecipe> matchingInputs(Level level, SiftingRecipeInput input) {
        if (input.input().isEmpty() || input.mesh().isEmpty())
            return Stream.empty();
        return recipes(level).getRecipesFor(ModRecipes.SIFTING_TYPE.get(), input, level).map(RecipeHolder::value);
    }

    public static List<DisplayRecipe> clientDisplayRecipes() {
        var groups = new LinkedHashMap<DisplayKey, List<RecipeHolder<SiftingRecipe>>>();
        var holders = clientRecipes.byType(ModRecipes.SIFTING_TYPE.get()).stream()
                .sorted(Comparator.comparing(holder -> holder.id().identifier())).toList();
        for (var holder : holders) {
            SiftingRecipe recipe = holder.value();
            var key = new DisplayKey(recipe.input(), recipe.mesh().item().value(), recipe.waterlogged(),
                    recipe.requiresAdvancedSifter(), recipe.requirements());
            groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(holder);
        }
        return groups.values().stream().map(group -> {
            Identifier first = group.getFirst().id().identifier();
            Identifier id = ModConstants.asResource("/sifting/" + first.getNamespace() + "/" + first.getPath());
            return new DisplayRecipe(id, merge(group.stream().map(RecipeHolder::value).toList()));
        }).toList();
    }

    public record DisplayRecipe(Identifier id, SiftingRecipe recipe) {}

    private static SiftingRecipe merge(List<SiftingRecipe> recipes) {
        SiftingRecipe first = recipes.getFirst();
        List<ProcessingOutput> results = recipes.stream().flatMap(recipe -> recipe.results().stream()).toList();
        int processingTime = recipes.stream().mapToInt(SiftingRecipe::processingTime).max().orElseThrow();
        return new SiftingRecipe(first.input(), first.mesh(), results, processingTime,
                first.requiresAdvancedSifter(), first.waterlogged(), first.requirements());
    }

    private record DisplayKey(Ingredient input, Item mesh, boolean waterlogged, boolean advanced,
                              List<SiftingRequirement> requirements) {}
}
