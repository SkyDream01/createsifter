package com.oierbravo.createsifter.register;

import com.oierbravo.createsifter.ModConstants;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.model.baked.BakedModelBuilder;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

public class ModPartials {
    public static final StandaloneModelKey<BlockStateModelPart> SIFTER_COG_MODEL =
            new StandaloneModelKey<>(() -> "createsifter:sifter_cog");
    public static final StandaloneModelKey<BlockStateModelPart> BRASS_SIFTER_COG_MODEL =
            new StandaloneModelKey<>(() -> "createsifter:brass_sifter_cog");

    public static final StandaloneModelKey<BlockStateModelPart> SIFTER_MESH_MODEL =
            new StandaloneModelKey<>(() -> "createsifter:sifter_mesh");
    public static final StandaloneModelKey<BlockStateModelPart> BRASS_SIFTER_MESH_MODEL =
            new StandaloneModelKey<>(() -> "createsifter:brass_sifter_mesh");

    private static final RendererReloadCache<StandaloneModelKey<BlockStateModelPart>, Model> COGS =
            new RendererReloadCache<>(key -> new BakedModelBuilder(
                    Minecraft.getInstance().getModelManager().getStandaloneModel(key)).build());

    public static Model cog(StandaloneModelKey<BlockStateModelPart> key) {
        return COGS.get(key);
    }

    public static void register(ModelEvent.RegisterStandalone event) {
        register(event, SIFTER_MESH_MODEL, "block/meshes/mesh");
        register(event, BRASS_SIFTER_MESH_MODEL, "item/advanced_brass_mesh");
        register(event, SIFTER_COG_MODEL, "block/sifter/inner");
        register(event, BRASS_SIFTER_COG_MODEL, "block/brass_sifter/inner");
    }

    private static void register(ModelEvent.RegisterStandalone event, StandaloneModelKey<BlockStateModelPart> key, String path) {
        event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(ModConstants.asResource(path)));
    }
}
