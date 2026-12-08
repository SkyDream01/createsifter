package com.oierbravo.createsifter.content.contraptions.components.sifter.brass;

import com.oierbravo.createsifter.content.contraptions.components.meshes.IMesh;
import com.oierbravo.createsifter.content.contraptions.components.sifter.AbstractSifterBlockEntity;
import com.oierbravo.createsifter.infrastucture.config.MConfigs;
import com.oierbravo.createsifter.register.ModBlockEntities;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class BrassSifterBlockEntity extends AbstractSifterBlockEntity {
    private FilteringBehaviour filtering;

    public BrassSifterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BRASS_SIFTER.get(), pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        filtering = new FilteringBehaviour(this, new BrassSifterFilterSlotPositioning()).forRecipes();
        behaviours.add(filtering);
    }

    @Override
    protected int getOutputCapacity() {
        return MConfigs.server().brassSifter.outputCapacity.get();
    }

    @Override
    protected int getItemsPerCycle() {
        return MConfigs.server().brassSifter.itemsPerCycle.get();
    }

    @Override
    protected boolean acceptsOutput(ItemStack stack) {
        return filtering.test(stack);
    }

    @Override
    protected boolean isValidMesh(ItemStack stack) {
        return stack.getItem() instanceof IMesh;
    }

    @Override
    public boolean isAdvancedSifter() {
        return true;
    }
}
