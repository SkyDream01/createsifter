package com.oierbravo.createsifter.infrastucture.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.oierbravo.createsifter.CreateSifter;
import com.oierbravo.createsifter.ModConstants;
import com.oierbravo.createsifter.content.contraptions.components.meshes.IMesh;
import com.oierbravo.createsifter.register.ModBlocks;
import com.oierbravo.createsifter.register.ModItems;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public record SifterModelData(PackOutput output) implements DataProvider {
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        var definitions = objects("items");
        var models = objects("models");
        var states = objects("blockstates");
        var language = objects("lang");
        var writes = new ArrayList<CompletableFuture<?>>();

        for (var entry : ModItems.entries()) {
            Identifier id = entry.getId();
            Identifier itemModel = id.withPrefix("item/");
            var definition = new JsonObject();
            var modelRef = modelRef(itemModel);
            modelRef.addProperty("type", "minecraft:model");
            definition.add("model", modelRef);
            writes.add(DataProvider.saveStable(cache, definition, definitions.json(id)));

            if (entry.get() instanceof IMesh)
                continue; // Each mesh has an authored model and its own block atlas texture.

            if (entry.get() instanceof BlockItem) {
                boolean sifter = id.equals(ModBlocks.SIFTER.getId()) || id.equals(ModBlocks.BRASS_SIFTER.getId());
                var parent = id.withPrefix("block/");
                writes.add(DataProvider.saveStable(cache, parent(sifter ? parent.withSuffix("/item") : parent), models.json(itemModel)));
                if (!sifter) {
                    var cube = parent(Identifier.withDefaultNamespace("block/cube_all"));
                    var textures = new JsonObject();
                    textures.addProperty("all", parent.toString());
                    cube.add("textures", textures);
                    writes.add(DataProvider.saveStable(cache, cube, models.json(parent)));
                }
            } else {
                var generated = parent(Identifier.withDefaultNamespace("item/generated"));
                var textures = new JsonObject();
                textures.addProperty("layer0", itemModel.toString());
                generated.add("textures", textures);
                writes.add(DataProvider.saveStable(cache, generated, models.json(itemModel)));
            }
        }

        var sifter = ModBlocks.SIFTER.getId();
        var brass = ModBlocks.BRASS_SIFTER.getId();
        writes.add(DataProvider.saveStable(cache, blockState("", sifter.withPrefix("block/").withSuffix("/block")), states.json(sifter)));
        var brassModel = brass.withPrefix("block/").withSuffix("/block");
        var brassState = blockState("powered=false", brassModel);
        brassState.getAsJsonObject("variants").add("powered=true", modelRef(brassModel.withSuffix("_powered")));
        writes.add(DataProvider.saveStable(cache, brassState, states.json(brass)));
        for (var material : SifterBlockData.MATERIALS) {
            var id = material.getId();
            writes.add(DataProvider.saveStable(cache, blockState("", id.withPrefix("block/")), states.json(id)));
        }

        for (String locale : List.of("en_us", "en_ud")) {
            var path = "/assets/createsifter/lang/" + locale + ".json";
            try (var reader = new InputStreamReader(Objects.requireNonNull(CreateSifter.class.getResourceAsStream(path)), StandardCharsets.UTF_8)) {
                writes.add(DataProvider.saveStable(cache, JsonParser.parseReader(reader), language.json(ModConstants.asResource(locale))));
            } catch (java.io.IOException exception) {
                throw new java.io.UncheckedIOException(exception);
            }
        }
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    private PackOutput.PathProvider objects(String directory) {
        return output.createPathProvider(PackOutput.Target.RESOURCE_PACK, directory);
    }

    private static JsonObject parent(Identifier parent) {
        var json = new JsonObject();
        json.addProperty("parent", parent.toString());
        return json;
    }

    private static JsonObject modelRef(Identifier model) {
        var json = new JsonObject();
        json.addProperty("model", model.toString());
        return json;
    }

    private static JsonObject blockState(String state, Identifier model) {
        var variants = new JsonObject();
        variants.add(state, modelRef(model));
        var json = new JsonObject();
        json.add("variants", variants);
        return json;
    }

    @Override
    public String getName() {
        return "Create Sifter models, block states and language";
    }
}
