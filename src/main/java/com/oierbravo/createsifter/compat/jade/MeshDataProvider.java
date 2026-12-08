package com.oierbravo.createsifter.compat.jade;

import com.oierbravo.createsifter.content.contraptions.components.sifter.AbstractSifterBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public class MeshDataProvider implements IServerDataProvider<BlockAccessor> {
    static final String MESH = "sifter.mesh";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof AbstractSifterBlockEntity sifter && sifter.hasMesh())
            data.putString(MESH, sifter.getMeshItemStack().getHoverName().getString());
    }

    @Override
    public Identifier getUid() {
        return SifterPlugin.SIFTER_DATA;
    }
}
