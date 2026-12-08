package com.oierbravo.createsifter.infrastucture.config;

import com.oierbravo.createsifter.register.ModBlocks;
import net.createmod.catnip.api.config.ConfigBase;
import net.minecraft.world.level.block.Block;

import java.util.function.DoubleSupplier;

public class ModStress extends ConfigBase {
    private final ConfigGroup impact = group(0, "impact", "Stress impact in Stress Units");
    private final ConfigFloat sifter = f(4, 0, "sifter");
    private final ConfigFloat brassSifter = f(16, 0, "brass_sifter");

    @Override
    public String getName() {
        return "stressValues.v1";
    }

    public DoubleSupplier getImpact(Block block) {
        if (block == ModBlocks.SIFTER.get())
            return sifter::getF;
        if (block == ModBlocks.BRASS_SIFTER.get())
            return brassSifter::getF;
        return null;
    }
}
