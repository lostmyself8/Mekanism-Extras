package com.jerry.genextras.client.gui;

import com.jerry.mekextras.common.network.to_server.button.ExtraPacketTileButtonPress;
import com.jerry.mekextras.common.network.to_server.button.ExtraPacketTileButtonPress.ClickedTileButton;

import com.jerry.genextras.common.content.naquadah.NaquadahReactorMultiblockData;
import com.jerry.genextras.common.tile.naquadah.TileEntityNaquadahReactorController;

import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.client.gui.element.tab.GuiHeatTab;
import mekanism.client.gui.element.tab.GuiWarningTab;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.tile.EmptyTileContainer;
import mekanism.common.inventory.warning.IWarningTracker;
import mekanism.common.network.PacketUtils;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.UnitDisplayUtils.TemperatureUnit;
import mekanism.generators.common.GeneratorsLang;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public abstract class GuiNaquadahReactorInfo extends GuiMekanismTile<TileEntityNaquadahReactorController, EmptyTileContainer<TileEntityNaquadahReactorController>> {

    protected GuiNaquadahReactorInfo(EmptyTileContainer<TileEntityNaquadahReactorController> container, Inventory inv, Component title) {
        super(container, inv, title, DEFAULT_IMAGE_WIDTH + 10, DEFAULT_IMAGE_HEIGHT);
        titleLabelY -= 1;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(MekanismButton.backButtonBuilder(this, _ -> PacketUtils.sendToServer(new ExtraPacketTileButtonPress(ClickedTileButton.BACK_BUTTON, tile)))
                .squareBounds(6, 6, 14)
                .build());
        addRenderableWidget(new GuiEnergyTab(this, gui -> {
            NaquadahReactorMultiblockData multiblock = tile.getMultiblock();
            return List.of(MekanismLang.STORING.translate(gui.energyDisplayOf(multiblock.energyContainer())),
                    GeneratorsLang.PRODUCING_AMOUNT.translate(gui.energyDisplayOf(multiblock.getLastPassiveGen())));
        }));
        addRenderableWidget(new GuiHeatTab(this, () -> {
            NaquadahReactorMultiblockData multiblock = tile.getMultiblock();
            Component transfer = MekanismUtils.getTemperatureDisplay(multiblock.lastTransferLoss, TemperatureUnit.KELVIN, false);
            Component environment = MekanismUtils.getTemperatureDisplay(multiblock.lastEnvironmentLoss, TemperatureUnit.KELVIN, false);
            return List.of(MekanismLang.TRANSFERRED_RATE.translate(transfer), MekanismLang.DISSIPATED_RATE.translate(environment));
        }));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        renderTitleTextWithOffset(graphics, 18);// Adjust spacing for back button
    }

    @Override
    protected void addWarningTab(IWarningTracker warningTracker) {
        // Move the tab to the right side of the gui so it doesn't intersect the heat tab
        addRenderableWidget(new GuiWarningTab(this, warningTracker, false));
    }
}
