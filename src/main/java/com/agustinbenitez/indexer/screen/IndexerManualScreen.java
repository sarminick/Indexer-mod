package com.agustinbenitez.indexer.screen;

import com.agustinbenitez.indexer.IndexerMod;
import com.agustinbenitez.indexer.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Pantalla GUI para el manual del Indexer.
 * Muestra instrucciones paso a paso con imágenes y permite navegar entre páginas.
 */
public class IndexerManualScreen extends Screen {
    // Constantes para la pantalla
    private static final int SCREEN_WIDTH = 271;
    private static final int SCREEN_HEIGHT = 180;
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath(IndexerMod.MOD_ID, "textures/gui/manual/manualgui.png");
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath(IndexerMod.MOD_ID, "textures/block/indexer_controller_top.png");
    private static final String WIKI_URL = "https://agustinbeniteez.github.io/Wikimods/mod/index.html?id=indexer&game=minecraft";
    private static final String WIKI_CRAFTS_URL = "https://agustinbeniteez.github.io/Wikimods/mod/index.html?id=indexer&game=minecraft&tab=crafts";
    
    // Botones de navegación
    private Button nextButton;
    private Button prevButton;
    private Button closeButton;
    private Button menuButton;
    private Button craftingButton;
    private Button tutorialButton;
    private Button wikiButton;
    
    // Estado de la pantalla
    private static final int IMAGE_PAGE_COUNT = 13;
    private int currentPage = 0;
    private final int totalPages = IMAGE_PAGE_COUNT + 2; // 13 páginas de imagen + 2 páginas de tuberías ocultas

    // Recursos para las imágenes de cada página
    private final Identifier[] pageImages = new Identifier[IMAGE_PAGE_COUNT];

    // Iconos reutilizables para páginas programáticas del manual (instanciados por pantalla)
    private final ItemStack pipeIcon = new ItemStack(ModItems.INDEXER_PIPE_ITEM);
    private final ItemStack stoneBricksIcon = new ItemStack(Items.STONE_BRICKS);
    private final ItemStack oakPlanksIcon = new ItemStack(Items.OAK_PLANKS);
    private final ItemStack pickaxeIcon = new ItemStack(Items.IRON_PICKAXE);
    
    // Estados de vista
    private enum ViewMode { MENU, TUTORIAL }
    private ViewMode currentView = ViewMode.MENU;
    
    // Splash del logo
    private boolean inSplash = true;
    private long splashEndMillis = 0L;

    // Texturas de botones del menú
    private static final Identifier MENU_CRAFT_TEXTURE = Identifier.fromNamespaceAndPath(IndexerMod.MOD_ID, "textures/gui/manual/menu/menucraft.png");
    private static final Identifier MENU_TUTORIAL_TEXTURE = Identifier.fromNamespaceAndPath(IndexerMod.MOD_ID, "textures/gui/manual/menu/menututorial.png");
    private static final Identifier MENU_WIKI_TEXTURE = Identifier.fromNamespaceAndPath(IndexerMod.MOD_ID, "textures/gui/manual/menu/menuwiki.png");

    // Posición/tamaño de botones del menú (para reutilizar)
    private int menuBtnWidth;
    private int menuBtnHeight;
    private int menuStartX;
    private int menuY;

