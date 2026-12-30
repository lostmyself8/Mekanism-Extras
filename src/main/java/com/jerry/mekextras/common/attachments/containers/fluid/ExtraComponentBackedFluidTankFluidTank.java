package com.jerry.mekextras.common.attachments.containers.fluid;

import com.jerry.mekextras.common.registries.ExtraDataComponents;
import com.jerry.mekextras.common.tier.ExtraFluidTankTier;

import mekanism.api.functions.ConstantPredicates;
import mekanism.common.component.containers.fluid.ComponentBackedFluidTank;

import net.neoforged.neoforge.transfer.access.ItemAccess;

import java.util.Objects;

public class ExtraComponentBackedFluidTankFluidTank extends ComponentBackedFluidTank {

    public static ExtraComponentBackedFluidTankFluidTank create(ItemAccess attachedAccess, int tankIndex) {
        ExtraFluidTankTier tier = attachedAccess.getResource().get(ExtraDataComponents.FLUID_TANK_TIER);
        Objects.requireNonNull(tier, "Attached to should always have a fluid tank tier defined");
        return new ExtraComponentBackedFluidTankFluidTank(attachedAccess, tankIndex, tier);
    }

    private ExtraComponentBackedFluidTankFluidTank(ItemAccess attachedAccess, int tankIndex, ExtraFluidTankTier tier) {
        super(attachedAccess, tankIndex, ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrue(), tier::getCapacity, tier::getTransferRate);
    }
}
