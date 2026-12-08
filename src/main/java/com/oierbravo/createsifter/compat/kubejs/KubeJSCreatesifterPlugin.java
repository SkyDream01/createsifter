package com.oierbravo.createsifter.compat.kubejs;

import com.oierbravo.createsifter.ModConstants;
import com.oierbravo.createsifter.compat.kubejs.recipe.SiftingKubeRecipe;
import com.oierbravo.createsifter.compat.kubejs.recipe.SiftingRecipeSchema;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipe;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RecipeFactoryRegistry;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import com.oierbravo.createsifter.compat.kubejs.recipe.ProcessingOutputComponent;
import com.oierbravo.createsifter.compat.kubejs.recipe.SiftingRequirementComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.registry.BuilderTypeRegistry;
import net.minecraft.core.registries.Registries;

public class KubeJSCreatesifterPlugin implements KubeJSPlugin {
    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        registry.unit(ProcessingOutputComponent.INSTANCE);
        registry.unit(SiftingRequirementComponent.INSTANCE);
    }

    @Override
    public void registerBindings(BindingRegistry registry) {
        if (registry.type().isServer()) {
            registry.add("Output", ProcessingOutputBuilder.class);
            registry.add("RecipeRequirement", RecipeRequirementBuilder.class);
        }
    }

    @Override
    public void registerRecipeFactories(RecipeFactoryRegistry registry) {
        registry.register(SiftingKubeRecipe.FACTORY);
    }
    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        registry.register(ModConstants.asResource(SiftingRecipe.ID), SiftingRecipeSchema.SCHEMA);
    }

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        registry.of(Registries.ITEM, reg -> {
                    reg.add(ModConstants.asResource("mesh"), MeshItemBuilder.class, MeshItemBuilder::new);
                    reg.add(ModConstants.asResource("advanced_mesh"), AdvancedMeshItemBuilder.class, AdvancedMeshItemBuilder::new);
        });
    }
}