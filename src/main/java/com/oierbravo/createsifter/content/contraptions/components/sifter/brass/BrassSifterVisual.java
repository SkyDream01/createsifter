package com.oierbravo.createsifter.content.contraptions.components.sifter.brass;

import com.oierbravo.createsifter.register.ModPartials;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.minecraft.core.Direction;

public class BrassSifterVisual extends SingleAxisRotatingVisual<BrassSifterBlockEntity> {
    public BrassSifterVisual(VisualizationContext context, BrassSifterBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick, Direction.UP, ModPartials.cog(ModPartials.BRASS_SIFTER_COG_MODEL));
    }
}
