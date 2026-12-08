package com.oierbravo.createsifter.compat.emi;

import com.oierbravo.createsifter.ModConstants;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipeManager;
import com.oierbravo.createsifter.register.ModBlocks;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;

@EmiEntrypoint
public class CreteSifterEMI implements EmiPlugin {
    public static final EmiRecipeCategory SIFTING_CATEGORY =
            new EmiRecipeCategory(ModConstants.asResource("sifting"), EmiStack.of(ModBlocks.SIFTER.get()));

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(SIFTING_CATEGORY);
        registry.addWorkstation(SIFTING_CATEGORY, EmiStack.of(ModBlocks.SIFTER.get()));
        registry.addWorkstation(SIFTING_CATEGORY, EmiStack.of(ModBlocks.BRASS_SIFTER.get()));
        SiftingRecipeManager.clientDisplayRecipes().forEach(recipe -> registry.addRecipe(new SiftingEmiRecipe(recipe)));
    }
}
