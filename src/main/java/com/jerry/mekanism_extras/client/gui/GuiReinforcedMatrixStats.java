package com.jerry.mekanism_extras.client.gui;

import com.jerry.mekanism_extras.client.gui.GuiReinforcedMatrixTab.MatrixTab;
import com.jerry.mekanism_extras.common.content.matrix.ExtraMatrixMultiblockData;
import com.jerry.mekanism_extras.common.tile.multiblock.TileEntityReinforcedInductionCasing;
import com.jerry.mekanism_extras.common.util.text.ExtraEnergyDisplay;

import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.bar.GuiBar.IBarInfoHandler;
import mekanism.client.gui.element.bar.GuiVerticalRateBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.tile.EmptyTileContainer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import org.jetbrains.annotations.NotNull;

public class GuiReinforcedMatrixStats extends GuiMekanismTile<TileEntityReinforcedInductionCasing, EmptyTileContainer<TileEntityReinforcedInductionCasing>> {

    public GuiReinforcedMatrixStats(EmptyTileContainer<TileEntityReinforcedInductionCasing> container, Inventory inv, Component title) {
        super(container, inv, title);
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiReinforcedMatrixTab(this, tile, MatrixTab.MAIN));
        addRenderableWidget(new GuiMatrixEnergyGauge(GaugeType.STANDARD, this, 6, 13, 18, 60, tile::getMultiblock));
        addRenderableWidget(new GuiVerticalRateBar(this, new IBarInfoHandler() {

            @Override
            public Component getTooltip() {
                return MekanismLang.MATRIX_RECEIVING_RATE.translate(ExtraEnergyDisplay.of(tile.getMultiblock().getExactLastInput()).getTextComponent());
            }

            @Override
            public double getLevel() {
                ExtraMatrixMultiblockData multiblock = tile.getMultiblock();
                return multiblock.isFormed() ? multiblock.getExactLastInput().ratio(multiblock.getExactTransferCap()) : 0;
            }
        }, 30, 13));
        addRenderableWidget(new GuiVerticalRateBar(this, new IBarInfoHandler() {

            @Override
            public Component getTooltip() {
                return MekanismLang.MATRIX_OUTPUTTING_RATE.translate(ExtraEnergyDisplay.of(tile.getMultiblock().getExactLastOutput()).getTextComponent());
            }

            @Override
            public double getLevel() {
                ExtraMatrixMultiblockData multiblock = tile.getMultiblock();
                if (!multiblock.isFormed()) {
                    return 0;
                }
                return multiblock.getExactLastOutput().ratio(multiblock.getExactTransferCap());
            }
        }, 38, 13));
        addRenderableWidget(new GuiEnergyTab(this, () -> GuiMatrixEnergyGauge.getTabInfo(tile.getMultiblock())));
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        ExtraMatrixMultiblockData multiblock = tile.getMultiblock();
        drawString(guiGraphics, MekanismLang.INPUT.translate(), 53, 26, subheadingTextColor());
        drawTextScaledBound(guiGraphics, ExtraEnergyDisplay.of(multiblock.getExactLastInput(), multiblock.getExactTransferCap()).getTextComponent(), 59, 35, titleTextColor(), imageWidth - 66);
        drawString(guiGraphics, MekanismLang.OUTPUT.translate(), 53, 46, subheadingTextColor());
        drawTextScaledBound(guiGraphics, ExtraEnergyDisplay.of(multiblock.getExactLastOutput(), multiblock.getExactTransferCap()).getTextComponent(), 59, 55, titleTextColor(), imageWidth - 66);
        drawString(guiGraphics, MekanismLang.MATRIX_DIMENSIONS.translate(), 8, 82, subheadingTextColor());
        if (multiblock.isFormed()) {
            drawString(guiGraphics, MekanismLang.MATRIX_DIMENSION_REPRESENTATION.translate(multiblock.width(), multiblock.height(), multiblock.length()), 14, 91, titleTextColor());
        }
        drawString(guiGraphics, MekanismLang.MATRIX_CONSTITUENTS.translate(), 8, 102, subheadingTextColor());
        drawString(guiGraphics, MekanismLang.MATRIX_CELLS.translate(multiblock.getCellCount()), 14, 111, titleTextColor());
        drawString(guiGraphics, MekanismLang.MATRIX_PROVIDERS.translate(multiblock.getProviderCount()), 14, 120, titleTextColor());
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
