package com.jerry.mekanism_extras.common.util.text;

import com.jerry.mekanism_extras.common.content.matrix.MatrixEnergy;
import com.jerry.mekanism_extras.common.util.ExtraUnitDisplayUtils;

import mekanism.api.text.IHasTextComponent;
import mekanism.common.MekanismLang;
import mekanism.common.util.UnitDisplayUtils.EnergyUnit;

import net.minecraft.network.chat.Component;

import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

/**
 * Formats finite matrix totals without using Mekanism's FloatingLong.MAX_VALUE infinity marker.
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
    public @NotNull Component getTextComponent() {
        return format(EnergyUnit.getConfigured(), false);
    }

    /**
     * Formats the converted value with an SI prefix or, when exact, as a full decimal.
     */
    public Component format(EnergyUnit unit, boolean exact) {
        Function<MatrixEnergy, Component> formatter = ExtraUnitDisplayUtils.energyFormatter(unit, exact);
        Component value = formatter.apply(energy);
        return capacity.isZero() ? value : MekanismLang.GENERIC_FRACTION.translate(value, formatter.apply(capacity));
    }
}
