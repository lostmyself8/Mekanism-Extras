package com.jerry.mekextras.api.tier;

import mekanism.api.tier.BaseTier;
import mekanism.api.tier.ITier;

/// Associates each Extras machine or material with its own progression and the corresponding Mekanism tier.
public interface IAdvancedTier extends ITier {

    /// Returns the Extras level used by tier installers, names and colors.
    AdvancedTier getAdvanceTier();

    /// Maps the four upgrade steps to Mekanism's non-creative tiers for shared tier-aware code.
    @Override
    default BaseTier getBaseTier() {
        return switch (getAdvanceTier()) {
            case ABSOLUTE -> BaseTier.BASIC;
            case SUPREME -> BaseTier.ADVANCED;
            case COSMIC -> BaseTier.ELITE;
            case INFINITE -> BaseTier.ULTIMATE;
        };
    }
}
