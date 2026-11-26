package com.agustinbenitez.indexer.block;

import com.agustinbenitez.indexer.block.entity.IndexerControllerBlockEntity;
import com.agustinbenitez.indexer.block.entity.IndexerPipeBlockEntity;
import com.agustinbenitez.indexer.init.ModBlocks;
import com.agustinbenitez.indexer.init.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

public class IndexerPipeBlock extends Block implements EntityBlock {
    // Propiedades para las conexiones en cada dirección y estado de camuflaje
    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    public static final BooleanProperty DISGUISED = BooleanProperty.create("disguised");

    // Formas para cada segmento de la tubería
    private static final VoxelShape CORE_SHAPE = Block.box(6, 6, 6, 10, 10, 10);
    private static final VoxelShape NORTH_SHAPE = Block.box(6, 6, 0, 10, 10, 6);
    private static final VoxelShape EAST_SHAPE = Block.box(10, 6, 6, 16, 10, 10);
    private static final VoxelShape SOUTH_SHAPE = Block.box(6, 6, 10, 10, 10, 16);
    private static final VoxelShape WEST_SHAPE = Block.box(0, 6, 6, 6, 10, 10);
    private static final VoxelShape UP_SHAPE = Block.box(6, 10, 6, 10, 16, 10);
    private static final VoxelShape DOWN_SHAPE = Block.box(6, 0, 6, 10, 6, 10);

