package com.jerry.mekextras.mixin;

import com.jerry.genextras.common.registries.GenExtraChemicals;
import com.jerry.genextras.common.registries.GenExtraFluids;

import mekanism.api.chemical.IChemicalTank;
import mekanism.generators.common.content.turbine.TurbineMultiblockData;

import net.neoforged.neoforge.fluids.FluidInstance;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Pseudo
@Mixin(value = TurbineMultiblockData.class, remap = false)
public abstract class MixinTurbineMultiblockData {

    @Shadow
    public IChemicalTank chemicalTank;

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lmekanism/common/capabilities/fluid/VariableCapacityFluidTank;output(Lmekanism/common/lib/multiblock/MultiblockData;Ljava/util/function/LongSupplier;Ljava/util/function/Predicate;Lmekanism/api/IContentsListener;)Lmekanism/common/capabilities/fluid/VariableCapacityFluidTank;"), index = 2)
    private static Predicate<FluidResource> mekextras$allowPoloniumSolution(Predicate<FluidResource> validator) {
        return validator.or(resource -> resource.is(GenExtraFluids.POLONIUM_CONTAINING_SOLUTION.get()));
    }

    // Capture the type before extraction, including the tick that drains the last steam.
    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lmekanism/api/chemical/IChemicalTank;extract(Lnet/neoforged/neoforge/transfer/resource/Resource;ILnet/neoforged/neoforge/transfer/transaction/TransactionContext;Lmekanism/api/AutomationType;)I"))
    private void mekextras$captureSteam(CallbackInfoReturnable<Boolean> cir, @Share("polonium") LocalBooleanRef polonium) {
        polonium.set(chemicalTank.resource().is(GenExtraChemicals.POLONIUM_CONTAINING_STEAM));
    }

    // Change the amount before the transaction compares requested and inserted quantities.
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I"))
    private int mekextras$condensateAmount(int amount, @Share("polonium") LocalBooleanRef polonium) {
        return polonium.get() ? amount / FluidInstance.BUCKET_VOLUME : amount;
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/transfer/fluid/FluidResource;of(Lnet/minecraft/world/level/material/Fluid;)Lnet/neoforged/neoforge/transfer/fluid/FluidResource;"))
    private FluidResource mekextras$condensateType(FluidResource water, @Share("polonium") LocalBooleanRef polonium) {
        return polonium.get() ? FluidResource.of(GenExtraFluids.POLONIUM_CONTAINING_SOLUTION.get()) : water;
    }
}
