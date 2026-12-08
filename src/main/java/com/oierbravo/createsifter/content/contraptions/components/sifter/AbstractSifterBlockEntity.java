package com.oierbravo.createsifter.content.contraptions.components.sifter;

import com.oierbravo.createsifter.ModLang;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipe;
import com.oierbravo.createsifter.content.contraptions.components.sifter.recipe.SiftingRecipeManager;
import com.oierbravo.createsifter.infrastucture.config.MConfigs;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import com.simibubi.create.foundation.item.ItemHandlerHelper;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.item.ItemStackHandler;
import com.simibubi.create.foundation.sound.SoundScapes;
import net.createmod.catnip.api.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Prediction;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class AbstractSifterBlockEntity extends KineticBlockEntity {
    private final ItemStackHandler inputInventory = new ItemStackHandler();
    private final ItemStackHandler outputInventory = new ItemStackHandler(getOutputCapacity());
    private final ItemStackHandler meshInventory = new ItemStackHandler() {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };
    private final SifterItemCapability itemCapability = new SifterItemCapability(this);
    private final List<ItemStack> pendingOutput = new ArrayList<>();

    private List<SiftingRecipe> activeRecipes = List.of();
    private int cycleTime;
    private int runningTicks;
    private int previousTicks;
    private UUID owner;
    private DeployerFakePlayer fakePlayer;

    protected AbstractSifterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected abstract boolean isValidMesh(ItemStack stack);

    protected int getOutputCapacity() {
        return MConfigs.server().sifter.outputCapacity.get();
    }

    protected int getItemsPerCycle() {
        return 1;
    }

    protected boolean acceptsOutput(ItemStack stack) {
        return true;
    }

    public boolean isAdvancedSifter() {
        return false;
    }

    public ItemStackHandler getInputInventory() {
        return inputInventory;
    }

    public ItemStackHandler getOutputInventory() {
        return outputInventory;
    }

    public ItemStackHandler getMeshInventory() {
        return meshInventory;
    }

    public SifterItemCapability getItemCapability() {
        return itemCapability;
    }

    public ItemStack getInputItemStack() {
        return inputInventory.getStackInSlot(0);
    }

    public ItemStack getMeshItemStack() {
        return meshInventory.getStackInSlot(0);
    }

    public boolean hasMesh() {
        return !getMeshItemStack().isEmpty();
    }

    public boolean isWaterlogged() {
        return getBlockState().getValue(BlockStateProperties.WATERLOGGED);
    }

    public float getAbsSpeed() {
        return Math.abs(getSpeed());
    }

    @Override
    public boolean isSpeedRequirementFulfilled() {
        return getAbsSpeed() >= MConfigs.server().sifter.minimumSpeed.getF();
    }

    public boolean isRunning() {
        return cycleTime > 0;
    }

    public float getProgress(float partialTick) {
        return isRunning() ? Mth.lerp(partialTick, previousTicks, runningTicks) / cycleTime : 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;

        int speed = getSpeed() == 0 ? 0 : (int) Mth.lerp(Mth.clamp(getAbsSpeed() / 512f, 0, 1), 1, 60);
        previousTicks = runningTicks;
        if (level.isClientSide()) {
            if (isRunning() && speed > 0) {
                runningTicks = Math.min(cycleTime, runningTicks + speed);
                showRunningEffects();
            }
            return;
        }

        if (!pendingOutput.isEmpty())
            flushPendingOutput();

        boolean powered = getBlockState().getOptionalValue(BlockStateProperties.POWERED).orElse(false);
        List<SiftingRecipe> recipes = !powered && speed > 0 && isSpeedRequirementFulfilled() && pendingOutput.isEmpty()
                ? SiftingRecipeManager.forMachine(this) : List.of();
        if (recipes.isEmpty()) {
            if (isRunning()) {
                cycleTime = runningTicks = previousTicks = 0;
                activeRecipes = List.of();
                notifyUpdate();
            }
            return;
        }

        if (!isRunning() || !activeRecipes.equals(recipes)) {
            // A cycle read from disk resumes against the current recipe set.
            if (!activeRecipes.isEmpty() || !isRunning())
                runningTicks = previousTicks = 0;
            activeRecipes = recipes;
            cycleTime = Math.max(1, recipes.stream().mapToInt(SiftingRecipe::processingTime).max().orElseThrow());
            notifyUpdate();
        }

        runningTicks += Math.min(speed, cycleTime - Math.min(runningTicks, cycleTime));
        if (runningTicks < cycleTime)
            return;
        completeCycle((ServerLevel) level);
        cycleTime = runningTicks = previousTicks = 0;
        activeRecipes = List.of();
        notifyUpdate();
    }

    private void completeCycle(ServerLevel serverLevel) {
        int count = Math.min(getInputItemStack().getCount(), getItemsPerCycle());
        inputInventory.extractItem(0, count, false);
        for (int i = 0; i < count; i++) {
            for (SiftingRecipe recipe : activeRecipes) {
                recipe.rollResults(serverLevel.getRandom()).stream().filter(this::acceptsOutput).forEach(pendingOutput::add);
            }
        }
        flushPendingOutput();
        if (MConfigs.server().mesh.useMeshDurabilityWithSifter.get()) {
            if (fakePlayer == null)
                fakePlayer = new DeployerFakePlayer(serverLevel, owner);
            ItemStack mesh = getMeshItemStack().copy();
            mesh.hurtAndBreak(1, serverLevel, fakePlayer, broken -> {});
            meshInventory.setStackInSlot(0, mesh);
        }
    }

    private void flushPendingOutput() {
        List<ItemStack> remaining = new ArrayList<>();
        boolean changed = false;
        for (ItemStack stack : pendingOutput) {
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(outputInventory, stack, false);
            if (!remainder.isEmpty())
                remaining.add(remainder);
            changed |= remainder.getCount() != stack.getCount();
        }
        if (changed) {
            pendingOutput.clear();
            pendingOutput.addAll(remaining);
            setChanged();
        }
    }

    private void showRunningEffects() {
        ItemStack input = getInputItemStack();
        if (input.isEmpty())
            return;
        float pitch = Mth.clamp(getAbsSpeed() / 256f + .45f, .85f, 1f);
        SoundScapes.play(SoundScapes.AmbienceGroup.MILLING, worldPosition, pitch);
        Vec3 rim = VecHelper.rotate(new Vec3(0, 0, .5), level.getRandom().nextFloat() * 360, Direction.Axis.Y);
        Vec3 pos = Vec3.atCenterOf(worldPosition).add(rim);
        Vec3 motion = VecHelper.offsetRandomly(Vec3.ZERO, level.getRandom(), 1 / 16f);
        level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, input.getItem()),
                pos.x, pos.y, pos.z, motion.x, motion.y, motion.z);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("InputInventory", inputInventory.serializeNBT(registries));
        tag.put("OutputInventory", outputInventory.serializeNBT(registries));
        tag.put("MeshInventory", meshInventory.serializeNBT(registries));
        tag.putBoolean("Running", isRunning());
        tag.putInt("Ticks", runningTicks);
        tag.putInt("CycleTime", cycleTime);
        if (owner != null)
            tag.store("Owner", UUIDUtil.CODEC, owner);
        if (!clientPacket && !pendingOutput.isEmpty())
            tag.store("PendingOutput", ItemStack.CODEC.listOf(), registries.createSerializationContext(NbtOps.INSTANCE), pendingOutput);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inputInventory.deserializeNBT(registries, tag.getCompoundOrEmpty("InputInventory"));
        outputInventory.deserializeNBT(registries, tag.getCompoundOrEmpty("OutputInventory"));
        meshInventory.deserializeNBT(registries, tag.getCompoundOrEmpty("MeshInventory"));
        cycleTime = tag.getBooleanOr("Running", false) ? tag.getIntOr("CycleTime", 0) : 0;
        previousTicks = runningTicks = Mth.clamp(tag.getIntOr("Ticks", 0), 0, cycleTime);
        owner = tag.read("Owner", UUIDUtil.CODEC).orElse(null);
        if (!clientPacket) {
            activeRecipes = List.of();
            pendingOutput.clear();
            pendingOutput.addAll(tag.read("PendingOutput", ItemStack.CODEC.listOf(),
                    registries.createSerializationContext(NbtOps.INSTANCE)).orElse(List.of()));
        }
    }

    public boolean tryToInsertMesh(ItemStack stack, Player player) {
        if (!isValidMesh(stack) || getMeshItemStack().is(stack.getItem()))
            return false;
        ItemStack previous = getMeshItemStack();
        meshInventory.setStackInSlot(0, stack.copyWithCount(1));
        if (!player.isCreative())
            stack.shrink(1);
        if (!previous.isEmpty())
            player.getInventory().placeItemBackInInventory(previous, Prediction.SERVER_ONLY);
        notifyUpdate();
        return true;
    }

    public void removeMesh(Player player) {
        player.getInventory().placeItemBackInInventory(meshInventory.extractItem(0, 1, false), Prediction.SERVER_ONLY);
        notifyUpdate();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level instanceof ServerLevel server) {
            ItemHelper.dropContents(server, pos, inputInventory);
            ItemHelper.dropContents(server, pos, meshInventory);
            ItemHelper.dropContents(server, pos, outputInventory);
            pendingOutput.forEach(stack -> Block.popResource(server, pos, stack));
        }
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean sneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, sneaking);
        if (hasMesh()) {
            ModLang.translate("tooltip.mesh", getMeshItemStack().getHoverName())
                    .style(ChatFormatting.GREEN).forGoggles(tooltip);
            added = true;
        }
        var missingRequirements = SiftingRecipeManager.missingRequirements(this);
        for (Component requirement : missingRequirements)
            ModLang.builder().add(requirement).style(ChatFormatting.RED).forGoggles(tooltip);
        return added || !missingRequirements.isEmpty();
    }
}
