package com.jerry.mekanism_extras.client.gui;

import com.jerry.mekanism_extras.common.content.matrix.ExtraMatrixMultiblockData;
import com.jerry.mekanism_extras.common.util.text.ExtraEnergyDisplay;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiGauge;
import mekanism.client.render.MekanismRenderer;
import mekanism.common.MekanismLang;
import mekanism.common.lib.transmitter.TransmissionType;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * Both matrix screens need the actual fill level even when the legacy energy view is saturated.
 */
final class GuiMatrixEnergyGauge extends GuiGauge<Void> {

    private final Supplier<ExtraMatrixMultiblockData> matrix;

    GuiMatrixEnergyGauge(GaugeType type, IGuiWrapper gui, int x, int y, int width, int height, Supplier<ExtraMatrixMultiblockData> matrix) {
        super(type, gui, x, y, width, height);
        this.matrix = matrix;
    }

    @Override
    public TransmissionType getTransmission() {
        return TransmissionType.ENERGY;
    }

    @Override
    public int getScaledLevel() {
        ExtraMatrixMultiblockData data = matrix.get();
        return data.getExactEnergy().scale(height - 2, data.getExactMaxEnergy());
    }

    @Override
    public TextureAtlasSprite getIcon() {
        return MekanismRenderer.energyIcon;
    }

    @Override
    public @Nullable Component getLabel() {
        return null;
    }

    @Override
    public List<Component> getTooltipText() {
        ExtraMatrixMultiblockData data = matrix.get();
        return List.of(ExtraEnergyDisplay.of(data.getExactEnergy(), data.getExactMaxEnergy()).getTextComponent());
    }

    static List<Component> getTabInfo(ExtraMatrixMultiblockData data) {
        return List.of(MekanismLang.STORING.translate(ExtraEnergyDisplay.of(data.getExactEnergy(), data.getExactMaxEnergy())),
                MekanismLang.MATRIX_INPUT_RATE.translate(ExtraEnergyDisplay.of(data.getExactLastInput())),
                MekanismLang.MATRIX_OUTPUT_RATE.translate(ExtraEnergyDisplay.of(data.getExactLastOutput())));
    }
}
