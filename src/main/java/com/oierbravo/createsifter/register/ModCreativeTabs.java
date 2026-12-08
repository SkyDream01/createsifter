package com.oierbravo.createsifter.register;

import com.simibubi.create.AllCreativeModeTabs;
import com.simibubi.create.foundation.item.TagDependentIngredientItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.oierbravo.createsifter.ModConstants.MODID;

public class ModCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    static {
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("createsifter.itemGroup:main"))
                .withTabsBefore(AllCreativeModeTabs.PALETTES_CREATIVE_TAB.getId())
                .icon(ModBlocks.SIFTER::toStack)
                .displayItems((parameters, output) -> {
                    for (var entry : ModItems.entries()) {
                        Item item = entry.get();
                        if (item instanceof TagDependentIngredientItem dependent && dependent.shouldHide())
                            continue;
                        output.accept(item);
                    }
                }).build());
    }

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }
}
