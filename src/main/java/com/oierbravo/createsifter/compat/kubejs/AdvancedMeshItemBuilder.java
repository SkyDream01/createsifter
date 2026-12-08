package com.oierbravo.createsifter.compat.kubejs;

import com.oierbravo.createsifter.content.contraptions.components.meshes.AdvancedMesh;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

public class AdvancedMeshItemBuilder extends SifterMeshItemBuilder {
    public AdvancedMeshItemBuilder(Identifier id) {
        super(id);
    }

    @Override
    public Item createObject() {
        return new AdvancedMesh(createItemProperties());
    }
}
