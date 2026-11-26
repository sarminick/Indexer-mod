package com.agustinbenitez.indexer.client;

import com.agustinbenitez.indexer.block.IndexerPipeBlock;
import com.agustinbenitez.indexer.init.ModBlocks;
import com.agustinbenitez.indexer.init.ModMenuTypes;
import com.agustinbenitez.indexer.network.ContainerListUpdatePacket;
import com.agustinbenitez.indexer.network.ManagerItemsUpdatePacket;
import com.agustinbenitez.indexer.screen.DropBoxScreen;
import com.agustinbenitez.indexer.screen.IndexerConnectorScreen;
import com.agustinbenitez.indexer.screen.IndexerControllerNetworkScreen;
import com.agustinbenitez.indexer.screen.IndexerManagerScreen;
import com.agustinbenitez.indexer.util.ClientHooks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockTintsFactory;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class ClientSetup implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientHooks.openManualScreen = ClientSetup::openManualScreen;
        ClientHooks.openCustomTagFilterScreen = ClientSetup::openCustomTagFilterScreen;
        ClientHooks.openNameFilterScreen = ClientSetup::openNameFilterScreen;
        ClientHooks.openAttributeFilterScreen = ClientSetup::openAttributeFilterScreen;
        ClientHooks.sendToServer = ClientPlayNetworking::send;
        ClientHooks.onPipeRenderDataChanged = DisguisedPipeOverlayRenderer::onPipeUpdated;
        ClientHooks.onPipeRemoved = DisguisedPipeOverlayRenderer::onPipeRemoved;

        // Registrar la pantalla de red del controlador
        MenuScreens.register(ModMenuTypes.INDEXER_CONTROLLER_NETWORK_MENU, IndexerControllerNetworkScreen::new);
        // Registrar la pantalla del DropBox
        MenuScreens.register(ModMenuTypes.DROP_BOX_MENU, DropBoxScreen::new);
        // Registrar la pantalla del conector
        MenuScreens.register(ModMenuTypes.INDEXER_CONNECTOR_MENU, IndexerConnectorScreen::new);
        // Registrar la pantalla del Manager
        MenuScreens.register(ModMenuTypes.INDEXER_MANAGER_MENU, IndexerManagerScreen::new);

        // Register S2C Receivers
        ClientPlayNetworking.registerGlobalReceiver(ContainerListUpdatePacket.ID,
                ClientSetup::handleContainerListUpdate);
        ClientPlayNetworking.registerGlobalReceiver(ManagerItemsUpdatePacket.ID, ClientSetup::handleManagerItemsUpdate);

        // Wrap disguised pipe models so they render as the disguised block
        ModelLoadingPlugin.register(pluginContext ->
                pluginContext.modifyBlockModelAfterBake().register(ModelModifier.WRAP_PHASE, (model, context) -> {
                    BlockState state = context.state();
                    if (state.getBlock() instanceof IndexerPipeBlock && state.getValue(IndexerPipeBlock.DISGUISED)) {
                        return new DisguisedPipeBlockStateModel(model);
                    }
                    return model;
                }));

        // Forward block tints (e.g. grass/foliage) from the disguised block state
        BlockColorRegistry.register((state, level, pos, tints) -> {
            if (level != null
                    && pos != null
                    && state.getBlock() instanceof IndexerPipeBlock
                    && state.getValue(IndexerPipeBlock.DISGUISED)
                    && level.getBlockEntityRenderData(pos) instanceof BlockState disguise
                    && !disguise.isAir()
                    && !(disguise.getBlock() instanceof IndexerPipeBlock)) {
                List<BlockTintSource> sources = Minecraft.getInstance().getBlockColors().getTintSources(disguise);
                if (!sources.isEmpty()) {
                    for (BlockTintSource source : sources) {
                        tints.add(source.colorInWorld(disguise, level, pos));
                    }
                    return;
                }
                BlockTintsFactory factory = BlockColorRegistry.getFactory(disguise);
                if (factory != null) {
                    factory.collect(disguise, level, pos, tints);
                }
            }
        }, ModBlocks.INDEXER_PIPE);

        // Render subtle overlay for disguised pipes while holding an Indexer Pipe
        LevelExtractionEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register(DisguisedPipeOverlayRenderer::extractHighlights);
    }

    public static void openManualScreen() {
        net.minecraft.client.Minecraft.getInstance().gui
                .setScreen(new com.agustinbenitez.indexer.screen.IndexerManualScreen());
    }

    public static void openCustomTagFilterScreen(net.minecraft.world.item.ItemStack itemStack, int slotIndex) {
        net.minecraft.client.Minecraft.getInstance().gui.setScreen(
                new com.agustinbenitez.indexer.screen.CustomTagFilterScreen(itemStack, slotIndex));
    }

    public static void openNameFilterScreen(net.minecraft.world.item.ItemStack itemStack, int slotIndex) {
        net.minecraft.client.Minecraft.getInstance().gui.setScreen(
                new com.agustinbenitez.indexer.screen.NameFilterScreen(itemStack, slotIndex));
    }

    public static void openAttributeFilterScreen(net.minecraft.world.item.ItemStack itemStack, int slotIndex) {
        net.minecraft.client.Minecraft.getInstance().gui.setScreen(
                new com.agustinbenitez.indexer.screen.AttributeFilterScreen(itemStack, slotIndex));
    }

    public static void handleManagerItemsUpdate(ManagerItemsUpdatePacket payload,
            ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            net.minecraft.client.Minecraft mc = context.client();
            if (mc.gui.screen() instanceof IndexerManagerScreen screen) {
                screen.updateItemListFromServer(payload.entries());
            }
        });
    }

    public static void handleContainerListUpdate(ContainerListUpdatePacket payload,
            ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            net.minecraft.client.Minecraft mc = context.client();
            if (mc.gui.screen() instanceof IndexerControllerNetworkScreen screen) {
                screen.updateContainerListFromServer(payload.containers());
            }
        });
    }
}
