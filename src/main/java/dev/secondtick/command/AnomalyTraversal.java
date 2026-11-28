package dev.secondtick.command;

import dev.secondtick.block.SlippageBlock;
import dev.secondtick.block.entity.SlippageBlockEntity;
import dev.secondtick.registry.ModBlocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class AnomalyTraversal {
    private static final Map<UUID, Integer> COOLDOWNS = new HashMap<>();

    private AnomalyTraversal() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            COOLDOWNS.replaceAll((id, ticks) -> ticks - 1);
            COOLDOWNS.values().removeIf(ticks -> ticks <= 0);

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (COOLDOWNS.containsKey(player.getUUID())) continue;
                BlockPos center = player.blockPosition();
                boolean crossed = false;

                for (BlockPos pos : BlockPos.betweenClosed(
                        center.offset(-2, -2, -2), center.offset(2, 2, 2))) {
                    BlockState state = player.level().getBlockState(pos);
                    if (!state.is(ModBlocks.SLIPPAGE)
                            || state.getValue(SlippageBlock.HALF) != DoubleBlockHalf.LOWER) continue;
                    if (!(player.level().getBlockEntity(pos) instanceof SlippageBlockEntity be)
                            || !be.getOriginalState().isAir()) continue;

                    Direction normal = state.getValue(SlippageBlock.FACING);
                    BlockPos wall = pos.relative(normal.getOpposite());
                    if (!player.level().getBlockState(wall).isSolidRender()
                            || !player.level().getBlockState(wall.above()).isSolidRender()) continue;

                    double planeX = wall.getX() + 0.5 + normal.getStepX() * 0.5;
                    double planeZ = wall.getZ() + 0.5 + normal.getStepZ() * 0.5;
                    double signed = (player.getX() - planeX) * normal.getStepX()
                            + (player.getZ() - planeZ) * normal.getStepZ();
                    double across = normal.getAxis() == Direction.Axis.X
                            ? Math.abs(player.getZ() - (wall.getZ() + 0.5))
                            : Math.abs(player.getX() - (wall.getX() + 0.5));

                    if (Math.abs(signed) > 0.48 || across > 0.43
                            || player.getY() < wall.getY() - 0.05
                            || player.getY() + player.getBbHeight() > wall.getY() + 2.05) continue;

                    double direction = signed >= 0 ? -1.65 : 1.65;
                    player.teleportTo(player.getX() + normal.getStepX() * direction,
                            player.getY(),
                            player.getZ() + normal.getStepZ() * direction);
                    COOLDOWNS.put(player.getUUID(), 10);
                    crossed = true;
                    break;
                }
                if (crossed) continue;
            }
        });
    }
}
