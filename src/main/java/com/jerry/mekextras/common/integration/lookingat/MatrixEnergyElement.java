package com.jerry.mekextras.common.integration.lookingat;

import com.jerry.mekextras.common.util.text.ExtraEnergyDisplay;

import mekanism.common.integration.lookingat.EnergyElement;

import net.minecraft.network.chat.Component;

/**
 * Renders a Mekanism energy bar using the full matrix totals even when they exceed the long range.
 */
public class MatrixEnergyElement extends EnergyElement {

    protected final MatrixEnergyData data;
    private final ExtraEnergyDisplay display;

    public MatrixEnergyElement(MatrixEnergyData data) {
        super(data.stored().toLong(), data.capacity().toLong());
        this.data = data;
        display = ExtraEnergyDisplay.of(data.stored(), data.capacity());
    }

    /**
     * Returns the exact snapshot so overlays can detect changes beyond the long range.
     */
    public MatrixEnergyData getData() {
        return data;
    }

    @Override
    public int getScaledLevel(int level) {
        return data.stored().scale(level, data.capacity());
    }

    @Override
    public Component getText(boolean hasShiftDown) {
        return display.format(hasShiftDown);
    }
}
