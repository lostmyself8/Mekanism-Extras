package com.jerry.mekextras.common.tier;

import com.jerry.mekextras.api.tier.IAdvancedTier;

import mekanism.common.tier.IStorageTier;

import net.minecraft.network.chat.TextColor;

/// Exposes Extras capacities and transfer limits through Mekanism's storage tier API.
public interface IAdvancedStorageTier extends IAdvancedTier, IStorageTier {

    /// Capacity tooltips use the Extras level's color even when a Mekanism base tier is requested.
    @Override
    default TextColor getTextColor() {
        return getAdvanceTier().getTextColor();
    }
}
