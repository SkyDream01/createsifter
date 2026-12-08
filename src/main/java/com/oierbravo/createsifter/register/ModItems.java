package com.oierbravo.createsifter.register;

import com.oierbravo.createsifter.content.contraptions.components.meshes.AdvancedMesh;
import com.oierbravo.createsifter.content.contraptions.components.meshes.Mesh;
import com.simibubi.create.foundation.item.TagDependentIngredientItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;

import static com.oierbravo.createsifter.ModConstants.MODID;

public class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredItem<Mesh> STRING_MESH = mesh("string_mesh", 8);
    public static final DeferredItem<Mesh> ANDESITE_MESH = mesh("andesite_mesh", 16);
    public static final DeferredItem<Mesh> ZINC_MESH = ITEMS.registerItem("zinc_mesh", Mesh::new);
    public static final DeferredItem<Mesh> BRASS_MESH = mesh("brass_mesh", 64);
    public static final DeferredItem<Mesh> STURDY_MESH = mesh("sturdy_mesh", 64);
    public static final DeferredItem<Mesh> CUSTOM_MESH = mesh("custom_mesh", 64);

    public static final DeferredItem<AdvancedMesh> ADVANCED_BRASS_MESH = advancedMesh("advanced_brass_mesh");
    public static final DeferredItem<AdvancedMesh> ADVANCED_STURDY_MESH = advancedMesh("advanced_sturdy_mesh");
    public static final DeferredItem<AdvancedMesh> ADVANCED_CUSTOM_MESH = advancedMesh("advanced_custom_mesh");

    public static final DeferredItem<Item>
            PEBBLE_ANDESITE = pebble("andesite"),
            PEBBLE_BASALT = pebble("basalt"),
            PEBBLE_BLACKSTONE = pebble("blackstone"),
            PEBBLE_CALCITE = pebble("calcite"),
            PEBBLE_DEEPSLATE = pebble("deepslate"),
            PEBBLE_DIORITE = pebble("diorite"),
            PEBBLE_GRANITE = pebble("granite"),
            PEBBLE_STONE = pebble("stone"),
            PEBBLE_TUFF = pebble("tuff");

    public static final DeferredItem<Item>
            PIECE_COPPER = metalPiece("copper"),
            PIECE_GOLD = metalPiece("gold"),
            PIECE_IRON = metalPiece("iron"),
            PIECE_ZINC = metalPiece("zinc");

    public static final DeferredItem<TagDependentIngredientItem>
            PIECE_OSMIUM = compatMetalPiece("osmium"),
            PIECE_PLATINUM = compatMetalPiece("platinum"),
            PIECE_SILVER = compatMetalPiece("silver"),
            PIECE_TIN = compatMetalPiece("tin"),
            PIECE_LEAD = compatMetalPiece("lead"),
            PIECE_QUICKSILVER = compatMetalPiece("quicksilver"),
            PIECE_BAUXITE = compatMetalPiece("aluminum"),
            PIECE_URANIUM = compatMetalPiece("uranium"),
            PIECE_NICKEL = compatMetalPiece("nickel");

    static {
        ITEMS.registerSimpleBlockItem(ModBlocks.SIFTER);
        ITEMS.registerSimpleBlockItem(ModBlocks.BRASS_SIFTER);
        ITEMS.registerSimpleBlockItem(ModBlocks.DUST);
        ITEMS.registerSimpleBlockItem(ModBlocks.CRUSHED_NETHERRACK);
        ITEMS.registerSimpleBlockItem(ModBlocks.CRUSHED_END_STONE);
        ITEMS.registerSimpleBlockItem(ModBlocks.CRUSHED_BASALT);
    }

    private static DeferredItem<Mesh> mesh(String name, int durability) {
        return ITEMS.registerItem(name, Mesh::new, properties -> properties.durability(durability));
    }

    private static DeferredItem<AdvancedMesh> advancedMesh(String name) {
        return ITEMS.registerItem(name, AdvancedMesh::new, properties -> properties.durability(256));
    }

    private static DeferredItem<Item> pebble(String name) {
        return ITEMS.registerSimpleItem(name + "_pebble");
    }

    private static DeferredItem<Item> metalPiece(String name) {
        return ITEMS.registerSimpleItem("raw_" + name + "_piece");
    }

    private static DeferredItem<TagDependentIngredientItem> compatMetalPiece(String name) {
        TagKey<Item> ores = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ores/" + name));
        return ITEMS.registerItem("raw_" + name + "_piece", properties -> new TagDependentIngredientItem(properties, ores));
    }

    public static Collection<DeferredHolder<Item, ? extends Item>> entries() {
        return ITEMS.getEntries();
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
