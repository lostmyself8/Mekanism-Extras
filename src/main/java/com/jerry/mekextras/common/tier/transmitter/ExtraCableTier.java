package com.jerry.mekextras.common.tier.transmitter;

import com.jerry.mekextras.common.config.ExtraConfig;

import mekanism.common.tier.CableTier;

public class ExtraCableTier {

    public static long getCapacityAsLong(CableTier tier) {
        return switch (tier) {
            case BASIC -> ExtraConfig.extraTierConfig.absoluteUniversalCableCapacity.get();
            case ADVANCED -> ExtraConfig.extraTierConfig.supremeUniversalCableCapacity.get();
            case ELITE -> ExtraConfig.extraTierConfig.cosmicUniversalCableCapacity.get();
            case ULTIMATE -> ExtraConfig.extraTierConfig.infiniteUniversalCableCapacity.get();
        };
    }
}
