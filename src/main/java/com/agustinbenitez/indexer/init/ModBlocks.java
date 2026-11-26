package com.agustinbenitez.indexer.init;

import com.agustinbenitez.indexer.IndexerMod;
import com.agustinbenitez.indexer.block.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;

public class ModBlocks {
    
    public static final Block INDEXER_CONTROLLER = register("indexer_controller",
            IndexerControllerBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .requiresCorrectToolForDrops()
                    .strength(1.2f, 2.0f)
                    .sound(SoundType.METAL));

    public static final Block INDEXER_PIPE = register("indexer_pipe",
            IndexerPipeBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .strength(0.2f, 0.1f)
                    .sound(SoundType.METAL)
                    .pushReaction(PushReaction.BLOCK)
                    .isViewBlocking((state, level, pos) -> state.getValue(IndexerPipeBlock.DISGUISED))
                    .isSuffocating((state, level, pos) -> state.getValue(IndexerPipeBlock.DISGUISED))
                    .isRedstoneConductor((state, level, pos) -> state.getValue(IndexerPipeBlock.DISGUISED)));

    public static final Block INDEXER_CONNECTOR = register("indexer_connector",
            IndexerConnectorBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .requiresCorrectToolForDrops()
                    .strength(1.2f, 2.0f)
                    .sound(SoundType.METAL));

    public static final Block DROP_BOX = register("drop_box",
            DropBoxBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .requiresCorrectToolForDrops()
                    .strength(1.2f, 2.0f)
                    .sound(SoundType.METAL));

    public static final Block EXTRACTOR = register("extractor",
            ExtractorBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .requiresCorrectToolForDrops()
                    .strength(1.2f, 2.0f)
                    .sound(SoundType.METAL));

    public static final Block INDEXER_MANAGER = register("indexer_manager",
            IndexerManagerBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .requiresCorrectToolForDrops()
                    .strength(1.2f, 2.0f)
                    .sound(SoundType.METAL));

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, IndexerMod.id(name));
        Block block = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.BLOCK, key, block);
    }

    public static void register() {
        // Just to load the class
    }
}
