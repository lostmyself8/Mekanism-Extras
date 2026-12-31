package com.jerry.mekextras.client.gui;

import com.jerry.mekextras.common.tile.TileEntityExtraEnergyCube;

import mekanism.client.SpecialColors;
import mekanism.client.gui.GuiConfigurableTile;
import mekanism.client.gui.element.GuiSideHolder;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiEnergyGauge;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.client.gui.element.tab.GuiSecurityTab;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.tile.MekanismTileContainer;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class GuiExtraEnergyCube extends GuiConfigurableTile<TileEntityExtraEnergyCube, MekanismTileContainer<TileEntityExtraEnergyCube>> {

    public GuiExtraEnergyCube(MekanismTileContainer<TileEntityExtraEnergyCube> container, Inventory inv, Component title) {
        super(container, inv, title);
        dynamicSlots = true;
    }

    @Override
    protected void addSecurityTab() {
        // Shift if upwards so the armor holder can fit
        addRenderableWidget(new GuiSecurityTab(this, tile, 6));
    }

    @Override
    protected void addGuiElements() {
        // Add the side holder before the slots, as it holds a couple of the slots
        addRenderableWidget(GuiSideHolder.create(this, imageWidth, 36, 98, false, SpecialColors.TAB_ARMOR_SLOTS));
        super.addGuiElements();
        addRenderableWidget(new GuiEnergyGauge(tile.energyContainer(), GaugeType.WIDE, this, 55, 18));
        addRenderableWidget(new GuiEnergyTab(this, gui -> List.of(MekanismLang.MATRIX_INPUT_RATE.translate(gui.energyDisplayOf(tile.getInputRate())),
                MekanismLang.MAX_OUTPUT.translate(gui.energyDisplayOf(tile.getAdvanceTier().getTransferRate())))));
    }
}
