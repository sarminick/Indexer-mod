package com.agustinbenitez.indexer.client;

import com.agustinbenitez.indexer.block.IndexerPipeBlock;
import com.agustinbenitez.indexer.block.entity.IndexerPipeBlockEntity;
import com.agustinbenitez.indexer.init.ModItems;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class DisguisedPipeOverlayRenderer {
    private static final double HIGHLIGHT_RADIUS_SQR = 16.0 * 16.0;
    private static final Map<ResourceKey<Level>, Set<BlockPos>> DISGUISED_PIPES = new ConcurrentHashMap<>();

    private DisguisedPipeOverlayRenderer() {
    }

    public static void onPipeUpdated(@Nullable Level level, @Nullable BlockPos pos) {
        if (level == null || pos == null) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof IndexerPipeBlockEntity pipeBE && pipeBE.hasDisguise()) {
            DISGUISED_PIPES.computeIfAbsent(level.dimension(), ignored -> ConcurrentHashMap.newKeySet())
                    .add(pos.immutable());
        } else {
            onPipeRemoved(level, pos);
        }
    }

    public static void onPipeRemoved(@Nullable Level level, @Nullable BlockPos pos) {
        if (level == null || pos == null) {
            return;
        }
        Set<BlockPos> positions = DISGUISED_PIPES.get(level.dimension());
        if (positions != null) {
            positions.remove(pos);
        }
    }

    public static void extractHighlights(LevelExtractionContext context, @Nullable HitResult hitResult) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        if (!mc.player.getMainHandItem().is(ModItems.INDEXER_PIPE_ITEM)
                && !mc.player.getOffhandItem().is(ModItems.INDEXER_PIPE_ITEM)) {
            return;
        }

        ClientLevel level = context.level();
        Set<BlockPos> positions = DISGUISED_PIPES.get(level.dimension());
        if (positions == null || positions.isEmpty()) {
            return;
        }

        Vec3 camPos = context.camera().position();
        GizmoStyle pipeStyle = GizmoStyle.strokeAndFill(0xCC38D6FF, 1.5f, 0x3338D6FF);

        try (Gizmos.TemporaryCollection ignored = mc.levelExtractor.collectPerFrameMainThreadGizmos()) {
            for (BlockPos pos : positions) {
                if (pos.distToCenterSqr(camPos) > HIGHLIGHT_RADIUS_SQR || !level.isLoaded(pos)) {
                    continue;
                }
                BlockState state = level.getBlockState(pos);
                if (!(state.getBlock() instanceof IndexerPipeBlock) || !state.getValue(IndexerPipeBlock.DISGUISED)) {
                    positions.remove(pos);
                    continue;
                }

                boolean targeted = hitResult instanceof BlockHitResult bhr && bhr.getBlockPos().equals(pos);
                Gizmos.cuboid(pos, 0.002f, GizmoStyle.stroke(
                        targeted ? 0xEE55F0FF : 0x8838D6FF,
                        targeted ? 2.0f : 1.25f));

                double x = pos.getX();
                double y = pos.getY();
                double z = pos.getZ();
                AABB core = new AABB(x + 0.375, y + 0.375, z + 0.375, x + 0.625, y + 0.625, z + 0.625);
                Gizmos.cuboid(core, pipeStyle).setAlwaysOnTop();

                for (Direction dir : Direction.values()) {
                    if (state.getValue(IndexerPipeBlock.getPropertyForDirection(dir))) {
                        Gizmos.cuboid(armForDirection(x, y, z, dir), pipeStyle).setAlwaysOnTop();
                    }
                }
            }
        }
    }

    private static AABB armForDirection(double x, double y, double z, Direction dir) {
        return switch (dir) {
            case NORTH -> new AABB(x + 0.375, y + 0.375, z, x + 0.625, y + 0.625, z + 0.375);
            case SOUTH -> new AABB(x + 0.375, y + 0.375, z + 0.625, x + 0.625, y + 0.625, z + 1.0);
            case WEST -> new AABB(x, y + 0.375, z + 0.375, x + 0.375, y + 0.625, z + 0.625);
            case EAST -> new AABB(x + 0.625, y + 0.375, z + 0.375, x + 1.0, y + 0.625, z + 0.625);
            case DOWN -> new AABB(x + 0.375, y, z + 0.375, x + 0.625, y + 0.375, z + 0.625);
            case UP -> new AABB(x + 0.375, y + 0.625, z + 0.375, x + 0.625, y + 1.0, z + 0.625);
        };
    }
}
