package com.jerry.mekextras.client.gui;

import com.jerry.mekextras.client.gui.GuiReinforcedMatrixTab.ReinforcedMatrixTab;
import com.jerry.mekextras.common.network.to_server.button.ExtraPacketTileButtonPress;
import com.jerry.mekextras.common.network.to_server.button.ExtraPacketTileButtonPress.ClickedTileButton;
import com.jerry.mekextras.common.tile.multiblock.TileEntityReinforcedInductionCasing;

import mekanism.api.text.ILangEntry;
import mekanism.client.SpecialColors;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.tab.GuiTabElementType;
import mekanism.client.gui.element.tab.TabType;
import mekanism.client.render.lib.ColorAtlas.ColorRegistryObject;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.network.PacketUtils;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class GuiReinforcedMatrixTab extends GuiTabElementType<TileEntityReinforcedInductionCasing, ReinforcedMatrixTab> {

    public GuiReinforcedMatrixTab(IGuiWrapper gui, TileEntityReinforcedInductionCasing tile, ReinforcedMatrixTab type) {
        super(gui, tile, type);
    }

    public enum ReinforcedMatrixTab implements TabType<TileEntityReinforcedInductionCasing> {

        MAIN(TransmissionType.ENERGY.guiTexture(), MekanismLang.MAIN_TAB, ClickedTileButton.TAB_MAIN, SpecialColors.TAB_MULTIBLOCK_MAIN),
        STAT(Mekanism.rl("button/stats"), MekanismLang.MATRIX_STATS, ClickedTileButton.TAB_STATS, SpecialColors.TAB_MULTIBLOCK_STATS);

        private final ColorRegistryObject colorRO;
        private final ClickedTileButton button;
        private final ILangEntry description;
        private final Identifier resource;

        ReinforcedMatrixTab(Identifier resource, ILangEntry description, ClickedTileButton button, ColorRegistryObject colorRO) {
            this.resource = resource;
            this.description = description;
            this.button = button;
            this.colorRO = colorRO;
        }

        @Override
        public Identifier getResource() {
            return resource;
        }

        @Override
        public void onClick(TileEntityReinforcedInductionCasing tile) {
            PacketUtils.sendToServer(new ExtraPacketTileButtonPress(button, tile));
        }

        @Override
        public Component getDescription() {
            return description.translate();
        }

        @Override
        public ColorRegistryObject getTabColor() {
            return colorRO;
        }
    }
}
