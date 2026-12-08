package com.oierbravo.createsifter.infrastucture.data;

import com.oierbravo.createsifter.infrastucture.data.recipe.CraftingRecipeGen;
import com.oierbravo.createsifter.infrastucture.data.recipe.SmeltingRecipeGen;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.recipes.RecipeProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Set;

import static com.oierbravo.createsifter.ModConstants.MODID;

public final class ModDataGen {
    private ModDataGen() {}

    public static void gatherServerData(GatherDataEvent.Server event) {
        event.getDefaultPackGenerator().createReloadableRegistryObjects(
                new RegistrySetBuilder().add(RecipeProvider.asBootstrap(CraftingRecipeGen::new)),
                Set.of(MODID, "minecraft"), "Create Sifter recipes");
        event.createProvider(SmeltingRecipeGen::new);
        event.createProvider(SifterBlockData::new);
    }

    public static void gatherClientData(GatherDataEvent.Client event) {
        event.createProvider(SifterModelData::new);
    }
}
