package com.jerry.mekextras.common.util.text;

import com.jerry.mekextras.common.content.matrix.MatrixEnergy;
import com.jerry.mekextras.common.util.ExtraUnitDisplayUtils;

import mekanism.api.text.IHasTextComponent;
import mekanism.common.MekanismLang;

import net.minecraft.network.chat.Component;

import java.util.function.Function;

/**
 * Formats finite matrix totals without treating Long.MAX_VALUE as Mekanism's infinity marker.
 */
public final class ExtraEnergyDisplay implements IHasTextComponent {

    private final MatrixEnergy energy;
    private final MatrixEnergy capacity;

    private ExtraEnergyDisplay(MatrixEnergy energy, MatrixEnergy capacity) {
        this.energy = energy;
        this.capacity = capacity;
    }

    public static ExtraEnergyDisplay of(MatrixEnergy energy) {
        return of(energy, MatrixEnergy.ZERO);
    }

    public static ExtraEnergyDisplay of(MatrixEnergy energy, MatrixEnergy capacity) {
        return new ExtraEnergyDisplay(energy, capacity);
    }

    @Override
    public Component getTextComponent() {
        return format(false);
    }

    /**
     * Formats the FE value with an SI prefix or, when exact, as a full decimal.
     */
    public Component format(boolean exact) {
        Function<MatrixEnergy, Component> formatter = ExtraUnitDisplayUtils.energyFormatter(exact);
        Component value = formatter.apply(energy);
        return capacity.isZero() ? value : MekanismLang.GENERIC_FRACTION.translate(value, formatter.apply(capacity));
    }
}