    public IndexerPipeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .setValue(UP, false)
                .setValue(DOWN, false)
                .setValue(DISGUISED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN, DISGUISED);
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IndexerPipeBlockEntity(pos, state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return getConnectionState(context.getLevel(), context.getClickedPos());
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this) && !level.isClientSide()) {
            notifyNearbyControllers(level, pos);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean isMoving) {
        BlockState newState = getConnectionState(level, pos, state.getValue(DISGUISED));
        if (!newState.equals(state)) {
            level.setBlock(pos, newState, Block.UPDATE_ALL);
            // Notificar a los controladores cercanos solo cuando cambian las conexiones de la tubería
            notifyNearbyControllers(level, pos);
        }
    }

    /**
     * Notifies nearby controllers and connectors when a pipe connection changes.
     */
    public void notifyNearbyControllers(Level level, BlockPos pos) {
        if (level.isClientSide()) return;

        // Buscar controladores en un radio de 16 bloques
        int searchRadius = 16;
        for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int y = -searchRadius; y <= searchRadius; y++) {
                for (int z = -searchRadius; z <= searchRadius; z++) {
                    BlockPos checkPos = pos.offset(x, y, z);
                    BlockEntity blockEntity = level.getBlockEntity(checkPos);

                    if (blockEntity instanceof IndexerControllerBlockEntity controller) {
                        controller.markNetworkChanged();
                        // Solo necesitamos notificar a un controlador, ya que cada uno gestionará su propia red
                        return;
                    }
                }
            }
        }

        // También notificar a conectores cercanos para que actualicen su estado de conexión
        notifyNearbyConnectors(level, pos);
    }

    private void notifyNearbyConnectors(Level level, BlockPos pos) {
        if (level.isClientSide()) return;

        // Buscar conectores en un radio de 16 bloques
        int searchRadius = 16;
        for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int y = -searchRadius; y <= searchRadius; y++) {
                for (int z = -searchRadius; z <= searchRadius; z++) {
                    BlockPos checkPos = pos.offset(x, y, z);
                    BlockState blockState = level.getBlockState(checkPos);

                    if (blockState.getBlock() instanceof IndexerConnectorBlock) {
                        // Verificar si el estado de conexión del conector ha cambiado
                        boolean isConnected = IndexerConnectorBlock.isConnectedToController(level, checkPos);
                        if (blockState.getValue(IndexerConnectorBlock.CONNECTED) != isConnected) {
                            level.setBlock(checkPos, blockState.setValue(IndexerConnectorBlock.CONNECTED, isConnected), Block.UPDATE_ALL);
                        }
                    }
                }
            }
        }
    }

    /**
     * Computes pipe connections while preserving the given disguised flag.
     */
    public BlockState getConnectionState(Level level, BlockPos pos, boolean disguised) {
        boolean north = canConnectTo(level, pos, Direction.NORTH);
        boolean east = canConnectTo(level, pos, Direction.EAST);
        boolean south = canConnectTo(level, pos, Direction.SOUTH);
        boolean west = canConnectTo(level, pos, Direction.WEST);
        boolean up = canConnectTo(level, pos, Direction.UP);
        boolean down = canConnectTo(level, pos, Direction.DOWN);

        return this.defaultBlockState()
                .setValue(NORTH, north)
                .setValue(EAST, east)
                .setValue(SOUTH, south)
                .setValue(WEST, west)
                .setValue(UP, up)
                .setValue(DOWN, down)
                .setValue(DISGUISED, disguised);
    }

    private BlockState getConnectionState(Level level, BlockPos pos) {
        return getConnectionState(level, pos, false);
    }

    private boolean canConnectTo(Level level, BlockPos pos, Direction direction) {
        BlockPos neighborPos = pos.relative(direction);
        BlockState neighborState = level.getBlockState(neighborPos);
        Block neighborBlock = neighborState.getBlock();

        return neighborBlock == this ||
                neighborBlock == ModBlocks.INDEXER_CONTROLLER ||
                neighborBlock == ModBlocks.INDEXER_CONNECTOR ||
                neighborBlock == ModBlocks.INDEXER_MANAGER ||
                neighborBlock == ModBlocks.DROP_BOX ||
                neighborBlock == ModBlocks.EXTRACTOR;
    }

    public static BooleanProperty getPropertyForDirection(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH;
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case UP -> UP;
            case DOWN -> DOWN;
        };
    }

    /**
     * Returns whether a block state can safely act as a solid opaque full-cube pipe disguise.
     */
    public static boolean isValidDisguise(@Nullable BlockState candidate, BlockGetter level, BlockPos pos) {
        if (candidate == null || candidate.isAir()) {
            return false;
        }
        Block block = candidate.getBlock();
        if (block instanceof IndexerPipeBlock
                || block instanceof EntityBlock
                || candidate.hasBlockEntity()
                || block instanceof FallingBlock) {
            return false;
        }
        if (candidate.getDestroySpeed(level, pos) < 0.0F || candidate.isSignalSource()) {
            return false;
        }
        return candidate.canOcclude()
                && candidate.isSolidRender()
                && candidate.isCollisionShapeFullBlock(level, pos);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(DISGUISED)) {
            return Shapes.block();
        }
        VoxelShape shape = CORE_SHAPE;

        if (state.getValue(NORTH)) {
            shape = Shapes.or(shape, NORTH_SHAPE);
        }
        if (state.getValue(EAST)) {
            shape = Shapes.or(shape, EAST_SHAPE);
        }
        if (state.getValue(SOUTH)) {
            shape = Shapes.or(shape, SOUTH_SHAPE);
        }
        if (state.getValue(WEST)) {
            shape = Shapes.or(shape, WEST_SHAPE);
        }
        if (state.getValue(UP)) {
            shape = Shapes.or(shape, UP_SHAPE);
        }
        if (state.getValue(DOWN)) {
            shape = Shapes.or(shape, DOWN_SHAPE);
        }

        return shape;
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state) {
        return state.getValue(DISGUISED) ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return !state.getValue(DISGUISED);
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(DISGUISED) ? 0.2F : 1.0F;
    }

    @Override
    public BlockState getAppearance(BlockState state, BlockAndLightGetter level, BlockPos pos, Direction side,
                                    @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
        if (state.getValue(DISGUISED)) {
            Object renderData = level.getBlockEntityRenderData(pos);
            if (renderData instanceof BlockState disguise
                    && !disguise.isAir()
                    && !(disguise.getBlock() instanceof IndexerPipeBlock)) {
                return disguise;
            }
            if (level.getBlockEntity(pos) instanceof IndexerPipeBlockEntity pipeBE && pipeBE.hasDisguise()) {
                return pipeBE.getDisguiseState();
            }
        }
        return state;
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (state.getValue(DISGUISED)
                && level.getBlockEntity(pos) instanceof IndexerPipeBlockEntity pipeBE
                && pipeBE.hasDisguise()) {
            return pipeBE.getDisguiseState().getDestroyProgress(player, level, pos);
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                              @Nullable BlockEntity blockEntity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        if (!level.isClientSide()) {
            Block.popResource(level, pos, new ItemStack(this));
            if (blockEntity instanceof IndexerPipeBlockEntity pipeBE && pipeBE.hasDisguise()) {
                BlockState disguise = pipeBE.getDisguiseState();
                if (disguise != null && player.hasCorrectToolForDrops(disguise)) {
                    Block.dropResources(disguise, level, pos, null, player, tool);
                }
            }
        }
    }

    @Override
    protected void onExplosionHit(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion,
                                  BiConsumer<ItemStack, BlockPos> dropConsumer) {
        if (state.isAir() || explosion.getBlockInteraction() == Explosion.BlockInteraction.TRIGGER_BLOCK) {
            return;
        }
        BlockState disguise = (level.getBlockEntity(pos) instanceof IndexerPipeBlockEntity pipeBE && pipeBE.hasDisguise())
                ? pipeBE.getDisguiseState()
                : null;
        if (disguise != null && disguise.getBlock().getExplosionResistance() >= 1200.0F) {
            return;
        }
        if (this.dropFromExplosion(explosion)) {
            dropConsumer.accept(new ItemStack(this), pos);
            if (disguise != null) {
                for (ItemStack drop : Block.getDrops(disguise, level, pos, null)) {
                    dropConsumer.accept(drop, pos);
                }
            }
        }
        super.onExplosionHit(state, level, pos, explosion, dropConsumer);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        if (state.getValue(DISGUISED)
                && level.getBlockEntity(pos) instanceof IndexerPipeBlockEntity pipeBE
                && pipeBE.hasDisguise()) {
            return pipeBE.getDisguiseState().getCloneItemStack(level, pos, includeData);
        }
        return super.getCloneItemStack(level, pos, state, includeData);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (!level.getBlockState(pos).is(this)) {
            notifyNearbyControllers(level, pos);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    /**
     * Handles shift-right-click interactions for embedding, camouflaging, and extracting pipes.
     */
    public static InteractionResult handleUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
        if (player.isSpectator() || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        BlockPos pos = hitResult.getBlockPos();
        BlockState state = level.getBlockState(pos);
        ItemStack held = player.getItemInHand(hand);

        // Case A: Extract pipe with empty main hand from a disguised pipe
        if (hand == InteractionHand.MAIN_HAND
                && held.isEmpty()
                && state.getBlock() instanceof IndexerPipeBlock
                && state.getValue(DISGUISED)) {
            if (!level.mayInteract(player, pos)) {
                return InteractionResult.PASS;
            }
            if (level.getBlockEntity(pos) instanceof IndexerPipeBlockEntity pipeBE && pipeBE.hasDisguise()) {
                if (!level.isClientSide()) {
                    BlockState disguise = pipeBE.getDisguiseState();
                    level.setBlock(pos, disguise, Block.UPDATE_ALL);
                    if (!player.getAbilities().instabuild) {
                        player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.INDEXER_PIPE_ITEM));
                    }
                    level.playSound(null, pos, SoundType.METAL.getBreakSound(), SoundSource.BLOCKS, 0.8F, 1.2F);
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        // Case B: Camouflage an exposed pipe with a valid solid BlockItem
        if (state.getBlock() instanceof IndexerPipeBlock
                && !state.getValue(DISGUISED)
                && held.getItem() instanceof BlockItem blockItem
                && !(blockItem.getBlock() instanceof IndexerPipeBlock)) {
            BlockPlaceContext placeCtx = new BlockPlaceContext(player, hand, held, hitResult);
            BlockState candidate = blockItem.getBlock().getStateForPlacement(placeCtx);
            if (candidate == null) {
                candidate = blockItem.getBlock().defaultBlockState();
            }
            if (!isValidDisguise(candidate, level, pos)) {
                return InteractionResult.PASS;
            }
            if (!level.mayInteract(player, pos)) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide()) {
                BlockState disguisedPipe = state.setValue(DISGUISED, true);
                level.setBlock(pos, disguisedPipe, Block.UPDATE_ALL);
                if (level.getBlockEntity(pos) instanceof IndexerPipeBlockEntity pipeBE) {
                    pipeBE.setDisguiseState(candidate);
                }
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                level.playSound(null, pos, candidate.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }

        // Case C: Embed a pipe directly inside an existing valid solid block
        if (!(state.getBlock() instanceof IndexerPipeBlock)
                && held.is(ModItems.INDEXER_PIPE_ITEM)
                && isValidDisguise(state, level, pos)) {
            if (!level.mayInteract(player, pos)) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide()) {
                IndexerPipeBlock pipeBlock = (IndexerPipeBlock) ModBlocks.INDEXER_PIPE;
                BlockState pipeState = pipeBlock.getConnectionState(level, pos, true);
                level.setBlock(pos, pipeState, Block.UPDATE_ALL);
                if (level.getBlockEntity(pos) instanceof IndexerPipeBlockEntity pipeBE) {
                    pipeBE.setDisguiseState(state);
                }
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundType.METAL.getPlaceSound(), SoundSource.BLOCKS, 0.8F, 1.1F);
                pipeBlock.notifyNearbyControllers(level, pos);
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }
}
