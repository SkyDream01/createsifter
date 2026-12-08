package com.oierbravo.createsifter;

import com.oierbravo.createsifter.infrastucture.config.MConfigs;
import com.oierbravo.createsifter.infrastucture.data.ModDataGen;
import com.oierbravo.createsifter.register.ModBlockEntities;
import com.oierbravo.createsifter.register.ModBlocks;
import com.oierbravo.createsifter.register.ModCreativeTabs;
import com.oierbravo.createsifter.register.ModItemComponents;
import com.oierbravo.createsifter.register.ModItems;
import com.oierbravo.createsifter.register.ModRecipes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(ModConstants.MODID)
public class CreateSifter {
    public CreateSifter(IEventBus modBus, ModContainer container) {
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        ModBlockEntities.register(modBus);
        ModCreativeTabs.register(modBus);
        ModItemComponents.register(modBus);
        ModRecipes.register(modBus);
        MConfigs.register(container);

        modBus.addListener(ModBlockEntities::registerCapabilities);
        modBus.addListener(ModDataGen::gatherServerData);
        modBus.addListener(ModDataGen::gatherClientData);
        NeoForge.EVENT_BUS.addListener(ModRecipes::sync);
    }
}
