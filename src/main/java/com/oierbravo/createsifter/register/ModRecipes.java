package com.oierbravo.createsifter.register;

import com.oierbravo.createsifter.ModConstants;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipe;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModRecipes {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, ModConstants.MODID);
    private static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, ModConstants.MODID);

    public static final Supplier<RecipeType<SiftingRecipe>> SIFTING_TYPE =
            TYPES.register("sifting_type", () -> RecipeType.simple(ModConstants.asResource("sifting_type")));
    public static final Supplier<RecipeSerializer<SiftingRecipe>> SIFTING_SERIALIZER =
            SERIALIZERS.register(SiftingRecipe.ID, () -> SiftingRecipeSerializer.INSTANCE);

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
        TYPES.register(bus);
    }

    public static void sync(OnDatapackSyncEvent event) {
        event.sendRecipes(SIFTING_TYPE.get());
    }
}
