package com.jerry.mekanism_extras.common.capabilities.heat;

import mekanism.api.IContentsListener;
import mekanism.common.capabilities.heat.BasicHeatCapacitor;

import org.jetbrains.annotations.Nullable;

import java.util.function.DoubleSupplier;

public class ExtraVariableHeatCapacitor extends BasicHeatCapacitor {

    private final DoubleSupplier conductionCoefficientSupplier;
    private final DoubleSupplier insulationCoefficientSupplier;

    protected ExtraVariableHeatCapacitor(double heatCapacity, DoubleSupplier inverseConductionCoefficient, DoubleSupplier inverseInsulationCoefficient, @Nullable DoubleSupplier ambientTempSupplier, @Nullable IContentsListener listener) {
        super(heatCapacity, inverseConductionCoefficient.getAsDouble(), inverseInsulationCoefficient.getAsDouble(), ambientTempSupplier, listener);
        this.conductionCoefficientSupplier = inverseConductionCoefficient;
        this.insulationCoefficientSupplier = inverseInsulationCoefficient;
    }

    public static ExtraVariableHeatCapacitor create(double heatCapacity, DoubleSupplier conductionCoefficient, DoubleSupplier insulationCoefficient, @Nullable DoubleSupplier ambientTempSupplier, @Nullable IContentsListener listener) {
        return new ExtraVariableHeatCapacitor(heatCapacity, conductionCoefficient, insulationCoefficient, ambientTempSupplier, listener);
    }

    @Override
    public double getInverseConduction() {
        return Math.max(1, conductionCoefficientSupplier.getAsDouble());
    }

    @Override
    public double getInverseInsulation() {
        return insulationCoefficientSupplier.getAsDouble();
    }
}
