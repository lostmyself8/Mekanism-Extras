package com.jerry.mekextras.mixin;

import com.jerry.mekextras.common.content.network.transmitter.ExtraThermodynamicConductor;
import com.jerry.mekextras.common.tier.transmitter.ExtraConductorTier;

import mekanism.api.IContentsListener;
import mekanism.common.capabilities.heat.VariableHeatCapacitor;
import mekanism.common.content.network.transmitter.ThermodynamicConductor;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.DoubleSupplier;

@Mixin(value = ThermodynamicConductor.class, remap = false)
public abstract class MixinThermodynamicConductor {

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lmekanism/common/capabilities/heat/VariableHeatCapacitor;create(DLjava/util/function/DoubleSupplier;Ljava/util/function/DoubleSupplier;Ljava/util/function/DoubleSupplier;Lmekanism/api/IContentsListener;)Lmekanism/common/capabilities/heat/VariableHeatCapacitor;"))
    private static VariableHeatCapacitor mekextras$configureConductor(double capacity, DoubleSupplier conduction, DoubleSupplier insulation,
                                                                      DoubleSupplier ambientTempSupplier, IContentsListener listener, Operation<VariableHeatCapacitor> create) {
        if (listener instanceof ExtraThermodynamicConductor conductor) {
            ExtraConductorTier tier = ExtraConductorTier.from(conductor.getTier());
            capacity = tier.getHeatCapacity();
            conduction = tier::getInverseConduction;
            insulation = tier::getInverseConductionInsulation;
        }
        return create.call(capacity, conduction, insulation, ambientTempSupplier, listener);
    }
}
