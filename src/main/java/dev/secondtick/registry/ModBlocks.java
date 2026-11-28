package dev.secondtick.registry;

import dev.secondtick.SecondTick;
import dev.secondtick.block.SlippageBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    private static final ResourceKey<Block> SLIPPAGE_KEY =
            ResourceKey.create(Registries.BLOCK, SecondTick.id("slippage"));

    public static final Block SLIPPAGE = Registry.register(
            BuiltInRegistries.BLOCK,
            SLIPPAGE_KEY,
            new SlippageBlock(
                    BlockBehaviour.Properties.of()
                            .setId(SLIPPAGE_KEY)
                            .noCollision()
                            .noOcclusion()
                            .strength(0.0F)
            )
    );

    private ModBlocks() {
    }

    public static void initialize() {
        // Loads this class and registers its blocks.
    }
}
