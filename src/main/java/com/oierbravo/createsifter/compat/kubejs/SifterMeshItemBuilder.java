package com.oierbravo.createsifter.compat.kubejs;

import com.oierbravo.createsifter.ModConstants;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import net.minecraft.resources.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

abstract class SifterMeshItemBuilder extends ItemBuilder {
    private static final Identifier MESH_MODEL = ModConstants.asResource("block/meshes/mesh");

    protected SifterMeshItemBuilder(Identifier id) {
        super(id);
    }

    @Override
    public void generateItemModels(KubeAssetGenerator generator) {
        if (modelGenerator != null || !MESH_MODEL.equals(parentModel) || textures.isEmpty()) {
            super.generateItemModels(generator);
            return;
        }

        Map<String, String> blockTextures = new LinkedHashMap<>();
        textures.forEach((key, texture) -> blockTextures.put(key, blockAtlasTexture(generator, texture)));
        generator.itemModel(id, model -> {
            model.parent(parentModel);
            model.textures(blockTextures);
        }, KubeAssetGenerator.createItemTintSources(getMaxTintIndex()));
    }

    private static String blockAtlasTexture(KubeAssetGenerator generator, String texture) {
        Identifier source = Identifier.tryParse(texture);
        if (source == null || !source.getPath().startsWith("item/"))
            return texture;

        // In 26.3 a cuboid model can only read from a single atlas.
        var pixels = generator.loadTexture(source);
        if (pixels.width == 0 || pixels.height == 0)
            return texture;
        Identifier copy = source.withPath("block/createsifter_mesh/" + source.getPath().substring("item/".length()));
        generator.texture(copy, pixels);
        return copy.toString();
    }
}
