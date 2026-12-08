package com.oierbravo.createsifter.compat.viewer;

import com.oierbravo.createsifter.register.ModBlocks;
import com.oierbravo.createsifter.register.ModPartials;
import net.createmod.catnip.api.client.animation.AnimationTickHolder;
import net.createmod.catnip.api.client.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.level.material.Fluids;

public final class SifterAnimation {
    private SifterAnimation() {}

    public static void draw(GuiGraphicsExtractor graphics, int x, int y, boolean brass, boolean waterlogged) {
        var block = brass ? ModBlocks.BRASS_SIFTER.get() : ModBlocks.SIFTER.get();
        var models = Minecraft.getInstance().getModelManager();
        var cog = models.getStandaloneModel(brass ? ModPartials.BRASS_SIFTER_COG_MODEL : ModPartials.SIFTER_COG_MODEL);
        var mesh = models.getStandaloneModel(brass ? ModPartials.BRASS_SIFTER_MESH_MODEL : ModPartials.SIFTER_MESH_MODEL);
        float angle = AnimationTickHolder.getRenderTime() * 8 % 360;
        GuiGameElement.beginModelBatch(22.5f, 22.5f, 0);
        try {
            if (cog != null)
                GuiGameElement.of(cog).at(x, y).rotateBlock(0, angle, 0).scale(22).submit(graphics);
            GuiGameElement.of(block.defaultBlockState()).at(x, y).scale(22).submit(graphics);
            if (mesh != null)
                GuiGameElement.of(mesh).at(x, y).atLocal(0, .98f, 0).scale(22).submit(graphics);
            if (waterlogged)
                GuiGameElement.of(Fluids.WATER).at(x, y).atLocal(.01f, .01f, -.01f).scale(22).submit(graphics);
        } finally {
            GuiGameElement.endModelBatch(graphics);
        }
    }
}
