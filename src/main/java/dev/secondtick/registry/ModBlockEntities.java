package dev.secondtick.registry;

import dev.secondtick.SecondTick;
import dev.secondtick.block.entity.SlippageBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    public static final BlockEntityType<SlippageBlockEntity> SLIPPAGE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            SecondTick.id("slippage"),
            FabricBlockEntityTypeBuilder.create(SlippageBlockEntity::new, ModBlocks.SLIPPAGE).build()
    );

    private ModBlockEntities() {
    }

    public static void initialize() {
        // Loads this class and registers its block entity types.
    }
}
