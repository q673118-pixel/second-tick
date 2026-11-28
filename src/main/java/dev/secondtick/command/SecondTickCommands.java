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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class SecondTickCommands {
    private SecondTickCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("secondtick")
                        .then(Commands.literal("help")
                                .executes(context -> help(context.getSource())))
                        .then(Commands.literal("version")
                                .executes(context -> {
                                    context.getSource().sendSuccess(
                                            () -> Component.translatable("commands.secondtick.version"),
                                            false
                                    );
                                    return Command.SINGLE_SUCCESS;
                                }))
                        .then(Commands.literal("debug")
                                .executes(SecondTickCommands::debug))
                        .then(Commands.literal("anomaly")
                                .then(Commands.literal("list")
                                        .executes(context -> {
                                            context.getSource().sendSuccess(
                                                    () -> Component.translatable("commands.secondtick.anomaly.list"),
                                                    false
                                            );
                                            return Command.SINGLE_SUCCESS;
                                        }))
                                .then(Commands.literal("place")
                                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                        .executes(context -> place(context, 8))
                                        .then(Commands.argument("distance", IntegerArgumentType.integer(2, 32))
                                                .executes(context -> place(
                                                        context,
                                                        IntegerArgumentType.getInteger(context, "distance")
                                                ))))
                                .then(Commands.literal("spawn")
                                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                        .then(Commands.literal("slippage")
                                                .executes(context -> place(context, 8))
                                                .then(Commands.argument("distance", IntegerArgumentType.integer(2, 32))
                                                        .executes(context -> place(
                                                                context,
                                                                IntegerArgumentType.getInteger(context, "distance")
                                                        )))))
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

        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            source.sendFailure(Component.translatable("commands.secondtick.debug.no_target"));
            return 0;
        }

        BlockPos pos = blockHit.getBlockPos();
        BlockState state = source.getLevel().getBlockState(pos);
        String blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        source.sendSuccess(() -> Component.translatable(
                "commands.secondtick.debug.result",
                blockId, pos.getX(), pos.getY(), pos.getZ()
        ), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int place(CommandContext<CommandSourceStack> context, int distance)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = source.getLevel();

        HitResult hit = player.pick(distance, 0.0F, false);
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            source.sendFailure(Component.translatable("commands.secondtick.anomaly.no_surface"));
            return 0;
        }

        Direction face = blockHit.getDirection();
        if (face.getAxis() == Direction.Axis.Y) {
            source.sendFailure(Component.translatable("commands.secondtick.anomaly.vertical_surface"));
            return 0;
        }

        BlockPos lower = blockHit.getBlockPos();
        BlockPos upper = lower.above();
        BlockState lowerState = level.getBlockState(lower);
        BlockState upperState = level.getBlockState(upper);

        if (lowerState.isAir() || upperState.isAir()
                || !lowerState.isSolidRender()
                || !upperState.isSolidRender()) {
            source.sendFailure(Component.translatable("commands.secondtick.anomaly.invalid_surface"));
            return 0;
        }

        Direction.Axis axis = face.getAxis() == Direction.Axis.X
                ? Direction.Axis.X
                : Direction.Axis.Z;
        BlockState slippage = ModBlocks.SLIPPAGE.defaultBlockState()
                .setValue(SlippageBlock.AXIS, axis);

        level.setBlock(lower, slippage, 3);
        level.setBlock(upper, slippage, 3);

        if (level.getBlockEntity(lower) instanceof SlippageBlockEntity lowerEntity) {
            lowerEntity.setOriginalState(lowerState);
        }
        if (level.getBlockEntity(upper) instanceof SlippageBlockEntity upperEntity) {
            upperEntity.setOriginalState(upperState);
        }

        level.sendParticles(ParticleTypes.PORTAL,
                lower.getX() + 0.5, lower.getY() + 1.0, lower.getZ() + 0.5,
                24, 0.18, 0.45, 0.18, 0.02);
        level.playSound(null, lower, SoundEvents.AMETHYST_BLOCK_CHIME,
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
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            source.sendFailure(Component.translatable("commands.secondtick.anomaly.no_target"));
            return 0;
        }

        BlockPos hitPos = blockHit.getBlockPos();
        if (!level.getBlockState(hitPos).is(ModBlocks.SLIPPAGE)) {
            source.sendFailure(Component.translatable("commands.secondtick.anomaly.not_found"));
            return 0;
        }

        BlockPos lower = hitPos;
        if (level.getBlockState(hitPos.below()).is(ModBlocks.SLIPPAGE)) {
            lower = hitPos.below();
        }
        BlockPos upper = lower.above();

        restoreOriginal(level, lower);
        if (level.getBlockState(upper).is(ModBlocks.SLIPPAGE)) {
            restoreOriginal(level, upper);
        }

        level.playSound(null, lower, SoundEvents.AMETHYST_BLOCK_BREAK,
                SoundSource.AMBIENT, 0.7F, 0.65F);
        source.sendSuccess(() -> Component.translatable("commands.secondtick.anomaly.removed"), false);
        return Command.SINGLE_SUCCESS;
    }

    private static void restoreOriginal(ServerLevel level, BlockPos pos) {
        BlockState restored = Blocks.AIR.defaultBlockState();
        if (level.getBlockEntity(pos) instanceof SlippageBlockEntity entity) {
            restored = entity.getOriginalState();
        }
        level.setBlock(pos, restored, 3);
    }
}
