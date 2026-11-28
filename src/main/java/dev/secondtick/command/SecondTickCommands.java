package dev.secondtick.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import qouteall.imm_ptl.core.api.PortalAPI;
import qouteall.imm_ptl.core.portal.Portal;

import java.util.List;
import java.util.UUID;

public final class SecondTickCommands {
    private static final double PORTAL_WIDTH = 0.125;
    private static final double PORTAL_HEIGHT = 2.0;
    private static final String PORTAL_TAG_PREFIX = "second_tick:slippage/";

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

        double bestScore = Double.MAX_VALUE;
        BlockPos bestWall = null;
        Direction bestFace = null;

        // Search a forward cone so the command does not depend on hitting one exact block.
        for (int x = origin.getX() - distance; x <= origin.getX() + distance; x++) {
            for (int y = origin.getY() - distance; y <= origin.getY() + distance; y++) {
                for (int z = origin.getZ() - distance; z <= origin.getZ() + distance; z++) {
                    BlockPos wall = new BlockPos(x, y, z);
                    if (!level.hasChunkAt(wall) || !level.hasChunkAt(wall.above())) continue;

                    BlockState lower = level.getBlockState(wall);
                    BlockState upper = level.getBlockState(wall.above());
                    if (lower.isAir() || upper.isAir()
                            || !lower.isSolidRender() || !upper.isSolidRender()) continue;

                    for (Direction face : Direction.Plane.HORIZONTAL) {
                        Vec3 surfaceCenter = new Vec3(
                                wall.getX() + 0.5 + face.getStepX() * 0.5,
                                wall.getY() + 1.0,
                                wall.getZ() + 0.5 + face.getStepZ() * 0.5
                        );
                        Vec3 delta = surfaceCenter.subtract(eye);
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

        Portal portal = new Portal(Portal.ENTITY_TYPE, level);
        Vec3 destination = new Vec3(
                bestWall.getX() + 0.5 - bestFace.getStepX() * 0.65,
                bestWall.getY() + 1.0,
                bestWall.getZ() + 0.5 - bestFace.getStepZ() * 0.65
        );

        double minY = bestWall.getY();
        double maxY = minY + PORTAL_HEIGHT;
        double inset = (1.0 - PORTAL_WIDTH) * 0.5;
        AABB portalArea = bestFace.getAxis() == Direction.Axis.X
                ? new AABB(bestWall.getX(), minY, bestWall.getZ() + inset,
                    bestWall.getX() + 1.0, maxY, bestWall.getZ() + 1.0 - inset)
                : new AABB(bestWall.getX() + inset, minY, bestWall.getZ(),
                    bestWall.getX() + 1.0 - inset, maxY, bestWall.getZ() + 1.0);

        // The portal is an entity on the wall surface. No world block is replaced.
        PortalAPI.setPortalOrthodoxShape(portal, bestFace, portalArea);
        // Keep the portal plane 3 mm outside the block face to prevent z-fighting.
        portal.setOriginPos(portal.getOriginPos().add(
                bestFace.getStepX() * 0.003, bestFace.getStepY() * 0.003, bestFace.getStepZ() * 0.003));
        portal.setDestinationDimension(level.dimension());
        portal.setDestination(destination);
        portal.setTeleportable(true);
        portal.setIsVisible(true);

        String portalTag = PORTAL_TAG_PREFIX + UUID.randomUUID();
        portal.portalTag = portalTag;
        Portal reverse = PortalAPI.createReversePortal(portal);
        reverse.portalTag = portalTag;

        boolean firstAdded = level.addFreshEntity(portal);
        boolean secondAdded = level.addFreshEntity(reverse);
        if (!firstAdded || !secondAdded) {
            if (firstAdded) portal.discard();
            if (secondAdded) reverse.discard();
            source.sendFailure(Component.translatable("commands.secondtick.anomaly.portal_failed"));
            return 0;
        }

        level.sendParticles(ParticleTypes.PORTAL,
                bestWall.getX() + 0.5, bestWall.getY() + 1.0, bestWall.getZ() + 0.5,
                28, 0.18, 0.55, 0.18, 0.025);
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

        List<Portal> nearby = level.getEntitiesOfClass(
                Portal.class, player.getBoundingBox().inflate(32.0),
                portal -> portal.portalTag != null && portal.portalTag.startsWith(PORTAL_TAG_PREFIX)
        );
        Portal nearest = nearby.stream()
                .min((a, b) -> Double.compare(
                        a.distanceToSqr(player), b.distanceToSqr(player)))
                .orElse(null);

        if (nearest == null) {
            source.sendFailure(Component.translatable("commands.secondtick.anomaly.not_found"));
            return 0;
        }

        String tag = nearest.portalTag;
        int removed = 0;
        for (Portal portal : nearby) {
            if (tag.equals(portal.portalTag)) {
                portal.discard();
                removed++;
            }
        }

        if (removed == 0) {
            source.sendFailure(Component.translatable("commands.secondtick.anomaly.not_found"));
            return 0;
        }

        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_BREAK,
                SoundSource.AMBIENT, 0.7F, 0.65F);
        source.sendSuccess(() -> Component.translatable("commands.secondtick.anomaly.removed"), false);
        return Command.SINGLE_SUCCESS;
    }
}