    // Botón con textura para el menú
    private static class TexturedMenuButton extends Button {
        private final Identifier texture;
        public TexturedMenuButton(int x, int y, int width, int height, Component message, OnPress onPress, Identifier texture) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
            this.texture = texture;
        }
        @Override
        protected void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
            int x = this.getX();
            int y = this.getY();
            int w = this.getWidth();
            int h = this.getHeight();
            if (this.isHoveredOrFocused()) {
                int dw = (int)Math.round(w * 1.06);
                int dh = (int)Math.round(h * 1.06);
                int dx = x - (dw - w) / 2;
                int dy = y - (dh - h) / 2;
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, dx, dy, 0.0f, 0.0f, dw, dh, dw, dh);
                guiGraphics.fill(x, y, x + w, y + h, 0x66000000);
                guiGraphics.centeredText(Minecraft.getInstance().font, this.getMessage(), x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
            } else {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0f, 0.0f, w, h, w, h);
            }
        }
    }
    
    public IndexerManualScreen() {
        super(Component.translatable("item.indexer.indexer_manual"));
        
        // Initialize page images
        for (int i = 0; i < IMAGE_PAGE_COUNT; i++) {
            pageImages[i] = Identifier.fromNamespaceAndPath(IndexerMod.MOD_ID, "textures/gui/manual/manual" + (i + 1) + ".png");
        }
        this.splashEndMillis = System.currentTimeMillis() + 1000L;
    }
    
    @Override
    protected void init() {
        super.init();
        
        // Calcular posiciones centradas
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int leftPos = centerX - (SCREEN_WIDTH / 2);
        int topPos = centerY - (SCREEN_HEIGHT / 2);
        
        // Crear botones de navegación
        this.prevButton = Button.builder(
            Component.literal("<"),
            button -> previousPage()
        ).bounds(leftPos + 10, topPos + SCREEN_HEIGHT - 30, 20, 20).build();
        
        this.nextButton = Button.builder(
            Component.literal(">"),
            button -> nextPage()
        ).bounds(leftPos + SCREEN_WIDTH - 30, topPos + SCREEN_HEIGHT - 30, 20, 20).build();
        
        this.closeButton = Button.builder(
            Component.literal("X"),
            button -> this.onClose()
        ).bounds(leftPos + SCREEN_WIDTH - 25, topPos + 5, 20, 20).build();
        
        // Botón para volver al menú
        this.menuButton = Button.builder(
            Component.translatable("gui.indexer.manual.menu"),
            b -> switchToMenu()
        ).bounds(leftPos + 5, topPos + 5, 40, 20).build();
        
        // Botones del menú principal
        this.menuBtnWidth = 80;
        this.menuBtnHeight = 70;
        this.menuStartX = centerX - (menuBtnWidth * 3 + 20) / 2; // 3 botones + separaciones
        this.menuY = topPos + 60;
        this.craftingButton = new TexturedMenuButton(menuStartX, menuY, menuBtnWidth, menuBtnHeight, Component.translatable("gui.indexer.manual.crafting"), b -> openCraftsWiki(), MENU_CRAFT_TEXTURE);
        this.tutorialButton = new TexturedMenuButton(menuStartX + menuBtnWidth + 10, menuY, menuBtnWidth, menuBtnHeight, Component.translatable("gui.indexer.manual.tutorial"), b -> switchToTutorial(), MENU_TUTORIAL_TEXTURE);
        this.wikiButton = new TexturedMenuButton(menuStartX + (menuBtnWidth + 10) * 2, menuY, menuBtnWidth, menuBtnHeight, Component.translatable("gui.indexer.manual.wiki"), b -> openWiki(), MENU_WIKI_TEXTURE);
        
        // Añadir botones a la pantalla
        this.addRenderableWidget(prevButton);
        this.addRenderableWidget(nextButton);
        this.addRenderableWidget(closeButton);
        this.addRenderableWidget(menuButton);
        this.addRenderableWidget(craftingButton);
        this.addRenderableWidget(tutorialButton);
        this.addRenderableWidget(wikiButton);
        
        // Actualizar estado de los botones
        updateButtonStates();
        updateVisibilityForView();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, 0xA0000000);

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int leftPos = centerX - (SCREEN_WIDTH / 2);
        int topPos = centerY - (SCREEN_HEIGHT / 2);

        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0.0f, 0.0f, SCREEN_WIDTH, SCREEN_HEIGHT, SCREEN_WIDTH, SCREEN_HEIGHT);
    }
    
    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int leftPos = centerX - (SCREEN_WIDTH / 2);
        int topPos = centerY - (SCREEN_HEIGHT / 2);

        if (inSplash) {
            long now = System.currentTimeMillis();
            if (now < splashEndMillis) {
                int logoSize = 80;
                long elapsed = Math.max(0L, 1000L - (splashEndMillis - now));
                float angle = (elapsed * 180f) / 1000f;
                var pose = guiGraphics.pose();
                pose.pushMatrix();
                pose.translate(centerX, topPos + SCREEN_HEIGHT / 2f);
                pose.rotate((float) Math.toRadians(angle));
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, LOGO, -logoSize / 2, -logoSize / 2, 0.0f, 0.0f, logoSize, logoSize, logoSize, logoSize);
                pose.popMatrix();
                return;
            } else {
                inSplash = false;
                currentView = ViewMode.MENU;
                updateVisibilityForView();
            }
        }

        switch (currentView) {
            case MENU -> {
                String title = I18n.get("item.indexer.indexer_manual");
                guiGraphics.text(this.font, title, centerX - (this.font.width(title) / 2), topPos + 30, 0xFFFFFFFF, false);
            }
            case TUTORIAL -> {
                String pageText = (currentPage + 1) + "/" + totalPages;
                guiGraphics.text(this.font, pageText, centerX - (this.font.width(pageText) / 2), topPos + SCREEN_HEIGHT - 15, 0xFFFFFFFF, false);
                if (currentPage < IMAGE_PAGE_COUNT) {
                    try {
                        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, pageImages[currentPage], leftPos + 28, topPos + 30, 0.0f, 0.0f, 200, 120, 200, 120);
                    } catch (Exception e) {
                        guiGraphics.text(this.font, I18n.get("gui.indexer.manual.error_image"), leftPos + 28, topPos + 70, 0xFFFF0000, false);
                    }
                } else if (currentPage == IMAGE_PAGE_COUNT) {
                    renderHiddenPipesOverviewPage(guiGraphics, leftPos, topPos, centerX);
                } else {
                    renderHiddenPipesControlsPage(guiGraphics, leftPos, topPos, centerX);
                }
            }
        }

        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
    }
    
    /**
     * Advances to the next page
     */
    private void nextPage() {
        if (currentView == ViewMode.TUTORIAL) {
            if (currentPage < totalPages - 1) {
                currentPage++;
            }
        }
        updateButtonStates();
    }
    
    /**
     * Goes back to the previous page
     */
    private void previousPage() {
        if (currentView == ViewMode.TUTORIAL) {
            if (currentPage > 0) {
                currentPage--;
            }
        }
        updateButtonStates();
    }
    
    /**
     * Updates the state of navigation buttons
     */
    private void updateButtonStates() {
        if (currentView == ViewMode.TUTORIAL) {
            this.prevButton.active = currentPage > 0;
            this.nextButton.active = currentPage < totalPages - 1;
        } else {
            this.prevButton.active = false;
            this.nextButton.active = false;
        }
    }
    
    @Override
    public boolean isPauseScreen() {
        return false; // No pausar el juego cuando se muestra esta pantalla
    }
    
    // ---- Helpers de vista ----
    private void switchToMenu() {
        currentView = ViewMode.MENU;
        updateVisibilityForView();
    }
    private void switchToTutorial() {
        currentView = ViewMode.TUTORIAL;
        updateVisibilityForView();
    }
    private void openWiki() {
        this.minecraft.gui.setScreen(new ConfirmLinkScreen(accepted -> {
            if (accepted) {
                Util.getPlatform().openUri(WIKI_URL);
            }
            this.minecraft.gui.setScreen(this);
        }, WIKI_URL, true));
    }
    private void openCraftsWiki() {
        this.minecraft.gui.setScreen(new ConfirmLinkScreen(accepted -> {
            if (accepted) {
                Util.getPlatform().openUri(WIKI_CRAFTS_URL);
            }
            this.minecraft.gui.setScreen(this);
        }, WIKI_CRAFTS_URL, true));
    }
    private void updateVisibilityForView() {
        if (inSplash) {
            // Ocultar todo durante el splash
            this.prevButton.visible = false;
            this.nextButton.visible = false;
            this.menuButton.visible = false;
            this.craftingButton.visible = false;
            this.tutorialButton.visible = false;
            this.wikiButton.visible = false;
            return;
        }
        boolean isMenu = currentView == ViewMode.MENU;
        boolean isTutorial = currentView == ViewMode.TUTORIAL;
        // Navegación
        this.prevButton.visible = isTutorial;
        this.nextButton.visible = isTutorial;
        this.menuButton.visible = !isMenu; // mostrar volver al menú fuera del menú
        // Menú principal
        this.craftingButton.visible = isMenu;
        this.tutorialButton.visible = isMenu;
        this.wikiButton.visible = isMenu;
        updateButtonStates();
    }

    // ---- Páginas ilustradas de Tuberías Ocultas ----
    private void renderHiddenPipesOverviewPage(GuiGraphicsExtractor guiGraphics, int leftPos, int topPos, int centerX) {
        guiGraphics.centeredText(this.font, Component.translatable("gui.indexer.manual.pipes.title"), centerX, topPos + 11, 0xFF38D6FF);
        guiGraphics.centeredText(this.font, Component.translatable("gui.indexer.manual.pipes.subtitle"), centerX, topPos + 27, 0xFFBBBBBB);

        int cardX = leftPos + 16;
        renderOverviewCard(guiGraphics, cardX, topPos + 40, pipeIcon, stoneBricksIcon, stoneBricksIcon,
                "gui.indexer.manual.pipes.embed.title", "gui.indexer.manual.pipes.embed.desc");
        renderOverviewCard(guiGraphics, cardX, topPos + 89, oakPlanksIcon, pipeIcon, oakPlanksIcon,
                "gui.indexer.manual.pipes.cover.title", "gui.indexer.manual.pipes.cover.desc");

        guiGraphics.centeredText(this.font, Component.translatable("gui.indexer.manual.pipes.valid_note"), centerX, topPos + 138, 0xFF88A0B5);
    }

    private void renderHiddenPipesControlsPage(GuiGraphicsExtractor guiGraphics, int leftPos, int topPos, int centerX) {
        guiGraphics.centeredText(this.font, Component.translatable("gui.indexer.manual.pipes.controls_title"), centerX, topPos + 11, 0xFF38D6FF);

        int cardX = leftPos + 16;
        renderControlCard(guiGraphics, cardX, topPos + 27, stoneBricksIcon, true, pipeIcon, false,
                "gui.indexer.manual.pipes.extract.title", "gui.indexer.manual.pipes.extract.desc");
        renderControlCard(guiGraphics, cardX, topPos + 67, pickaxeIcon, false, stoneBricksIcon, false,
                "gui.indexer.manual.pipes.mine.title", "gui.indexer.manual.pipes.mine.desc");
        renderControlCard(guiGraphics, cardX, topPos + 107, pipeIcon, false, stoneBricksIcon, true,
                "gui.indexer.manual.pipes.xray.title", "gui.indexer.manual.pipes.xray.desc");
    }

    private void renderOverviewCard(GuiGraphicsExtractor guiGraphics, int x, int y,
                                    ItemStack firstIcon, ItemStack secondIcon, ItemStack resultBlockIcon,
                                    String titleKey, String descKey) {
        drawCard(guiGraphics, x, y, 239, 44);
        int iconY = y + 14;
        guiGraphics.item(firstIcon, x + 6, iconY);
        guiGraphics.text(this.font, "+", x + 25, y + 18, 0xFFAAAAAA, false);
        guiGraphics.item(secondIcon, x + 33, iconY);
        guiGraphics.text(this.font, "->", x + 51, y + 18, 0xFF38D6FF, false);
        drawDisguisedIcon(guiGraphics, resultBlockIcon, x + 63, iconY);

        guiGraphics.text(this.font, Component.translatable(titleKey), x + 86, y + 6, 0xFF38D6FF, false);
        drawWrappedText(guiGraphics, Component.translatable(descKey), x + 86, y + 17, 147, 3, 0xFFDDDDDD);
    }

    private void renderControlCard(GuiGraphicsExtractor guiGraphics, int x, int y,
                                   ItemStack leftIcon, boolean disguiseLeft,
                                   ItemStack rightIcon, boolean disguiseRight,
                                   String titleKey, String descKey) {
        drawCard(guiGraphics, x, y, 239, 36);
        int iconY = y + 10;
        if (disguiseLeft) {
            drawDisguisedIcon(guiGraphics, leftIcon, x + 8, iconY);
        } else {
            guiGraphics.item(leftIcon, x + 8, iconY);
        }
        guiGraphics.text(this.font, "->", x + 28, y + 14, 0xFF38D6FF, false);
        if (disguiseRight) {
            drawDisguisedIcon(guiGraphics, rightIcon, x + 41, iconY);
        } else {
            guiGraphics.item(rightIcon, x + 41, iconY);
        }

        guiGraphics.text(this.font, Component.translatable(titleKey), x + 64, y + 4, 0xFF38D6FF, false);
        drawWrappedText(guiGraphics, Component.translatable(descKey), x + 64, y + 15, 169, 2, 0xFFDDDDDD);
    }

    private void drawCard(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height) {
        guiGraphics.fill(x, y, x + width, y + height, 0xFF14181F);
        guiGraphics.outline(x, y, width, height, 0xFF2B3542);
    }

    private void drawDisguisedIcon(GuiGraphicsExtractor guiGraphics, ItemStack blockIcon, int x, int y) {
        guiGraphics.item(blockIcon, x, y);
        guiGraphics.outline(x - 1, y - 1, 18, 18, 0xFF38D6FF);
    }

    private void drawWrappedText(GuiGraphicsExtractor guiGraphics, Component text, int x, int y,
                                 int maxWidth, int maxLines, int color) {
        List<FormattedCharSequence> lines = this.font.split(text, maxWidth);
        int count = Math.min(lines.size(), maxLines);
        for (int i = 0; i < count; i++) {
            guiGraphics.text(this.font, lines.get(i), x, y + i * 9, color, false);
        }
    }
}
