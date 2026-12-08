package com.oierbravo.createsifter.compat.kubejs;

import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import net.minecraft.world.item.ItemStack;

public final class ProcessingOutputBuilder {
    private ProcessingOutputBuilder() {}

    public static ProcessingOutput of(ItemStack stack) {
        return of(stack, 1);
    }

    public static ProcessingOutput of(ItemStack stack, float chance) {
        if (stack.isEmpty())
            throw new IllegalArgumentException("Processing output must contain an item");
        return new ProcessingOutput(stack, chance);
    }
}
