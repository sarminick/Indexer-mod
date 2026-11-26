package com.agustinbenitez.indexer.block.entity;

import com.agustinbenitez.indexer.block.IndexerPipeBlock;
import com.agustinbenitez.indexer.init.ModBlockEntities;
import com.agustinbenitez.indexer.util.ClientHooks;

import net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class IndexerPipeBlockEntity extends BlockEntity implements RenderDataBlockEntity {
    private static final String TAG_DISGUISE_STATE = "DisguiseState";

    @Nullable
    private BlockState disguiseState = null;

    public IndexerPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INDEXER_PIPE, pos, state);
    }

    @Nullable
    public BlockState getDisguiseState() {
        return this.disguiseState;
    }

    public boolean hasDisguise() {
        return this.disguiseState != null && !this.disguiseState.isAir();
    }

    public void setDisguiseState(@Nullable BlockState newState) {
        BlockState normalized = (newState == null || newState.isAir() || newState.getBlock() instanceof IndexerPipeBlock)
                ? null
                : newState;
        if (Objects.equals(this.disguiseState, normalized)) {
            return;
        }
        this.disguiseState = normalized;
        this.setChanged();

        if (this.level != null) {
            BlockState current = this.getBlockState();
            if (!this.level.isClientSide()) {
                if (current.getBlock() instanceof IndexerPipeBlock
                        && current.getValue(IndexerPipeBlock.DISGUISED) != hasDisguise()) {
                    BlockState updated = current.setValue(IndexerPipeBlock.DISGUISED, hasDisguise());
                    this.level.setBlock(this.worldPosition, updated, Block.UPDATE_ALL);
                    current = updated;
                }
                this.level.sendBlockUpdated(this.worldPosition, current, current, Block.UPDATE_ALL);
            } else {
                ClientHooks.onPipeRenderDataChanged.accept(this.level, this.worldPosition);
                this.level.sendBlockUpdated(this.worldPosition, current, current, Block.UPDATE_ALL);
            }
        }
    }

    @Override
    @Nullable
    public Object getRenderData() {
        return hasDisguise() ? this.disguiseState : null;
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (level != null && level.isClientSide() && hasDisguise()) {
            ClientHooks.onPipeRenderDataChanged.accept(level, this.worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (this.level != null && this.level.isClientSide()) {
            ClientHooks.onPipeRemoved.accept(this.level, this.worldPosition);
        }
        super.setRemoved();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (hasDisguise()) {
            output.store(TAG_DISGUISE_STATE, BlockState.CODEC, this.disguiseState);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        BlockState old = this.disguiseState;
        this.disguiseState = input.read(TAG_DISGUISE_STATE, BlockState.CODEC)
                .filter(s -> !s.isAir() && !(s.getBlock() instanceof IndexerPipeBlock))
                .orElse(null);

        if (this.level != null && this.level.isClientSide()) {
            ClientHooks.onPipeRenderDataChanged.accept(this.level, this.worldPosition);
            if (!Objects.equals(old, this.disguiseState)) {
                BlockState state = this.getBlockState();
                this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_ALL);
            }
        }
    }

    @Override
    @Nullable
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
}
