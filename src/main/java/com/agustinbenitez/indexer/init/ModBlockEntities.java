package com.agustinbenitez.indexer.init;

import com.agustinbenitez.indexer.IndexerMod;
import com.agustinbenitez.indexer.block.entity.DropBoxBlockEntity;
import com.agustinbenitez.indexer.block.entity.ExtractorBlockEntity;
import com.agustinbenitez.indexer.block.entity.IndexerControllerBlockEntity;
import com.agustinbenitez.indexer.block.entity.IndexerConnectorBlockEntity;
import com.agustinbenitez.indexer.block.entity.IndexerManagerBlockEntity;
import com.agustinbenitez.indexer.block.entity.IndexerPipeBlockEntity;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities {

    // Entidad de bloque para el controlador del indexador
    public static final BlockEntityType<IndexerControllerBlockEntity> INDEXER_CONTROLLER = register("indexer_controller",
            FabricBlockEntityTypeBuilder.create(IndexerControllerBlockEntity::new, ModBlocks.INDEXER_CONTROLLER).build());

    // Entidad de bloque para el conector del indexador
    public static final BlockEntityType<IndexerConnectorBlockEntity> INDEXER_CONNECTOR = register("indexer_connector",
            FabricBlockEntityTypeBuilder.create(IndexerConnectorBlockEntity::new, ModBlocks.INDEXER_CONNECTOR).build());
            
    // Entidad de bloque para el DropBox
    public static final BlockEntityType<DropBoxBlockEntity> DROP_BOX = register("drop_box",
            FabricBlockEntityTypeBuilder.create(DropBoxBlockEntity::new, ModBlocks.DROP_BOX).build());
            
    // Entidad de bloque para el Extractor
    public static final BlockEntityType<ExtractorBlockEntity> EXTRACTOR = register("extractor",
            FabricBlockEntityTypeBuilder.create(ExtractorBlockEntity::new, ModBlocks.EXTRACTOR).build());
            
    // Entidad de bloque para el Manager
    public static final BlockEntityType<IndexerManagerBlockEntity> INDEXER_MANAGER = register("indexer_manager",
            FabricBlockEntityTypeBuilder.create(IndexerManagerBlockEntity::new, ModBlocks.INDEXER_MANAGER).build());

    // Entidad de bloque para la tubería (camuflaje)
    public static final BlockEntityType<IndexerPipeBlockEntity> INDEXER_PIPE = register("indexer_pipe",
            FabricBlockEntityTypeBuilder.create(IndexerPipeBlockEntity::new, ModBlocks.INDEXER_PIPE).build());

    private static <T extends BlockEntityType<?>> T register(String name, T blockEntityType) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, IndexerMod.id(name), blockEntityType);
    }

    public static void register() {
        // Just to load class
    }
}
