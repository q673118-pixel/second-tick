package dev.secondtick.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.secondtick.block.SlippageBlock;
import dev.secondtick.block.entity.SlippageBlockEntity;
import dev.secondtick.registry.ModBlocks;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;

public final class SecondTickCommands {
    private SecondTickCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("secondtick")
                        .then(Commands.literal("help").executes(context -> help(context.getSource())))
                        .then(Commands.literal("version").executes(context -> {
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("commands.secondtick.version"), false);
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(Commands.literal("debug").executes(SecondTickCommands::debug))
                        .then(Commands.literal("anomaly")
                                .then(Commands.literal("list").executes(context -> {
                                    context.getSource().sendSuccess(
                                            () -> Component.translatable("commands.secondtick.anomaly.list"), false);
                                    return Command.SINGLE_SUCCESS;
                                }))
                                .then(Commands.literal("place")
                                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                        .executes(context -> place(context, 8))
                                        .then(Commands.argument("distance", IntegerArgumentType.integer(2, 32))
                                                .executes(context -> place(context,
                                                        IntegerArgumentType.getInteger(context, "distance")))))
                                .then(Commands.literal("spawn")
                                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                        .then(Commands.literal("slippage")
                                                .executes(context -> place(context, 8))
                                                .then(Commands.argument("distance", IntegerArgumentType.integer(2, 32))
                                                        .executes(context -> place(context,
                                                                IntegerArgumentType.getInteger(context, "distance"))))))
                                .then(Commands.literal("remove")
                                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                        .executes(SecondTickCommands::remove)))
                )
        );
    }

    private static int help(CommandSourceStack source) {
        source.sendSuccess(() -> Component.translatable("commands.secondtick.help"), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int debug(CommandContext<CommandSourceStack> context)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        HitResult hit = player.pick(16.0, 0.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            source.sendFailure(Component.translatable("commands.secondtick.debug.no_target"));
            return 0;
        }
        BlockPos pos = BlockPos.containing(hit.getLocation());
        BlockState state = source.getLevel().getBlockState(pos);
        String blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        source.sendSuccess(() -> Component.translatable(
                "commands.secondtick.debug.result", blockId, pos.getX(), pos.getY(), pos.getZ()), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int place(CommandContext<CommandSourceStack> context, int distance)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = source.getLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        BlockPos origin = player.blockPosition();
        int radius = distance;
        double bestScore = Double.MAX_VALUE;
        BlockPos bestWall = null;
        Direction bestFace = null;

        // Search a forward cone rather than requiring the crosshair to hit one exact block.
        for (int x = origin.getX() - radius; x <= origin.getX() + radius; x++) {
            for (int y = origin.getY() - radius; y <= origin.getY() + radius; y++) {
                for (int z = origin.getZ() - radius; z <= origin.getZ() + radius; z++) {
                    BlockPos wall = new BlockPos(x, y, z);
                    if (!level.hasChunkAt(wall) || !level.hasChunkAt(wall.above())) continue;
                    BlockState lowerState = level.getBlockState(wall);
                    BlockState upperState = level.getBlockState(wall.above());
                    if (lowerState.isAir() || upperState.isAir()
                            || !lowerState.isSolidRender() || !upperState.isSolidRender()) continue;

                    for (Direction face : Direction.Plane.HORIZONTAL) {
                        BlockPos markerLower = wall.relative(face);
                        BlockPos markerUpper = markerLower.above();
                        if (!level.hasChunkAt(markerLower) || !level.hasChunkAt(markerUpper)
                                || !level.getBlockState(markerLower).isAir()
                                || !level.getBlockState(markerUpper).isAir()) continue;

                        Vec3 target = new Vec3(wall.getX() + 0.5 + face.getStepX() * 0.5,
                                wall.getY() + 1.0,
                                wall.getZ() + 0.5 + face.getStepZ() * 0.5);
                        Vec3 delta = target.subtract(eye);
                        double dist = delta.length();
                        if (dist < 1.0 || dist > distance) continue;
                        double alignment = delta.normalize().dot(look);
                        if (alignment < 0.45) continue;
                        double score = dist + (1.0 - alignment) * 5.0;
                        if (score < bestScore) {
                            bestScore = score;
                            bestWall = wall;
                            bestFace = face;
                        }
                    }
                }
            }
        }

        if (bestWall == null || bestFace == null) {
            source.sendFailure(Component.translatable("commands.secondtick.anomaly.no_surface"));
            return 0;
        }

        BlockPos markerLower = bestWall.relative(bestFace);
        BlockPos markerUpper = markerLower.above();
        BlockState lowerMarker = ModBlocks.SLIPPAGE.defaultBlockState()
                .setValue(SlippageBlock.FACING, bestFace)
                .setValue(SlippageBlock.HALF, DoubleBlockHalf.LOWER);
        BlockState upperMarker = lowerMarker.setValue(SlippageBlock.HALF, DoubleBlockHalf.UPPER);

        // The marker occupies only the two air cells in front of the wall. The wall itself is untouched.
        level.setBlock(markerLower, lowerMarker, 3);
        level.setBlock(markerUpper, upperMarker, 3);
        if (level.getBlockEntity(markerLower) instanceof SlippageBlockEntity be) {
            be.setOriginalState(Blocks.AIR.defaultBlockState());
        }
        if (level.getBlockEntity(markerUpper) instanceof SlippageBlockEntity be) {
            be.setOriginalState(Blocks.AIR.defaultBlockState());
        }

        level.sendParticles(ParticleTypes.PORTAL,
                bestWall.getX() + 0.5, bestWall.getY() + 1.0, bestWall.getZ() + 0.5,
                24, 0.18, 0.45, 0.18, 0.02);
        level.playSound(null, bestWall, SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.AMBIENT, 0.8F, 0.55F);
        source.sendSuccess(() -> Component.translatable("commands.secondtick.anomaly.placed"), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int remove(CommandContext<CommandSourceStack> context)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = source.getLevel();
        HitResult hit = player.pick(8.0, 0.0F, false);
        BlockPos target = BlockPos.containing(hit.getLocation());
        BlockPos marker = null;
        double best = Double.MAX_VALUE;

        // The visible frame is non-colliding, so find its marker around the wall hit by the ray.
        for (BlockPos candidate : BlockPos.betweenClosed(target.offset(-1, -1, -1), target.offset(1, 2, 1))) {
            if (!level.getBlockState(candidate).is(ModBlocks.SLIPPAGE)) continue;
            double d = candidate.distToCenterSqr(player.position());
            if (d < best) {
                best = d;
                marker = candidate.immutable();
            }
        }
        if (marker == null) {
            source.sendFailure(Component.translatable("commands.secondtick.anomaly.not_found"));
            return 0;
        }

        BlockState markerState = level.getBlockState(marker);
        BlockPos lower = markerState.hasProperty(SlippageBlock.HALF)
                && markerState.getValue(SlippageBlock.HALF) == DoubleBlockHalf.UPPER
                ? marker.below() : marker;
        BlockPos upper = lower.above();
        removeMarker(level, lower);
        removeMarker(level, upper);

        level.playSound(null, lower, SoundEvents.AMETHYST_BLOCK_BREAK,
                SoundSource.AMBIENT, 0.7F, 0.65F);
        source.sendSuccess(() -> Component.translatable("commands.secondtick.anomaly.removed"), false);
        return Command.SINGLE_SUCCESS;
    }

    private static void removeMarker(ServerLevel level, BlockPos pos) {
        if (!level.getBlockState(pos).is(ModBlocks.SLIPPAGE)) return;
        BlockState restore = Blocks.AIR.defaultBlockState();
        if (level.getBlockEntity(pos) instanceof SlippageBlockEntity be) {
            BlockState old = be.getOriginalState();
            if (!old.isAir()) restore = old; // Compatibility with old worlds from pre-overlay builds.
        }
        level.setBlock(pos, restore, 3);
    }
}
