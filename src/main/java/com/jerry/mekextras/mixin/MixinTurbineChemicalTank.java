package com.jerry.mekextras.mixin;

import com.jerry.genextras.common.registries.GenExtraChemicals;

import mekanism.api.chemical.ChemicalResource;
import mekanism.generators.common.content.turbine.TurbineChemicalTank;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Pseudo
@Mixin(value = TurbineChemicalTank.class, remap = false)
public abstract class MixinTurbineChemicalTank {

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lmekanism/common/capabilities/chemical/VariableCapacityChemicalTank;<init>(Ljava/util/function/LongSupplier;Ljava/util/function/BiPredicate;Ljava/util/function/BiPredicate;Ljava/util/function/Predicate;Lmekanism/api/transaction/RateLimitTracker;Lmekanism/api/transaction/RateLimitTracker;Lmekanism/api/chemical/ChemicalAttributeValidator;Lmekanism/api/IContentsListener;)V"), index = 3)
    private static Predicate<ChemicalResource> mekextras$allowPoloniumSteam(Predicate<ChemicalResource> validator) {
        return validator.or(resource -> resource.is(GenExtraChemicals.POLONIUM_CONTAINING_STEAM));
    }
}
