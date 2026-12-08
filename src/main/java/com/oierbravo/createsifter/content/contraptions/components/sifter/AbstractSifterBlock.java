package com.oierbravo.createsifter.content.contraptions.components.sifter;

import com.oierbravo.createsifter.content.contraptions.components.meshes.IMesh;
import com.oierbravo.createsifter.register.ModShapes;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.item.ItemHelper;
import net.createmod.catnip.api.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class AbstractSifterBlock<BE extends AbstractSifterBlockEntity> extends KineticBlock
        implements IBE<BE>, ICogWheel, SimpleWaterloggedBlock {
    protected AbstractSifterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return ModShapes.SIFTER;
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hitResult) {
        if (stack.getItem() instanceof IMesh) {
            BE sifter = getBlockEntity(level, pos);
            if (sifter == null || !sifter.isValidMesh(stack))
                return InteractionResult.PASS;
            if (!level.isClientSide())
                sifter.tryToInsertMesh(stack, player);
            return InteractionResult.SUCCESS;
        }
        return stack.isEmpty() ? takeContents(level, pos, player) : InteractionResult.PASS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                                BlockHitResult hitResult) {
        return player.getMainHandItem().isEmpty() ? takeContents(level, pos, player) : InteractionResult.PASS;
    }

    private InteractionResult takeContents(Level level, BlockPos pos, Player player) {
        if (level.isClientSide())
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, sifter -> {
            var output = sifter.getOutputInventory();
            boolean tookOutput = false;
            for (int slot = 0; slot < output.getSlots(); slot++) {
                ItemStack stack = output.extractItem(slot, Integer.MAX_VALUE, false);
                if (stack.isEmpty())
                    continue;
                player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
                tookOutput = true;
            }
            if (!tookOutput) {
                ItemStack input = sifter.getInputInventory().extractItem(0, Integer.MAX_VALUE, false);
                if (!input.isEmpty())
                    player.getInventory().placeItemBackInInventory(input, Prediction.SERVER_ONLY);
            }
            if (sifter.getInputItemStack().isEmpty() && player.isShiftKeyDown() && sifter.hasMesh())
                sifter.removeMesh(player);
            sifter.notifyUpdate();
        });
        return InteractionResult.SUCCESS;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (level.isClientSide() || !(entity instanceof ItemEntity item) || !item.isAlive())
            return;

        for (BlockPos candidate : Iterate.hereAndBelow(entity.blockPosition())) {
            if (!(level.getBlockEntity(candidate) instanceof AbstractSifterBlockEntity sifter) || !sifter.hasMesh())
                continue;
            ItemStack remainder = sifter.getInputInventory().insertItem(0, item.getItem(), false);
            if (remainder.getCount() != item.getItem().getCount()) {
                if (remainder.isEmpty())
                    item.discard();
                else
                    item.setItem(remainder);
                sifter.notifyUpdate();
            }
            return;
        }
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,
                context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        if (state.getValue(BlockStateProperties.WATERLOGGED))
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighbor, random);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.WATERLOGGED);
    }
}
