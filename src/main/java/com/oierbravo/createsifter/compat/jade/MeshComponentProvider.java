package com.oierbravo.createsifter.compat.jade;

import com.oierbravo.createsifter.ModLang;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class MeshComponentProvider implements IBlockComponentProvider {
    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        accessor.getServerData().getString(MeshDataProvider.MESH).ifPresent(mesh ->
                tooltip.add(ModLang.translate("tooltip.mesh", mesh).component().withStyle(ChatFormatting.GOLD)));
    }

    @Override
    public Identifier getUid() {
        return SifterPlugin.SIFTER_DATA;
    }
}
