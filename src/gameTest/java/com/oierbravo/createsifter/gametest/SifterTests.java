package com.oierbravo.createsifter.gametest;

import com.oierbravo.createsifter.ModConstants;
import com.oierbravo.createsifter.content.contraptions.components.meshes.AdvancedMesh;
import com.oierbravo.createsifter.content.contraptions.components.meshes.Mesh;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipe;
import com.oierbravo.createsifter.content.contraptions.components.sifter.AbstractSifterBlockEntity;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipeInput;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipeManager;
import com.oierbravo.createsifter.register.ModBlocks;
import com.oierbravo.createsifter.register.ModItems;
import com.oierbravo.createsifter.register.ModRecipes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.List;
import java.util.function.Consumer;

@Mod("createsifter_gametest")
public class SifterTests {
    private static final BlockPos SIFTER = new BlockPos(2, 2, 2);
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, ModConstants.MODID);

    public SifterTests(IEventBus bus) {
        FUNCTIONS.register("dry_and_wet", () -> SifterTests::dryAndWet);
        FUNCTIONS.register("powered_sifter", () -> SifterTests::poweredSifter);
        FUNCTIONS.register("brass_batch", () -> SifterTests::brassBatch);
        FUNCTIONS.register("hand_sifting", () -> SifterTests::handSifting);
        if (ModList.get().isLoaded("kubejs"))
            FUNCTIONS.register("kubejs_script", () -> SifterTests::kubeJsScript);
        FUNCTIONS.register(bus);
        bus.addListener(SifterTests::registerTests);
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(ModConstants.asResource("test"), new TestEnvironmentDefinition.AllOf(List.of()));
        var data = new TestData<>(environment, Level.OVERWORLD, ModConstants.asResource("empty_test"),
                220, 0, true, Rotation.NONE, false, 1, 1, true, 1);
        for (var function : FUNCTIONS.getEntries()) {
            var key = ResourceKey.create(Registries.TEST_FUNCTION, function.getId());
            event.registerTest(function.getId(), new FunctionGameTestInstance(key, data));
        }
    }

    private static void dryAndWet(GameTestHelper helper) {
        var manager = helper.getLevel().getServer().getRecipeManager();
        helper.assertTrue(manager.recipeMap().byType(ModRecipes.SIFTING_TYPE.get()).size() >= 20,
                "Bundled sifting recipes did not load");
        var pos = helper.absolutePos(SIFTER);
        var dirt = new ItemStack(Items.DIRT);
        var mesh = ModItems.STRING_MESH.toStack();
        var input = new SiftingRecipeInput(dirt, mesh);
        var dry = SiftingRecipeManager.forHand(helper.getLevel(), pos, input, false);
        var wet = SiftingRecipeManager.forHand(helper.getLevel(), pos, input, true);
        helper.assertTrue(!dry.isEmpty() && dry.stream().noneMatch(recipe -> recipe.waterlogged()), "Dry hand recipes missing");
        helper.assertTrue(!wet.isEmpty() && wet.stream().allMatch(recipe -> recipe.waterlogged()), "Wet hand recipes missing");
        var advanced = new SiftingRecipeInput(new ItemStack(Items.GRAVEL), ModItems.ADVANCED_BRASS_MESH.toStack());
        helper.assertTrue(SiftingRecipeManager.forHand(helper.getLevel(), pos, advanced, false).isEmpty(),
                "An advanced mesh must not sift in hand");
        helper.succeed();
    }

    private static void kubeJsScript(GameTestHelper helper) {
        var mesh = BuiltInRegistries.ITEM.getValue(Identifier.parse("kubejs:sifter_test_mesh"));
        var advanced = BuiltInRegistries.ITEM.getValue(Identifier.parse("kubejs:sifter_test_advanced_mesh"));
        helper.assertTrue(mesh instanceof Mesh && mesh.getDefaultInstance().getMaxDamage() == 77,
                "KubeJS did not register the custom mesh");
        helper.assertTrue(advanced instanceof AdvancedMesh && advanced.getDefaultInstance().getMaxDamage() == 200,
                "KubeJS did not register the custom advanced mesh");

        var recipeMap = helper.getLevel().getServer().getRecipeManager().recipeMap();
        var removed = ResourceKey.create(Registries.RECIPE, ModConstants.asResource("sifting/dust_brass"));
        helper.assertTrue(recipeMap.byKey(removed) == null || !(recipeMap.byKey(removed).value() instanceof SiftingRecipe),
                "The KubeJS recipe removal did not take effect");

        var id = ResourceKey.create(Registries.RECIPE, Identifier.parse("kubejs:sifter_test_output"));
        var holder = recipeMap.byKey(id);
        helper.assertTrue(holder != null && holder.value() instanceof SiftingRecipe, "The KubeJS recipe did not load");
        var recipe = (SiftingRecipe) holder.value();
        helper.assertTrue(recipe.waterlogged() && recipe.requiresAdvancedSifter() && recipe.processingTime() == 44,
                "The KubeJS recipe setters did not apply");
        helper.assertTrue(recipe.mesh().item().value() == advanced && recipe.input().test(new ItemStack(Items.SAND)),
                "The KubeJS recipe input and mesh did not survive decoding");
        helper.assertTrue(recipe.results().size() == 2 && recipe.results().getFirst().getChance() == 0.5f
                && recipe.results().getFirst().getStack().is(Items.CLAY_BALL), "The KubeJS chanced output was lost");
        helper.assertTrue(recipe.requirements().size() == 1 && recipe.requirements().getFirst().isSpeedRequirement(),
                "The KubeJS requirement was lost");
        helper.succeed();
    }

    private static void poweredSifter(GameTestHelper helper) {
        helper.setBlock(SIFTER, ModBlocks.SIFTER.get());
        var sifter = helper.getBlockEntity(SIFTER, AbstractSifterBlockEntity.class);
        var handler = itemHandler(helper);
        int meshSlot = handler.size() - 1;
        ItemResource gravel = ItemResource.of(Items.GRAVEL);
        ItemResource advanced = ItemResource.of(ModItems.ADVANCED_BRASS_MESH.get());
        ItemResource mesh = ItemResource.of(ModItems.ANDESITE_MESH.get());
        try (var tx = Transaction.openRoot()) {
            helper.assertValueEqual(handler.insert(0, gravel, 1, tx), 0, "Input needs a mesh");
            helper.assertValueEqual(handler.insert(meshSlot, advanced, 1, tx), 0, "Andesite rejects an advanced mesh");
            helper.assertValueEqual(handler.insert(meshSlot, mesh, 2, tx), 1, "Mesh slot must contain one item");
            helper.assertValueEqual(handler.insert(0, gravel, 1, tx), 1, "Insert gravel");
        }
        helper.assertFalse(sifter.hasMesh(), "A rolled back transfer must restore the mesh slot");
        helper.assertTrue(sifter.getInputItemStack().isEmpty(), "A rolled back transfer must restore the input slot");
        try (var tx = Transaction.openRoot()) {
            handler.insert(meshSlot, mesh, 1, tx);
            handler.insert(0, gravel, 3, tx);
            tx.commit();
        }
        powerSifter(helper);
        helper.succeedWhen(() -> {
            helper.assertTrue(sifter.getAbsSpeed() > 0, "Create motor did not power the sifter");
            helper.assertTrue(sifter.getInputItemStack().getCount() < 3, "Gravel was not processed");
        });
    }

    private static void brassBatch(GameTestHelper helper) {
        helper.setBlock(SIFTER, ModBlocks.BRASS_SIFTER.get());
        powerSifter(helper);
        helper.setBlock(SIFTER.east(), Blocks.REDSTONE_BLOCK);
        var handler = itemHandler(helper);
        try (var tx = Transaction.openRoot()) {
            helper.assertValueEqual(handler.insert(handler.size() - 1, ItemResource.of(ModItems.ADVANCED_BRASS_MESH.get()), 1, tx),
                    1, "Brass must accept an advanced mesh");
            handler.insert(0, ItemResource.of(Items.GRAVEL), 9, tx);
            tx.commit();
        }

        helper.runAfterDelay(90, () -> {
            helper.assertBlockProperty(SIFTER, BlockStateProperties.POWERED, true);
            helper.assertValueEqual(handler.getAmountAsLong(0), 9L, "Redstone must disable processing");
            helper.setBlock(SIFTER.east(), Blocks.AIR);
        });
        helper.succeedWhen(() -> helper.assertValueEqual(handler.getAmountAsLong(0), 1L, "Brass must process eight at once"));
    }

    private static void handSifting(GameTestHelper helper) {
        var player = new com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer(helper.getLevel(), null);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(SIFTER)));
        ItemStack mesh = ModItems.STRING_MESH.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, mesh);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.DIRT, 2));
        helper.assertTrue(mesh.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND).consumesAction(),
                "Hand sifting must start with dirt in the off hand");
        helper.assertValueEqual(player.getOffhandItem().getCount(), 1, "Hand sifting must take one input");
        mesh.getItem().finishUsingItem(mesh, helper.getLevel(), player);
        helper.assertValueEqual(mesh.getDamageValue(), 1, "Completing hand sifting should damage the mesh");
        helper.succeed();
    }

    private static void powerSifter(GameTestHelper helper) {
        BlockPos motor = SIFTER.below();
        helper.setBlock(motor, AllBlocks.CREATIVE_MOTOR.get(), Direction.UP);
        helper.getBlockEntity(motor, CreativeMotorBlockEntity.class).generatedSpeed.setValue(128);
    }

    private static ResourceHandler<ItemResource> itemHandler(GameTestHelper helper) {
        return helper.getLevel().getCapability(Capabilities.Item.BLOCK, helper.absolutePos(SIFTER), Direction.UP);
    }
}
