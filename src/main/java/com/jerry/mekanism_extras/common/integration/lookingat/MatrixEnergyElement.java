package com.jerry.mekanism_extras.common.integration.lookingat;

import com.jerry.mekanism_extras.common.util.text.ExtraEnergyDisplay;

import mekanism.common.integration.lookingat.EnergyElement;

import net.minecraft.network.chat.Component;

import lombok.Getter;

/**
 * Renders Mekanism's energy bar using full matrix totals even when they exceed the FloatingLong range.
 */
public class MatrixEnergyElement extends EnergyElement {

    /**
     * -- GETTER --
     * Exposes the exact snapshot for overlay serialization and comparisons.
     */
    @Getter
    private final MatrixEnergyData data;
    private final ExtraEnergyDisplay display;

    public MatrixEnergyElement(MatrixEnergyData data) {
        super(data.stored().toFloatingLong(), data.capacity().toFloatingLong());
        this.data = data;
        display = ExtraEnergyDisplay.of(data.stored(), data.capacity());
    }

    @Override
    public int getScaledLevel(int level) {
        return data.stored().scale(level, data.capacity());
    }

    @Override
    public Component getText() {
        return display.getTextComponent();
    }
}
