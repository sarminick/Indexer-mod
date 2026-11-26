package com.agustinbenitez.indexer.screen;

import com.agustinbenitez.indexer.IndexerMod;
import com.agustinbenitez.indexer.inventory.IndexerConnectorMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class IndexerConnectorScreen extends AbstractContainerScreen<IndexerConnectorMenu> {
    private static final Identifier TEXTURE_BASE = Identifier.fromNamespaceAndPath(IndexerMod.MOD_ID, "textures/gui/menu_conector.png");
    private static final Identifier TEXTURE_LVL2 = Identifier.fromNamespaceAndPath(IndexerMod.MOD_ID, "textures/gui/menu_conector_lvl2.png");
    
    public IndexerConnectorScreen(IndexerConnectorMenu menu, Inventory playerInventory, Component title) {
        // Ajustar ancho según el número de slots de filtro (256 para textura LVL2)
        super(menu, playerInventory, title, (menu.getFilterSlots() == 18) ? 256 : 176, 166);
        this.inventoryLabelY = 74; // Posición de la etiqueta del inventario
        this.titleLabelY = 6; // Posición del título
    }
    
    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        
        // Seleccionar textura según niveles/slots del conector
        Identifier tex = (this.menu.getFilterSlots() == 18) ? TEXTURE_LVL2 : TEXTURE_BASE;
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);
    }
    
    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        // Se han eliminado las etiquetas de título e inventario
    }
}