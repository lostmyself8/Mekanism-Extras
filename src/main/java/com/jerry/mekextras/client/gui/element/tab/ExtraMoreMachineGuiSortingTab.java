package com.jerry.mekextras.client.gui.element.tab;

import com.jerry.mekextras.common.integration.mekmm.tile.factory.TileEntityExtraMoreMachineFactory;
import com.jerry.mekextras.common.network.to_server.ExtraPacketGuiInteract;
import com.jerry.mekextras.common.network.to_server.ExtraPacketGuiInteract.ExtraGuiInteraction;

import mekanism.client.SpecialColors;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiInsetElement;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.network.PacketUtils;
import mekanism.common.util.text.BooleanStateDisplay.OnOff;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

public class ExtraMoreMachineGuiSortingTab extends GuiInsetElement<TileEntityExtraMoreMachineFactory<?>> {

    public ExtraMoreMachineGuiSortingTab(IGuiWrapper gui, TileEntityExtraMoreMachineFactory<?> tile) {
        super(Mekanism.rl("button/sorting"), gui, tile, -26, 62, 35, 18, true);
        setTooltip(MekanismLang.AUTO_SORT);
    }

    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        super.extractWidgetRenderState(graphics);
        drawScrollingString(graphics, OnOff.of(dataSource.isSorting()).getTextComponent(), getX(), getY() + 24, TextAlignment.CENTER, titleTextColor(), 3, false);
    }

    @Override
    protected int getTabColor() {
        return SpecialColors.TAB_FACTORY_SORT.argb();
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean isDoubleClick) {
        PacketUtils.sendToServer(new ExtraPacketGuiInteract(ExtraGuiInteraction.AUTO_SORT_BUTTON, dataSource));
    }
}
