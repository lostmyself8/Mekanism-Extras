package com.jerry.mekextras.client.gui;

import com.jerry.mekextras.common.tile.TileEntityExtraFluidTank;

import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.GuiSideHolder;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.tab.GuiContainerEditModeTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiExtraFluidTank extends GuiMekanismTile<TileEntityExtraFluidTank, MekanismTileContainer<TileEntityExtraFluidTank>> {

    public GuiExtraFluidTank(MekanismTileContainer<TileEntityExtraFluidTank> container, Inventory inv, Component title) {
        super(container, inv, title);
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        // Add the side holder before the slots, as it holds a couple of the slots
        addRenderableWidget(GuiSideHolder.armorHolder(this));
        super.addGuiElements();
        addRenderableWidget(new GuiContainerEditModeTab<>(this, tile));
        addRenderableWidget(new GuiFluidGauge(() -> tile.fluidTank, tile::getFluidTanks, GaugeType.WIDE, this, 48, 18));
    }
}
