package com.oierbravo.createsifter.infrastucture.data.recipe;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;

public final class CraftingRecipeGen extends RecipeProvider {
    public CraftingRecipeGen(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements);
    }

    @Override
    protected void buildRecipes() {
        new SiftingRecipeGen(items).buildRecipes(output);
        new SiftingCompatRecipeGen(items).buildRecipes(output);
        new MillingAndCrushingRecipeGen().buildRecipes(output);

        shaped(RecipeCategory.MISC, item("createsifter:advanced_brass_mesh"))
                .define('M', item("createsifter:brass_mesh"))
                .define('S', item("create:brass_sheet"))
                .pattern(" S ")
                .pattern("SMS")
                .pattern(" S ")
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:crafting/advanced_brass_mesh"));

        shaped(RecipeCategory.MISC, item("createsifter:advanced_sturdy_mesh"))
                .define('M', item("createsifter:sturdy_mesh"))
                .define('S', item("create:sturdy_sheet"))
                .pattern(" S ")
                .pattern("SMS")
                .pattern(" S ")
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:crafting/advanced_sturdy_mesh"));

        shaped(RecipeCategory.MISC, item("createsifter:andesite_mesh"))
                .define('C', item("create:andesite_alloy"))
                .define('S', item("minecraft:stick"))
                .pattern("SSS")
                .pattern("SCS")
                .pattern("SSS")
                .unlockedBy("has_andesite_alloy", has(item("create:andesite_alloy")))
                .unlockedBy("has_stick", has(item("minecraft:stick")))
                .save(output, key("createsifter:crafting/andesite_mesh"));

        shaped(RecipeCategory.MISC, item("createsifter:brass_mesh"))
                .define('C', item("create:brass_ingot"))
                .define('S', item("minecraft:stick"))
                .pattern("SSS")
                .pattern("SCS")
                .pattern("SSS")
                .unlockedBy("has_brass_ingot", has(item("create:brass_ingot")))
                .unlockedBy("has_stick", has(item("minecraft:stick")))
                .save(output, key("createsifter:crafting/brass_mesh"));

        shaped(RecipeCategory.MISC, item("createsifter:brass_sifter"))
                .define('B', tag("c:ingots/brass"))
                .define('P', tag("c:plates/brass"))
                .define('R', item("minecraft:redstone_block"))
                .define('S', item("createsifter:sifter"))
                .pattern("PPP")
                .pattern("BSB")
                .pattern("BRB")
                .unlockedBy("has_brass_casing", has(tag("create:casing")))
                .save(output, key("createsifter:crafting/brass_sifter"));

        shaped(RecipeCategory.MISC, item("createsifter:sifter"))
                .define('A', item("create:andesite_casing"))
                .define('C', item("create:cogwheel"))
                .define('P', tag("c:stones"))
                .define('S', item("minecraft:stick"))
                .define('W', ItemTags.PLANKS)
                .pattern("WAW")
                .pattern("SCS")
                .pattern(" P ")
                .unlockedBy("has_andesite_casing", has(tag("create:casing")))
                .save(output, key("createsifter:crafting/sifter"));

        shaped(RecipeCategory.MISC, item("createsifter:string_mesh"))
                .define('C', item("minecraft:string"))
                .define('S', item("minecraft:stick"))
                .pattern("SSS")
                .pattern("SCS")
                .pattern("SSS")
                .unlockedBy("has_stick", has(item("minecraft:stick")))
                .unlockedBy("has_string", has(item("minecraft:string")))
                .save(output, key("createsifter:crafting/string_mesh"));

        shaped(RecipeCategory.MISC, item("createsifter:sturdy_mesh"))
                .define('C', item("create:sturdy_sheet"))
                .define('S', item("minecraft:stick"))
                .pattern("SSS")
                .pattern("SCS")
                .pattern("SSS")
                .unlockedBy("has_sturdy_sheet", has(item("create:sturdy_sheet")))
                .save(output, key("createsifter:crafting/sturdy_mesh"));

        shapeless(RecipeCategory.MISC, item("minecraft:andesite"))
                .requires(item("createsifter:andesite_pebble"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/andesite_pebble"));

        shapeless(RecipeCategory.MISC, item("minecraft:basalt"))
                .requires(item("createsifter:basalt_pebble"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/basalt_pebble"));

        shapeless(RecipeCategory.MISC, item("minecraft:blackstone"))
                .requires(item("createsifter:blackstone_pebble"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/blackstone_pebble"));

        shapeless(RecipeCategory.MISC, item("minecraft:calcite"))
                .requires(item("createsifter:calcite_pebble"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/calcite_pebble"));

        shapeless(RecipeCategory.MISC, item("minecraft:cobbled_deepslate"))
                .requires(item("createsifter:deepslate_pebble"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/deepslate_pebble"));

        shapeless(RecipeCategory.MISC, item("minecraft:diorite"))
                .requires(item("createsifter:diorite_pebble"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/diorite_pebble"));

        shapeless(RecipeCategory.MISC, item("minecraft:granite"))
                .requires(item("createsifter:granite_pebble"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/granite_pebble"));

        shapeless(RecipeCategory.MISC, item("create:crushed_raw_aluminum"))
                .requires(item("createsifter:raw_aluminum_piece"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/raw_aluminum_piece"));

        shapeless(RecipeCategory.MISC, item("create:crushed_raw_copper"))
                .requires(item("createsifter:raw_copper_piece"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/raw_copper_piece"));

        shapeless(RecipeCategory.MISC, item("create:crushed_raw_gold"))
                .requires(item("createsifter:raw_gold_piece"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/raw_gold_piece"));

        shapeless(RecipeCategory.MISC, item("create:crushed_raw_iron"))
                .requires(item("createsifter:raw_iron_piece"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/raw_iron_piece"));

        shapeless(RecipeCategory.MISC, item("create:crushed_raw_lead"))
                .requires(item("createsifter:raw_lead_piece"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/raw_lead_piece"));

        shapeless(RecipeCategory.MISC, item("create:crushed_raw_nickel"))
                .requires(item("createsifter:raw_nickel_piece"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/raw_nickel_piece"));

        shapeless(RecipeCategory.MISC, item("create:crushed_raw_osmium"))
                .requires(item("createsifter:raw_osmium_piece"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/raw_osmium_piece"));

        shapeless(RecipeCategory.MISC, item("create:crushed_raw_platinum"))
                .requires(item("createsifter:raw_platinum_piece"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/raw_platinum_piece"));

        shapeless(RecipeCategory.MISC, item("create:crushed_raw_quicksilver"))
                .requires(item("createsifter:raw_quicksilver_piece"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/raw_quicksilver_piece"));

        shapeless(RecipeCategory.MISC, item("create:crushed_raw_silver"))
                .requires(item("createsifter:raw_silver_piece"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/raw_silver_piece"));

        shapeless(RecipeCategory.MISC, item("create:crushed_raw_tin"))
                .requires(item("createsifter:raw_tin_piece"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/raw_tin_piece"));

        shapeless(RecipeCategory.MISC, item("create:crushed_raw_uranium"))
                .requires(item("createsifter:raw_uranium_piece"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/raw_uranium_piece"));

        shapeless(RecipeCategory.MISC, item("create:crushed_raw_zinc"))
                .requires(item("createsifter:raw_zinc_piece"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/raw_zinc_piece"));

        shapeless(RecipeCategory.MISC, item("minecraft:cobblestone"))
                .requires(item("createsifter:stone_pebble"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/stone_pebble"));

        shapeless(RecipeCategory.MISC, item("minecraft:tuff"))
                .requires(item("createsifter:tuff_pebble"), 4)
                .unlockedBy("has_sifter", has(item("createsifter:sifter")))
                .save(output, key("createsifter:shapeless/tuff_pebble"));

        shapeless(RecipeCategory.MISC, item("minecraft:mycelium"))
                .requires(item("minecraft:brown_mushroom"), 1)
                .requires(item("minecraft:coarse_dirt"), 1)
                .unlockedBy("has_coarse_dirt", has(item("minecraft:coarse_dirt")))
                .save(output, key("minecraft:mycelium"));
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.getOptional(Identifier.parse(id))
                .orElseThrow(() -> new IllegalStateException("Unknown crafting item " + id));
    }

    private static TagKey<Item> tag(String id) {
        return TagKey.create(Registries.ITEM, Identifier.parse(id));
    }

    private static ResourceKey<Recipe<?>> key(String id) {
        return ResourceKey.create(Registries.RECIPE, Identifier.parse(id));
    }
}
