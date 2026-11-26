package com.agustinbenitez.indexer.client;

import com.agustinbenitez.indexer.block.IndexerPipeBlock;

import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public class DisguisedPipeBlockStateModel extends WrapperBlockStateModel {

    public DisguisedPipeBlockStateModel(BlockStateModel wrapped) {
        super(wrapped);
    }

    @Nullable
    private static BlockState getDisguise(BlockAndTintGetter level, BlockPos pos) {
        if (level == null || pos == null) {
            return null;
        }
        Object data = level.getBlockEntityRenderData(pos);
        if (data instanceof BlockState disguise
                && !disguise.isAir()
                && !(disguise.getBlock() instanceof IndexerPipeBlock)) {
            return disguise;
        }
        return null;
    }

    private static BlockStateModel getDisguiseModel(BlockState disguise) {
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(disguise);
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state,
                          RandomSource random, Predicate<Direction> cullTest) {
        BlockState disguise = getDisguise(level, pos);
        if (disguise != null) {
            getDisguiseModel(disguise).emitQuads(emitter, level, pos, disguise, random, cullTest);
            return;
        }
        super.emitQuads(emitter, level, pos, state, random, cullTest);
    }

    @Override
    @Nullable
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        BlockState disguise = getDisguise(level, pos);
        if (disguise != null) {
            Object innerKey = getDisguiseModel(disguise).createGeometryKey(level, pos, disguise, random);
            return innerKey == null ? null : new DisguisedGeometryKey(disguise, innerKey);
        }
        return super.createGeometryKey(level, pos, state, random);
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        BlockState disguise = getDisguise(level, pos);
        if (disguise != null) {
            return getDisguiseModel(disguise).particleMaterial(level, pos, disguise);
        }
        return super.particleMaterial(level, pos, state);
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        BlockState disguise = getDisguise(level, pos);
        if (disguise != null) {
            return getDisguiseModel(disguise).materialFlags(level, pos, disguise, random);
        }
        return super.materialFlags(level, pos, state, random);
    }

    @Override
    public boolean hasMaterialFlag(BlockAndTintGetter level, BlockPos pos, BlockState state,
                                   RandomSource random, int flag) {
        BlockState disguise = getDisguise(level, pos);
        if (disguise != null) {
            return getDisguiseModel(disguise).hasMaterialFlag(level, pos, disguise, random, flag);
        }
        return super.hasMaterialFlag(level, pos, state, random, flag);
    }

    private record DisguisedGeometryKey(BlockState disguise, Object innerKey) {
    }
}
