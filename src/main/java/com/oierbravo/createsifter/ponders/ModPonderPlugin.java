package com.oierbravo.createsifter.ponders;

import com.oierbravo.createsifter.ModConstants;
import com.oierbravo.createsifter.register.ModBlocks;
import net.createmod.ponder.api.client.registration.PonderPlugin;
import net.createmod.ponder.api.client.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.client.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.Identifier;

import static com.simibubi.create.infrastructure.ponder.AllCreatePonderTags.KINETIC_APPLIANCES;

public class ModPonderPlugin implements PonderPlugin {
    @Override
    public String getModId() {
        return ModConstants.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {
        helper.forComponents(ModBlocks.SIFTER.getId(), ModBlocks.BRASS_SIFTER.getId())
                .addStoryBoard("sifter", SifterScenes::sifter);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<Identifier> helper) {
        helper.addToTag(KINETIC_APPLIANCES).add(ModBlocks.SIFTER.getId()).add(ModBlocks.BRASS_SIFTER.getId());
    }
}
