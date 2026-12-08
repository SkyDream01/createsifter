package com.oierbravo.createsifter.content.contraptions.components.sifter.andesite;

import com.oierbravo.createsifter.content.contraptions.components.meshes.IAdvancedMesh;
import com.oierbravo.createsifter.content.contraptions.components.meshes.IMesh;
import com.oierbravo.createsifter.content.contraptions.components.sifter.AbstractSifterBlockEntity;
import com.oierbravo.createsifter.register.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class SifterBlockEntity extends AbstractSifterBlockEntity {
    public SifterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SIFTER.get(), pos, state);
    }

    @Override
    protected boolean isValidMesh(ItemStack stack) {
        return stack.getItem() instanceof IMesh && !(stack.getItem() instanceof IAdvancedMesh);
    }
}
