package com.oierbravo.createsifter.content.contraptions.components.sifter.andesite;

import com.oierbravo.createsifter.register.ModPartials;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.minecraft.core.Direction;

public class SifterVisual extends SingleAxisRotatingVisual<SifterBlockEntity>{
    public SifterVisual(VisualizationContext context, SifterBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick, Direction.UP, ModPartials.cog(ModPartials.SIFTER_COG_MODEL));
    }
}
