package com.jerry.mekanism_extras.client.gui;

import com.jerry.mekanism_extras.MekanismExtras;
import com.jerry.mekanism_extras.client.gui.GuiReinforcedMatrixTab.MatrixTab;
import com.jerry.mekanism_extras.common.network.to_server.ExtraPacketGuiButtonPress;
import com.jerry.mekanism_extras.common.network.to_server.ExtraPacketGuiButtonPress.ClickedTileButton;
import com.jerry.mekanism_extras.common.tile.multiblock.TileEntityReinforcedInductionCasing;

import mekanism.api.text.ILangEntry;
import mekanism.client.SpecialColors;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.tab.GuiTabElementType;
import mekanism.client.gui.element.tab.TabType;
import mekanism.client.render.lib.ColorAtlas.ColorRegistryObject;
import mekanism.common.MekanismLang;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.MekanismUtils.ResourceType;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class GuiReinforcedMatrixTab extends GuiTabElementType<TileEntityReinforcedInductionCasing, MatrixTab> {

    public GuiReinforcedMatrixTab(IGuiWrapper gui, TileEntityReinforcedInductionCasing tile, MatrixTab type) {
        super(gui, tile, type);
    }

    public enum MatrixTab implements TabType<TileEntityReinforcedInductionCasing> {

        MAIN("energy.png", MekanismLang.MAIN_TAB, ClickedTileButton.TAB_MAIN, SpecialColors.TAB_MULTIBLOCK_MAIN),
        STAT("stats.png", MekanismLang.MATRIX_STATS, ClickedTileButton.TAB_STATS, SpecialColors.TAB_MULTIBLOCK_STATS);

        private final ColorRegistryObject colorRO;
        private final ClickedTileButton button;
        private final ILangEntry description;
        private final String path;

        MatrixTab(String path, ILangEntry description, ClickedTileButton button, ColorRegistryObject colorRO) {
            this.path = path;
            this.description = description;
            this.button = button;
            this.colorRO = colorRO;
        }

        @Override
        public ResourceLocation getResource() {
            return MekanismUtils.getResource(ResourceType.GUI, path);
        }

        @Override
        public void onClick(TileEntityReinforcedInductionCasing tile) {
            MekanismExtras.packetHandler().sendToServer(new ExtraPacketGuiButtonPress(button, tile));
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
