package dev.secondtick.block.entity;

import dev.secondtick.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class SlippageBlockEntity extends BlockEntity {
    private BlockState originalState = Blocks.AIR.defaultBlockState();

    public SlippageBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SLIPPAGE, pos, state);
    }

    public void setOriginalState(BlockState state) {
        this.originalState = state;
        setChanged();
    }

    public BlockState getOriginalState() {
        return originalState;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("OriginalState", BlockState.CODEC, originalState);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        originalState = input.read("OriginalState", BlockState.CODEC)
                .orElse(Blocks.AIR.defaultBlockState());
    }
}
