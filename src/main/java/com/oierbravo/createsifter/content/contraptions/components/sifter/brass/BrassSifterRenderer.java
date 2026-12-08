package com.oierbravo.createsifter.content.contraptions.components.sifter.brass;

import com.oierbravo.createsifter.content.contraptions.components.sifter.AbstractSifterRenderer;
import com.oierbravo.createsifter.register.ModPartials;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class BrassSifterRenderer extends AbstractSifterRenderer<BrassSifterBlockEntity> {
    public BrassSifterRenderer(BlockEntityRendererProvider.Context context) {
        super(context, ModPartials.BRASS_SIFTER_COG_MODEL);
    }
}
