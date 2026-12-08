package com.oierbravo.createsifter.register;

import com.oierbravo.createsifter.content.contraptions.components.sifter.andesite.SifterBlockEntity;
import com.oierbravo.createsifter.content.contraptions.components.sifter.brass.BrassSifterBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static com.oierbravo.createsifter.ModConstants.MODID;

public class ModBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);

    public static final Supplier<BlockEntityType<SifterBlockEntity>> SIFTER = TYPES.register("sifter",
            () -> new BlockEntityType<>((pos, state) -> new SifterBlockEntity(pos, state), ModBlocks.SIFTER.get()));
    public static final Supplier<BlockEntityType<BrassSifterBlockEntity>> BRASS_SIFTER = TYPES.register("brass_sifter",
            () -> new BlockEntityType<>((pos, state) -> new BrassSifterBlockEntity(pos, state), ModBlocks.BRASS_SIFTER.get()));

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, SIFTER.get(), (sifter, side) -> sifter.getItemCapability());
        event.registerBlockEntity(Capabilities.Item.BLOCK, BRASS_SIFTER.get(), (sifter, side) -> sifter.getItemCapability());
    }
}
