package com.jerry.generator_extras.client.gui.element;

import com.jerry.generator_extras.client.gui.element.GuiNaquadahReactorTab.NaquadahReactorTab;
import com.jerry.generator_extras.common.network.to_server.ExtraPacketGeneratorsGuiButtonPress;
import com.jerry.generator_extras.common.network.to_server.ExtraPacketGeneratorsGuiButtonPress.ExtraClickedGeneratorsTileButton;
import com.jerry.generator_extras.common.tile.naquadah.TileEntityNaquadahReactorController;

import mekanism.api.text.ILangEntry;
import mekanism.client.SpecialColors;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.tab.GuiTabElementType;
import mekanism.client.gui.element.tab.TabType;
import mekanism.client.render.lib.ColorAtlas.ColorRegistryObject;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.MekanismUtils.ResourceType;
import mekanism.generators.client.GeneratorsSpecialColors;
import mekanism.generators.common.GeneratorsLang;
import mekanism.generators.common.MekanismGenerators;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class GuiNaquadahReactorTab extends GuiTabElementType<TileEntityNaquadahReactorController, NaquadahReactorTab> {

    public GuiNaquadahReactorTab(IGuiWrapper gui, TileEntityNaquadahReactorController tile, NaquadahReactorTab type) {
        super(gui, tile, type);
    }

    public enum NaquadahReactorTab implements TabType<TileEntityNaquadahReactorController> {

        HEAT(MekanismUtils.getResource(ResourceType.GUI, "heat.png"), GeneratorsLang.HEAT_TAB, 6, ExtraClickedGeneratorsTileButton.TAB_HEAT, GeneratorsSpecialColors.TAB_MULTIBLOCK_HEAT),
        FUEL(MekanismGenerators.rl(ResourceType.GUI.getPrefix() + "fuel.png"), GeneratorsLang.FUEL_TAB, 34, ExtraClickedGeneratorsTileButton.TAB_FUEL, GeneratorsSpecialColors.TAB_MULTIBLOCK_FUEL),
        STAT(MekanismUtils.getResource(ResourceType.GUI, "stats.png"), GeneratorsLang.STATS_TAB, 62, ExtraClickedGeneratorsTileButton.TAB_STATS, SpecialColors.TAB_MULTIBLOCK_STATS);

        private final ExtraClickedGeneratorsTileButton button;
        private final ColorRegistryObject colorRO;
        private final ILangEntry description;
        private final ResourceLocation path;
        private final int yPos;

        NaquadahReactorTab(ResourceLocation path, ILangEntry description, int y, ExtraClickedGeneratorsTileButton button, ColorRegistryObject colorRO) {
            this.path = path;
            this.description = description;
            this.yPos = y;
            this.button = button;
            this.colorRO = colorRO;
        }

        @Override
        public ResourceLocation getResource() {
            return path;
        }

        @Override
        public void onClick(TileEntityNaquadahReactorController tile) {
            MekanismGenerators.packetHandler().sendToServer(new ExtraPacketGeneratorsGuiButtonPress(button, tile.getBlockPos()));
        }

        @Override
        public Component getDescription() {
            return description.translate();
        }

        @Override
        public int getYPos() {
            return yPos;
        }

        @Override
        public ColorRegistryObject getTabColor() {
            return colorRO;
        }
    }
}
