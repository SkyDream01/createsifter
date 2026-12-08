package com.oierbravo.createsifter.content.contraptions.components.sifter.andesite;

import com.oierbravo.createsifter.content.contraptions.components.sifter.AbstractSifterRenderer;
import com.oierbravo.createsifter.register.ModPartials;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class SifterRenderer extends AbstractSifterRenderer<SifterBlockEntity> {
    public SifterRenderer(BlockEntityRendererProvider.Context context) {
        super(context, ModPartials.SIFTER_COG_MODEL);
    }
}
