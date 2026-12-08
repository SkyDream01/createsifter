package com.oierbravo.createsifter.compat.emi;

import com.oierbravo.createsifter.compat.viewer.SifterAnimation;
import com.oierbravo.createsifter.compat.viewer.SifterRecipeText;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipeManager.DisplayRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluids;

import java.util.List;

public class SiftingEmiRecipe implements EmiRecipe {
    private final DisplayRecipe display;
    private final List<EmiIngredient> inputs;
    private final List<EmiStack> outputs;

    public SiftingEmiRecipe(DisplayRecipe display) {
        this.display = display;
        var recipe = display.recipe();
        inputs = List.of(EmiIngredient.of(recipe.input()), EmiStack.of(recipe.mesh().create()));
        outputs = recipe.results().stream()
                .map(result -> EmiStack.of(result.getStack()).setChance(result.getChance()))
                .filter(result -> !result.isEmpty()).toList();
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return CreteSifterEMI.SIFTING_CATEGORY;
    }

    @Override
    public Identifier getId() {
        return display.id();
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return inputs;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return outputs;
    }

    @Override
    public int getDisplayWidth() {
        return 177;
    }

    @Override
    public int getDisplayHeight() {
        return 60 + Math.max(1, (outputs.size() + 8) / 9) * 19;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        var recipe = display.recipe();
        widgets.addSlot(inputs.get(0), 3, 3);
        widgets.addSlot(inputs.get(1), 3, 22);
        if (recipe.waterlogged())
            widgets.addSlot(EmiStack.of(Fluids.WATER, 1000), 3, 41);

        widgets.addDrawable(0, 0, 65, 60, (graphics, mouseX, mouseY, delta) -> {
            AllGuiTextures.JEI_SHADOW.render(graphics, 13, 42);
            AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 21, 3);
            AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 52, 33);
            SifterAnimation.draw(graphics, 38, 43, recipe.requiresAdvancedSifter(), recipe.waterlogged());
        });
        widgets.addText(SifterRecipeText.TITLE, 67, 4, -1, true);
        var requirements = SifterRecipeText.requirements(recipe);
        for (int row = 0; row < Math.min(requirements.size(), 4); row++)
            widgets.addText(requirements.get(row), 72, 18 + row * 9, 0xff808080, false);
        widgets.addTooltipText(requirements, 67, 4, 110, 53);
        for (int i = 0; i < outputs.size(); i++)
            widgets.addSlot(outputs.get(i), outputs.size() == 1 ? 45 : 4 + i % 9 * 19, 60 + i / 9 * 19).recipeContext(this);
    }
}
