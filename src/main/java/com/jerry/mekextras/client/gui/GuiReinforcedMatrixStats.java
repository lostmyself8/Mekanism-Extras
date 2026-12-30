package com.jerry.mekextras.client.gui;

import com.jerry.mekextras.client.gui.GuiReinforcedMatrixTab.ReinforcedMatrixTab;
import com.jerry.mekextras.common.content.matrix.MatrixEnergy;
import com.jerry.mekextras.common.content.matrix.ReinforcedMatrixMultiblockData;
import com.jerry.mekextras.common.tile.multiblock.TileEntityReinforcedInductionCasing;
import com.jerry.mekextras.common.util.text.ExtraEnergyDisplay;

import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.bar.GuiBar.IBarInfoHandler;
import mekanism.client.gui.element.bar.GuiVerticalRateBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.tile.EmptyTileContainer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.function.Function;

public class GuiReinforcedMatrixStats extends GuiMekanismTile<TileEntityReinforcedInductionCasing, EmptyTileContainer<TileEntityReinforcedInductionCasing>> {

    public GuiReinforcedMatrixStats(EmptyTileContainer<TileEntityReinforcedInductionCasing> container, Inventory inv, Component title) {
        super(container, inv, title);
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiReinforcedMatrixTab(this, tile, ReinforcedMatrixTab.MAIN));
        addRenderableWidget(new GuiMatrixEnergyGauge(GaugeType.STANDARD, this, 6, 13, 18, 60, tile::getMultiblock));
        addRateBar(30, MekanismLang.MATRIX_RECEIVING_RATE, ReinforcedMatrixMultiblockData::getExactLastInput);
        addRateBar(38, MekanismLang.MATRIX_OUTPUTTING_RATE, ReinforcedMatrixMultiblockData::getExactLastOutput);
        addRenderableWidget(new GuiEnergyTab(this, _ -> GuiMatrixEnergyGauge.getTabInfo(tile.getMultiblock())));
    }

    private void addRateBar(int x, MekanismLang label, Function<ReinforcedMatrixMultiblockData, MatrixEnergy> rate) {
        addRenderableWidget(new GuiVerticalRateBar(this, new IBarInfoHandler() {

            @Override
            public Component getTooltip(IGuiWrapper gui) {
                return label.translate(ExtraEnergyDisplay.of(rate.apply(tile.getMultiblock())).format(Minecraft.getInstance().hasShiftDown()));
            }

            @Override
            public double getLevel() {
                ReinforcedMatrixMultiblockData multiBlock = tile.getMultiblock();
                return multiBlock.isFormed() ? rate.apply(multiBlock).ratio(multiBlock.getExactTransferCap()) : 0;
            }
        }, x, 13));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics) {
        renderTitleText(guiGraphics);
        ReinforcedMatrixMultiblockData multiBlock = tile.getMultiblock();
        MatrixEnergy transferCap = multiBlock.getExactTransferCap();
        drawScrollingString(guiGraphics, MekanismLang.INPUT.translate(), 45, 26, TextAlignment.LEFT, subheadingTextColor(), getImageWidth() - 54, 8, false);
        drawScrollingString(guiGraphics, ExtraEnergyDisplay.of(multiBlock.getExactLastInput(), transferCap).format(Minecraft.getInstance().hasShiftDown()), 51, 35, TextAlignment.LEFT, titleTextColor(), getImageWidth() - 60, 8, false);
        drawScrollingString(guiGraphics, MekanismLang.OUTPUT.translate(), 45, 46, TextAlignment.LEFT, subheadingTextColor(), getImageWidth() - 54, 8, false);
        drawScrollingString(guiGraphics, ExtraEnergyDisplay.of(multiBlock.getExactLastOutput(), transferCap).format(Minecraft.getInstance().hasShiftDown()), 51, 55, TextAlignment.LEFT, titleTextColor(), getImageWidth() - 60, 8, false);
        drawScrollingString(guiGraphics, MekanismLang.MATRIX_DIMENSIONS.translate(), 0, 82, TextAlignment.LEFT, subheadingTextColor(), 8, false);
        if (multiBlock.isFormed()) {
            drawScrollingString(guiGraphics, MekanismLang.MATRIX_DIMENSION_REPRESENTATION.translate(multiBlock.width(), multiBlock.height(), multiBlock.length()), 6, 91, TextAlignment.LEFT, titleTextColor(), getImageWidth() - 6, 8, false);
        }
        drawScrollingString(guiGraphics, MekanismLang.MATRIX_CONSTITUENTS.translate(), 0, 102, TextAlignment.LEFT, subheadingTextColor(), 8, false);
        drawScrollingString(guiGraphics, MekanismLang.MATRIX_CELLS.translate(multiBlock.getCellCount()), 6, 111, TextAlignment.LEFT, titleTextColor(), getImageWidth() - 6, 8, false);
        drawScrollingString(guiGraphics, MekanismLang.MATRIX_PROVIDERS.translate(multiBlock.getProviderCount()), 6, 120, TextAlignment.LEFT, titleTextColor(), getImageWidth() - 6, 8, false);
    }
}
