package com.oierbravo.createsifter.content.contraptions.components.meshes;

import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipe;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipeInput;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipeManager;
import com.oierbravo.createsifter.infrastucture.config.MConfigs;
import com.oierbravo.createsifter.register.ModItemComponents;
import com.simibubi.create.AllSoundEvents;
import net.createmod.catnip.api.math.VecHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;

import java.util.List;

public abstract class AbstractMesh extends Item implements IMesh {
    protected AbstractMesh(Properties properties) {
        super(properties.enchantable(20));
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.UNBREAKING);
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.UNBREAKING) && super.supportsEnchantment(stack, enchantment);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack mesh = player.getItemInHand(hand);
        if (mesh.has(ModItemComponents.MESH_SIFTING)) {
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }

        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack offered = player.getItemInHand(otherHand);
        if (!recipes(player, offered, mesh).isEmpty()) {
            mesh.set(ModItemComponents.MESH_SIFTING, new MeshItemComponent(offered.split(1)));
            player.startUsingItem(hand);
            return InteractionResult.SUCCESS;
        }

        Vec3 hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE).getLocation();
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(hit, hit).inflate(1))) {
            if (!item.isAlive() || item.distanceTo(player) > 3 || recipes(player, item.getItem(), mesh).isEmpty())
                continue;

            mesh.set(ModItemComponents.MESH_SIFTING, new MeshItemComponent(item.getItem().copyWithCount(1)));
            if (!level.isClientSide()) {
                ItemStack remainder = item.getItem().copyWithCount(item.getItem().getCount() - 1);
                if (remainder.isEmpty())
                    item.discard();
                else
                    item.setItem(remainder);
            }
            player.startUsingItem(hand);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static List<SiftingRecipe> recipes(Player player, ItemStack input, ItemStack mesh) {
        Level level = player.level();
        boolean waterlogged = level.getFluidState(player.blockPosition()).is(FluidTags.WATER);
        return SiftingRecipeManager.forHand(level, player.blockPosition(), new SiftingRecipeInput(input, mesh), waterlogged);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack mesh, Level level, LivingEntity entity) {
        MeshItemComponent sifted = mesh.get(ModItemComponents.MESH_SIFTING);
        if (!(entity instanceof Player player) || sifted == null)
            return mesh;

        mesh.remove(ModItemComponents.MESH_SIFTING);
        ItemStack input = sifted.item();
        if (level.isClientSide()) {
            for (int i = 0; i < 20; i++)
                spawnParticle(level, entity, input);
            return mesh;
        }

        List<SiftingRecipe> recipes = recipes(player, input, mesh);
        if (recipes.isEmpty()) {
            player.getInventory().placeItemBackInInventory(input, Prediction.SERVER_ONLY);
            return mesh;
        }

        for (SiftingRecipe recipe : recipes) {
            for (ItemStack result : recipe.rollResults(level.getRandom())) {
                if (player instanceof FakePlayer)
                    player.drop(result, false, Prediction.SERVER_ONLY);
                else
                    player.getInventory().placeItemBackInInventory(result, Prediction.SERVER_ONLY);
            }
        }
        if (MConfigs.server().mesh.useMeshDurabilityWithHand.get())
            mesh.hurtAndBreak(1, entity, entity.getUsedItemHand());
        return mesh;
    }

    @Override
    public boolean releaseUsing(ItemStack mesh, Level level, LivingEntity entity, int timeLeft) {
        MeshItemComponent held = mesh.remove(ModItemComponents.MESH_SIFTING);
        if (!(entity instanceof Player player) || held == null)
            return false;
        if (!level.isClientSide())
            player.getInventory().placeItemBackInInventory(held.item(), Prediction.SERVER_ONLY);
        return true;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        MeshItemComponent held = stack.get(ModItemComponents.MESH_SIFTING);
        if (!level.isClientSide() || held == null)
            return;

        spawnParticle(level, entity, held.item());
        if ((entity.getTicksUsingItem() - 6) % 7 == 0)
            entity.playSound(AllSoundEvents.SANDING_SHORT.getMainEvent(), .9f, 1f);
    }

    private static void spawnParticle(Level level, LivingEntity entity, ItemStack input) {
        Vec3 position = entity.getEyePosition().add(entity.getLookAngle().scale(.5));
        Vec3 motion = VecHelper.offsetRandomly(Vec3.ZERO, level.getRandom(), .125f);
        level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, input.getItem()),
                position.x, position.y, position.z, motion.x, motion.y, motion.z);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.EAT;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }
}
