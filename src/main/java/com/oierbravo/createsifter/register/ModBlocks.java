package com.oierbravo.createsifter.register;

import com.oierbravo.createsifter.content.contraptions.components.sifter.andesite.SifterBlock;
import com.oierbravo.createsifter.content.contraptions.components.sifter.brass.BrassSifterBlock;
import com.simibubi.create.foundation.data.SharedProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.oierbravo.createsifter.ModConstants.MODID;

public class ModBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);

    public static final DeferredBlock<SifterBlock> SIFTER =
            BLOCKS.registerBlock("sifter", SifterBlock::new, ModBlocks::sifterProperties);
    public static final DeferredBlock<BrassSifterBlock> BRASS_SIFTER =
            BLOCKS.registerBlock("brass_sifter", BrassSifterBlock::new, () ->
                    sifterProperties().isRedstoneConductor((state, level, pos) -> false));

    public static final DeferredBlock<Block> DUST = registerSandLike("dust");
    public static final DeferredBlock<Block> CRUSHED_NETHERRACK = registerSandLike("crushed_netherrack");
    public static final DeferredBlock<Block> CRUSHED_END_STONE = registerSandLike("crushed_end_stone");
    public static final DeferredBlock<Block> CRUSHED_BASALT = registerSandLike("crushed_basalt");

    private static BlockBehaviour.Properties sifterProperties() {
        return BlockBehaviour.Properties.ofFullCopy(SharedProperties.stone()).mapColor(MapColor.METAL).noOcclusion();
    }

    private static DeferredBlock<Block> registerSandLike(String name) {
        return BLOCKS.registerSimpleBlock(name, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.SAND).mapColor(MapColor.SAND));
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
