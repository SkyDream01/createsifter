package com.oierbravo.createsifter.compat.kubejs;

import com.oierbravo.createsifter.content.contraptions.components.meshes.Mesh;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

public class MeshItemBuilder extends SifterMeshItemBuilder {
    public MeshItemBuilder(Identifier id) {
        super(id);
    }

    @Override
    public Item createObject() {
        return new Mesh(createItemProperties());
    }
}
