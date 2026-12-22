package com.jerry.mekanism_extras.common.capabilities.chemical.item;

import com.jerry.mekanism_extras.common.capabilities.chemical.item.ExtraChemicalTankRateLimitChemicalTank.GasTankRateLimitChemicalTank;
import com.jerry.mekanism_extras.common.capabilities.chemical.item.ExtraChemicalTankRateLimitChemicalTank.InfusionTankRateLimitChemicalTank;
import com.jerry.mekanism_extras.common.capabilities.chemical.item.ExtraChemicalTankRateLimitChemicalTank.PigmentTankRateLimitChemicalTank;
import com.jerry.mekanism_extras.common.capabilities.chemical.item.ExtraChemicalTankRateLimitChemicalTank.SlurryTankRateLimitChemicalTank;
import com.jerry.mekanism_extras.common.tier.CTTier;

import mekanism.api.NBTConstants;
import mekanism.api.chemical.merged.MergedChemicalTank;
import mekanism.common.capabilities.DynamicHandler.InteractPredicate;
import mekanism.common.capabilities.chemical.dynamic.DynamicChemicalHandler.DynamicGasHandler;
import mekanism.common.capabilities.chemical.dynamic.DynamicChemicalHandler.DynamicInfusionHandler;
import mekanism.common.capabilities.chemical.dynamic.DynamicChemicalHandler.DynamicPigmentHandler;
import mekanism.common.capabilities.chemical.dynamic.DynamicChemicalHandler.DynamicSlurryHandler;
import mekanism.common.capabilities.merged.MergedTankContentsHandler;

import java.util.Objects;

public class ExtraChemicalTankContentsHandler extends MergedTankContentsHandler<MergedChemicalTank> {

    public static ExtraChemicalTankContentsHandler create(CTTier tier) {
        Objects.requireNonNull(tier, "Chemical tank tier cannot be null");
        return new ExtraChemicalTankContentsHandler(tier);
    }

    private ExtraChemicalTankContentsHandler(CTTier tier) {
        mergedTank = MergedChemicalTank.create(
                new GasTankRateLimitChemicalTank(tier, gasHandler = new DynamicGasHandler(side -> gasTanks, InteractPredicate.ALWAYS_TRUE, InteractPredicate.ALWAYS_TRUE,
                        () -> onContentsChanged(NBTConstants.GAS_TANKS, gasTanks))),
                new InfusionTankRateLimitChemicalTank(tier, infusionHandler = new DynamicInfusionHandler(side -> infusionTanks, InteractPredicate.ALWAYS_TRUE,
                        InteractPredicate.ALWAYS_TRUE, () -> onContentsChanged(NBTConstants.INFUSION_TANKS, infusionTanks))),
                new PigmentTankRateLimitChemicalTank(tier, pigmentHandler = new DynamicPigmentHandler(side -> pigmentTanks, InteractPredicate.ALWAYS_TRUE,
                        InteractPredicate.ALWAYS_TRUE, () -> onContentsChanged(NBTConstants.PIGMENT_TANKS, pigmentTanks))),
                new SlurryTankRateLimitChemicalTank(tier, slurryHandler = new DynamicSlurryHandler(side -> slurryTanks, InteractPredicate.ALWAYS_TRUE,
                        InteractPredicate.ALWAYS_TRUE, () -> onContentsChanged(NBTConstants.SLURRY_TANKS, slurryTanks))));
    }
}
