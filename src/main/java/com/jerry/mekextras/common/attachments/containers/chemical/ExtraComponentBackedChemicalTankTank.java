package com.jerry.mekextras.common.attachments.containers.chemical;

import com.jerry.mekextras.common.registries.ExtraDataComponents;
import com.jerry.mekextras.common.tier.ExtraChemicalTankTier;

import mekanism.api.functions.ConstantPredicates;
import mekanism.common.component.containers.chemical.ComponentBackedChemicalTank;

import net.neoforged.neoforge.transfer.access.ItemAccess;

import java.util.Objects;

/// Special handling for the Chemical Tank block item.
public class ExtraComponentBackedChemicalTankTank extends ComponentBackedChemicalTank {

    public static ExtraComponentBackedChemicalTankTank create(ItemAccess attachedAccess, int tankIndex) {
        ExtraChemicalTankTier tier = attachedAccess.getResource().get(ExtraDataComponents.CHEMICAL_TANK_TIER);
        Objects.requireNonNull(tier, "Attached to should always have a chemical tank tier defined");
        return new ExtraComponentBackedChemicalTankTank(attachedAccess, tankIndex, tier);
    }

    private ExtraComponentBackedChemicalTankTank(ItemAccess attachedAccess, int tankIndex, ExtraChemicalTankTier tier) {
        super(attachedAccess, tankIndex, ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrue(),
                tier::getCapacity, tier::getTransferRate, null);
    }
}
