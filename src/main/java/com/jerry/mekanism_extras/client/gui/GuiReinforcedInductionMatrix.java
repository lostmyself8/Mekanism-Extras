package com.jerry.mekanism_extras.client.gui;

import com.jerry.mekanism_extras.client.gui.GuiReinforcedMatrixTab.MatrixTab;
import com.jerry.mekanism_extras.common.content.matrix.ExtraMatrixMultiblockData;
import com.jerry.mekanism_extras.common.tile.multiblock.TileEntityReinforcedInductionCasing;
import com.jerry.mekanism_extras.common.util.text.ExtraEnergyDisplay;

import mekanism.client.SpecialColors;
import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.GuiElementHolder;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.GuiSideHolder;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.tile.MekanismTileContainer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public class GuiReinforcedInductionMatrix extends GuiMekanismTile<TileEntityReinforcedInductionCasing, MekanismTileContainer<TileEntityReinforcedInductionCasing>> {

    public GuiReinforcedInductionMatrix(MekanismTileContainer<TileEntityReinforcedInductionCasing> container, Inventory inv, Component title) {
        super(container, inv, title);
        inventoryLabelY += 2;
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        // Add the side holder before the slots, as it holds a couple of the slots
        addRenderableWidget(GuiSideHolder.create(this, -26, 36, 98, true, true, SpecialColors.TAB_ARMOR_SLOTS));
        addRenderableWidget(new GuiElementHolder(this, 141, 16, 26, 56));
        super.addGuiElements();
        addRenderableWidget(new GuiSlot(SlotType.INNER_HOLDER_SLOT, this, 145, 20));
        addRenderableWidget(new GuiSlot(SlotType.INNER_HOLDER_SLOT, this, 145, 50));
        addRenderableWidget(new GuiInnerScreen(this, 49, 21, 84, 46, () -> {
            ExtraMatrixMultiblockData multiblock = tile.getMultiblock();
            return List.of(MekanismLang.ENERGY.translate(ExtraEnergyDisplay.of(multiblock.getExactEnergy())),
                    MekanismLang.CAPACITY.translate(ExtraEnergyDisplay.of(multiblock.getExactMaxEnergy())),
                    MekanismLang.MATRIX_INPUT_AMOUNT.translate(MekanismLang.GENERIC_PER_TICK.translate(ExtraEnergyDisplay.of(multiblock.getExactLastInput()))),
                    MekanismLang.MATRIX_OUTPUT_AMOUNT.translate(MekanismLang.GENERIC_PER_TICK.translate(ExtraEnergyDisplay.of(multiblock.getExactLastOutput()))));
        }).spacing(2));
        addRenderableWidget(new GuiReinforcedMatrixTab(this, tile, MatrixTab.STAT));
        addRenderableWidget(new GuiMatrixEnergyGauge(GaugeType.MEDIUM, this, 7, 16, 34, 56, tile::getMultiblock));
        addRenderableWidget(new GuiEnergyTab(this, () -> GuiMatrixEnergyGauge.getTabInfo(tile.getMultiblock())));
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        drawString(guiGraphics, playerInventoryTitle, inventoryLabelX, inventoryLabelY, titleTextColor());
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
