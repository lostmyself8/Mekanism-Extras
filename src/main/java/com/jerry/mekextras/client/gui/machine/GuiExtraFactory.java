package com.jerry.mekextras.client.gui.machine;

import com.jerry.mekextras.client.gui.element.tab.ExtraGuiSortingTab;
import com.jerry.mekextras.common.tile.factory.TileEntityExtraFactory;
import com.jerry.mekextras.common.tile.factory.TileEntityExtraItemStackChemicalToItemStackFactory;
import com.jerry.mekextras.common.tile.factory.TileEntityExtraSawingFactory;

import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.client.gui.GuiConfigurableTile;
import mekanism.client.gui.element.bar.GuiChemicalBar;
import mekanism.client.gui.element.bar.GuiTankBar;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.inventory.warning.WarningTracker.WarningType;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import org.jetbrains.annotations.Nullable;

public class GuiExtraFactory extends GuiConfigurableTile<TileEntityExtraFactory<?>, MekanismTileContainer<TileEntityExtraFactory<?>>> {

    @Nullable
    private MekanismButton dumpButton;

    public GuiExtraFactory(MekanismTileContainer<TileEntityExtraFactory<?>> container, Inventory inv, Component title) {
        TileEntityExtraFactory<?> tile = container.getTileEntity();
        int index = tile.tier.ordinal();
        int extraHeight = tile.hasSecondaryResourceBar() ? 11 : tile instanceof TileEntityExtraSawingFactory ? 21 : 0;
        super(container, inv, title, DEFAULT_IMAGE_WIDTH + 72 + 38 * index, DEFAULT_IMAGE_HEIGHT + extraHeight);
        inventoryLabelY = tile.hasSecondaryResourceBar() ? 85 : tile instanceof TileEntityExtraSawingFactory ? 95 : 75;
        inventoryLabelX = 44 + 19 * index;
        titleLabelY = 4;
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new ExtraGuiSortingTab(this, tile));
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.energyContainer(), imageWidth - 12, 16, tile instanceof TileEntityExtraSawingFactory ? 73 : 52))
                .warning(WarningType.NOT_ENOUGH_ENERGY, tile.getWarningCheck(RecipeError.NOT_ENOUGH_ENERGY, 0));
        addRenderableWidget(new GuiEnergyTab(this, tile.energyContainer(), tile::getLastUsage));
        if (tile.hasSecondaryResourceBar()) {
            if (tile instanceof TileEntityExtraItemStackChemicalToItemStackFactory factory) {
                int index = tile.tier.ordinal();
                addRenderableWidget(new GuiChemicalBar(this, GuiTankBar.getProvider(factory.getChemicalTank(), tile.getChemicalTanks()), 7, 76,
                        210 + 38 * index, 4, true))
                        .warning(WarningType.NO_MATCHING_RECIPE, tile.getWarningCheck(RecipeError.NOT_ENOUGH_SECONDARY_INPUT, 0));
                dumpButton = addRenderableWidget(dumpButton(220 + 38 * index, 76));
            }
        }

        int baseX = 27;
        int baseXMult = 19;
        for (int i = 0; i < tile.tier.processes; i++) {
            int cacheIndex = i;
            addRenderableWidget(new GuiProgress(() -> tile.getScaledProgress(1, cacheIndex), ProgressType.DOWN, this, 4 + baseX + (i * baseXMult), 33))
                    .recipeViewerCategory(tile)
                    // Only can happen if recipes change because inputs are sanitized in the factory based on the output
                    .warning(WarningType.INPUT_DOESNT_PRODUCE_OUTPUT, tile.getWarningCheck(RecipeError.INPUT_DOESNT_PRODUCE_OUTPUT, cacheIndex));
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics) {
        renderTitleText(guiGraphics);
        renderInventoryText(guiGraphics, dumpButton == null ? getImageWidth() : dumpButton.getRelativeX());
    }

    // 或许之后会用到它
    // @Override
    // protected void addGenericTabs() {
    // super.addGenericTabs();
    // }
}
