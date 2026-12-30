package com.jerry.mekextras.common.tier.transmitter;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.api.tier.IAdvancedTier;

import mekanism.api.tier.ITier;

/// Derives the Extras upgrade level and name from the transmitter's Mekanism tier.
public record ExtraTransmitterTier(ITier tier) implements IAdvancedTier {

    public static AdvancedTier getAdvancedTier(ITier tier) {
        return switch (tier.getBaseTier()) {
            case BASIC -> AdvancedTier.ABSOLUTE;
            case ADVANCED -> AdvancedTier.SUPREME;
            case ELITE -> AdvancedTier.COSMIC;
            case ULTIMATE -> AdvancedTier.INFINITE;
            case CREATIVE -> throw new IllegalArgumentException("Creative transmitters have no Extras tier");
        };
    }

    @Override
    public AdvancedTier getAdvanceTier() {
        return getAdvancedTier(tier);
    }

    @Override
    public String getSerializedName() {
        return getAdvanceTier().getSerializedName();
    }
}
