package com.oierbravo.createsifter.infrastucture.data;

import com.oierbravo.createsifter.content.contraptions.components.meshes.IMesh;
import com.oierbravo.createsifter.register.ModBlocks;
import com.oierbravo.createsifter.register.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagFile;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public record SifterBlockData(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) implements DataProvider {
    static final List<DeferredBlock<?>> SIFTERS = List.of(ModBlocks.SIFTER, ModBlocks.BRASS_SIFTER);
    static final List<DeferredBlock<?>> MATERIALS =
            List.of(ModBlocks.DUST, ModBlocks.CRUSHED_NETHERRACK, ModBlocks.CRUSHED_END_STONE, ModBlocks.CRUSHED_BASALT);

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return registries.thenCompose(lookup -> {
            var lootPath = output.createRegistryElementsPathProvider(Registries.LOOT_TABLE);
            var itemTags = output.createRegistryTagsPathProvider(Registries.ITEM);
            var blockTags = output.createRegistryTagsPathProvider(Registries.BLOCK);
            var writes = new ArrayList<CompletableFuture<?>>();

            List<DeferredBlock<?>> blocks = new ArrayList<>(SIFTERS);
            blocks.addAll(MATERIALS);
            for (var entry : blocks) {
                Identifier id = entry.getId().withPrefix("blocks/");
                LootTable table = LootTable.lootTable()
                        .setParamSet(LootContextParamSets.BLOCK)
                        .setRandomSequence(id)
                        .withPool(LootPool.lootPool().setRolls(Holder.direct(new ConstantValue(1)))
                                .add(LootItem.lootTableItem(entry.get())).when(ExplosionCondition.survivesExplosion()))
                        .build();
                writes.add(DataProvider.saveStable(cache, lookup, LootTable.DIRECT_CODEC, table, lootPath.json(id)));
            }

            writes.add(writeTag(cache, blockTags, "minecraft:mineable/pickaxe", SIFTERS.stream().map(DeferredBlock::getId).toList()));
            writes.add(writeTag(cache, blockTags, "minecraft:mineable/shovel", MATERIALS.stream().map(DeferredBlock::getId).toList()));

            var meshes = ModItems.entries().stream().filter(item -> item.get() instanceof IMesh).map(item -> item.getId()).toList();
            var enchantable = meshes.stream().filter(id -> !id.equals(ModItems.ADVANCED_CUSTOM_MESH.getId())).toList();
            writes.add(writeTag(cache, itemTags, "c:meshes", meshes));
            writes.add(writeTag(cache, itemTags, "c:enchantables", enchantable));
            writes.add(writeTag(cache, itemTags, "minecraft:enchantable/durability", enchantable));
            writes.add(writeTag(cache, itemTags, "c:pebbles", ModItems.entries().stream().map(item -> item.getId())
                    .filter(id -> id.getPath().endsWith("_pebble")).toList()));
            writes.add(writeTag(cache, itemTags, "c:pieces", ModItems.entries().stream().map(item -> item.getId())
                    .filter(id -> id.getPath().endsWith("_piece")).toList()));
            return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
        });
    }

    private static CompletableFuture<?> writeTag(CachedOutput cache, PackOutput.PathProvider path, String tag, List<Identifier> ids) {
        return DataProvider.saveStable(cache, TagFile.CODEC, new TagFile(ids.stream().map(TagEntry::element).toList(), false),
                path.json(Identifier.parse(tag)));
    }

    @Override
    public String getName() {
        return "Create Sifter block loot and registry tags";
    }
}
