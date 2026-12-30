package com.jerry.mekextras.common.attachments.containers.energy;

import com.jerry.mekextras.common.registries.ExtraDataComponents;
import com.jerry.mekextras.common.tier.ExtraEnergyCubeTier;

import mekanism.api.functions.ConstantPredicates;
import mekanism.common.component.containers.energy.ComponentBackedEnergyContainer;

import net.neoforged.neoforge.transfer.access.ItemAccess;

import java.util.Objects;

public class ExtraComponentBackedEnergyCubeContainer extends ComponentBackedEnergyContainer {

    public static ExtraComponentBackedEnergyCubeContainer create(ItemAccess attachedAccess) {
        ExtraEnergyCubeTier tier = attachedAccess.getResource().get(ExtraDataComponents.ENERGY_CUBE_TIER);
        Objects.requireNonNull(tier, "Attached to should always have an energy cube tier defined");
        return new ExtraComponentBackedEnergyCubeContainer(attachedAccess, tier);
    }

    private ExtraComponentBackedEnergyCubeContainer(ItemAccess attachedAccess, ExtraEnergyCubeTier tier) {
        super(attachedAccess, ConstantPredicates.alwaysTrue(), ConstantPredicates.alwaysTrue(), tier::getCapacity, tier::getTransferRate);
    }
}
