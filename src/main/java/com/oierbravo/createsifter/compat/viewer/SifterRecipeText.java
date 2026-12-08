package com.oierbravo.createsifter.compat.viewer;

import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipe;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class SifterRecipeText {
    public static final Component TITLE = Component.translatable("createsifter.recipe.sifting.requirements");

    private SifterRecipeText() {}

    public static List<Component> requirements(SiftingRecipe recipe) {
        List<Component> lines = new ArrayList<>();
        if (recipe.requiresAdvancedSifter())
            lines.add(Component.translatable("mechanicals.ui.recipe_requirement.advanced_sifter.tooltip.title"));
        if (recipe.waterlogged())
            lines.add(Component.translatable("mechanicals.ui.recipe_requirement.waterlogged.tooltip.title"));
        recipe.requirements().forEach(requirement -> lines.add(requirement.description()));
        return lines.isEmpty() ? List.of(Component.translatable("createsifter.recipe.sifting.no_requirements")) : lines;
    }
}
