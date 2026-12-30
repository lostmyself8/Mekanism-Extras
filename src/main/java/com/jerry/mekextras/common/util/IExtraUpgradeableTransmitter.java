package com.jerry.mekextras.common.util;

import com.jerry.mekextras.api.tier.ExtraAlloyTier;

import mekanism.api.tier.IAlloyTier;
import mekanism.common.content.network.transmitter.IUpgradeableTransmitter;
import mekanism.common.upgrade.transmitter.TransmitterUpgradeData;

/// Uses the Extras upgrade sequence while sharing Mekanism's transactional transmitter state transfer.
public interface IExtraUpgradeableTransmitter<DATA extends TransmitterUpgradeData> extends IUpgradeableTransmitter<DATA> {

    /// Only Extras alloys can advance an Extras transmitter by one tier in a mixed network.
    @Override
    default boolean canUpgrade(IAlloyTier alloyTier) {
        return alloyTier instanceof ExtraAlloyTier && IUpgradeableTransmitter.super.canUpgrade(alloyTier);
    }
}
