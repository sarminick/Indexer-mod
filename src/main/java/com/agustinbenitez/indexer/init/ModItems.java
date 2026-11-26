package com.agustinbenitez.indexer.init;

import com.agustinbenitez.indexer.IndexerMod;
import com.agustinbenitez.indexer.item.*;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.function.BiFunction;
import java.util.function.Function;

public class ModItems {

    // Block items
    public static final Item INDEXER_CONTROLLER_ITEM = registerBlockItem("indexer_controller",
            ModBlocks.INDEXER_CONTROLLER, IndexerControllerItem::new);

    public static final Item INDEXER_PIPE_ITEM = registerBlockItem("indexer_pipe",
            ModBlocks.INDEXER_PIPE, IndexerPipeItem::new);

    public static final Item INDEXER_CONNECTOR_ITEM = registerBlockItem("indexer_connector",
            ModBlocks.INDEXER_CONNECTOR, IndexerConnectorItem::new);
            
    public static final Item DROP_BOX_ITEM = registerBlockItem("drop_box",
            ModBlocks.DROP_BOX, BlockItem::new);
            
    public static final Item EXTRACTOR_ITEM = registerBlockItem("extractor",
            ModBlocks.EXTRACTOR, ExtractorItem::new);
    
    public static final Item INDEXER_MANAGER_ITEM = registerBlockItem("indexer_manager",
            ModBlocks.INDEXER_MANAGER, BlockItem::new);

    // Indexer Manual
    public static final Item INDEXER_MANUAL = registerItem("indexer_manual",
            IndexerManualItem::new, new Item.Properties().stacksTo(1));
            
    // Connector capacity upgrade (increases filter slots)
    public static final Item CONNECTOR_CAPACITY_UPGRADE = registerItem("connector_capacity_upgrade",
            ConnectorCapacityUpgradeItem::new, new Item.Properties().stacksTo(1).durability(5));

    // Transfer speed upgrades
    public static final Item TRANSFER_SPEED_UPGRADE_ZERO = registerItem("transfer_speed_upgrade_zero",
            props -> new TransferSpeedUpgradeItem(props, 0, 1), new Item.Properties().stacksTo(16));
            
    public static final Item TRANSFER_SPEED_UPGRADE_BASIC = registerItem("transfer_speed_upgrade_basic",
            props -> new TransferSpeedUpgradeItem(props, 1, 5), new Item.Properties().stacksTo(16));
            
    public static final Item TRANSFER_SPEED_UPGRADE_COPPER = registerItem("transfer_speed_upgrade_copper",
            props -> new TransferSpeedUpgradeItem(props, 2, 10), new Item.Properties().stacksTo(16));
            
    public static final Item TRANSFER_SPEED_UPGRADE_ADVANCED = registerItem("transfer_speed_upgrade_advanced",
            props -> new TransferSpeedUpgradeItem(props, 3, 20), new Item.Properties().stacksTo(16));
            
    public static final Item TRANSFER_SPEED_UPGRADE_ELITE = registerItem("transfer_speed_upgrade_elite",
            props -> new TransferSpeedUpgradeItem(props, 4, 64), new Item.Properties().stacksTo(16));
            
    public static final Item TRANSFER_SPEED_UPGRADE_DEFINITIVE = registerItem("transfer_speed_upgrade_definitive",
            props -> new TransferSpeedUpgradeItem(props, 5, 256), new Item.Properties().stacksTo(16));

    // Filter items
    public static final Item BASE_FILTER = registerItem("base_filter",
            BaseFilterItem::new, new Item.Properties().stacksTo(64));
            
    public static final Item TOOLS_FILTER = registerItem("tools_filter",
            ToolsFilterItem::new, new Item.Properties().stacksTo(64));
            
    public static final Item FOOD_FILTER = registerItem("food_filter",
            FoodFilterItem::new, new Item.Properties().stacksTo(64));
            
    public static final Item CUSTOM_TAG_BLOCKER = registerItem("custom_tag_blocker",
            CustomTagFilterItem::new, new Item.Properties().stacksTo(64));
    
    public static final Item FUEL_FILTER = registerItem("fuel_filter",
            FuelFilterItem::new, new Item.Properties());
            
    public static final Item ATTRIBUTE_FILTER = registerItem("attribute_filter",
            AttributeFilterItem::new, new Item.Properties().stacksTo(64));
            
    public static final Item NAME_FILTER = registerItem("name_filter",
            NameFilterItem::new, new Item.Properties().stacksTo(64));
            
    // Chip Manager
    public static final Item CHIP_MANAGER = registerItem("chip_manager",
            ChipManagerItem::new, new Item.Properties().stacksTo(64));

    // Screen
    public static final Item SCREEN_ITEM = registerItem("screen",
            ScreenItem::new, new Item.Properties().stacksTo(64));


    private static Item registerBlockItem(String name, Block block, BiFunction<Block, Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, IndexerMod.id(name));
        Item item = factory.apply(block, new Item.Properties().setId(key).useBlockDescriptionPrefix());
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    private static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, IndexerMod.id(name));
        Item item = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void register() {
        // Just to load class
    }
}
