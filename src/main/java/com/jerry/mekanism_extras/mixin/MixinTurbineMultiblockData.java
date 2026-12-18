package com.jerry.mekanism_extras.mixin;

import com.jerry.mekanism_extras.common.ExtraTags;

import com.jerry.generator_extras.common.genregistries.ExtraGenFluids;
import com.jerry.generator_extras.common.genregistries.ExtraGenGases;

import mekanism.api.chemical.gas.IGasTank;
import mekanism.api.math.MathUtils;
import mekanism.generators.common.config.MekanismGeneratorsConfig;
import mekanism.generators.common.content.turbine.TurbineMultiblockData;

import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

import com.llamalad7.mixinextras.sugar.Local;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Mixin(value = TurbineMultiblockData.class, remap = false)
public abstract class MixinTurbineMultiblockData {

    @Shadow
    public IGasTank gasTank;

    @Shadow
    public int condensers;

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lmekanism/common/capabilities/fluid/VariableCapacityFluidTank;output(Lmekanism/common/lib/multiblock/MultiblockData;Ljava/util/function/IntSupplier;Ljava/util/function/Predicate;Lmekanism/api/IContentsListener;)Lmekanism/common/capabilities/fluid/VariableCapacityFluidTank;"), index = 2)
    private Predicate<@NotNull FluidStack> mekanismExtras$allowPoloniumSolution(Predicate<@NotNull FluidStack> validator) {
        return validator.or(fluid -> ExtraTags.Fluids.LAZY_POLONIUM_CONTAINING_SOLUTION.contains(fluid.getFluid()));
    }

    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lmekanism/api/fluid/IExtendedFluidTank;setStack(Lnet/minecraftforge/fluids/FluidStack;)V"), index = 0)
    private FluidStack mekanismExtras$createCondensate(FluidStack original, @Local(name = "rate") double rate) {
        int amount = Math.min(MathUtils.clampToInt(rate), condensers * MekanismGeneratorsConfig.generators.condenserRate.get());
        if (gasTank.getStack().getType() == ExtraGenGases.POLONIUM_CONTAINING_STEAM.get()) {
            return new FluidStack(ExtraGenFluids.POLONIUM_CONTAINING_SOLUTION.getFluid(), amount / 1_000);
        }
        return new FluidStack(Fluids.WATER, amount);
    }
}
