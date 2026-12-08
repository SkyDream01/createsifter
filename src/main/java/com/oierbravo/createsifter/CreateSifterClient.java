package com.oierbravo.createsifter;

import com.oierbravo.createsifter.content.contraptions.components.meshes.AbstractMesh;
import com.oierbravo.createsifter.content.contraptions.components.meshes.MeshItemRenderer;
import com.oierbravo.createsifter.content.contraptions.components.sifter.andesite.SifterRenderer;
import com.oierbravo.createsifter.content.contraptions.components.sifter.andesite.SifterVisual;
import com.oierbravo.createsifter.content.contraptions.components.sifter.brass.BrassSifterRenderer;
import com.oierbravo.createsifter.content.contraptions.components.sifter.brass.BrassSifterVisual;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipeManager;
import com.oierbravo.createsifter.ponders.ModPonderPlugin;
import com.oierbravo.createsifter.register.ModBlockEntities;
import com.oierbravo.createsifter.register.ModBlocks;
import com.oierbravo.createsifter.register.ModPartials;
import com.oierbravo.createsifter.register.ModRecipes;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import net.createmod.catnip.api.client.lang.FontHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.ponder.api.client.PonderIndex;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

@EventBusSubscriber(modid = ModConstants.MODID, value = Dist.CLIENT)
public class CreateSifterClient {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.SIFTER.get(), SifterRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BRASS_SIFTER.get(), BrassSifterRenderer::new);
    }

    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterStandalone event) {
        ModPartials.register(event);
    }

    @SubscribeEvent
    public static void wrapMeshModels(ModelEvent.ModifyBakingResult event) {
        event.getBakingResult().itemStackModels().replaceAll((id, model) ->
                BuiltInRegistries.ITEM.getValue(id) instanceof AbstractMesh
                        ? new MeshItemRenderer(model) : model);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(ModBlockEntities.SIFTER.get())
                    .factory(SifterVisual::new).skipVanillaRender(sifter -> false).apply();
            SimpleBlockEntityVisualizer.builder(ModBlockEntities.BRASS_SIFTER.get())
                    .factory(BrassSifterVisual::new).skipVanillaRender(sifter -> false).apply();
            registerKineticTooltip(ModBlocks.SIFTER.asItem());
            registerKineticTooltip(ModBlocks.BRASS_SIFTER.asItem());
            PonderIndex.addPlugin(new ModPonderPlugin());
        });
    }

    private static void registerKineticTooltip(Item item) {
        TooltipModifier.REGISTRY.register(item, new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                .andThen(TooltipModifier.mapNull(KineticStats.create(item))));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRecipesReceived(RecipesReceivedEvent event) {
        if (event.getRecipeTypes().contains(ModRecipes.SIFTING_TYPE.get()))
            SiftingRecipeManager.setClientRecipes(event.getRecipeMap());
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        SiftingRecipeManager.setClientRecipes(RecipeMap.EMPTY);
    }
}
