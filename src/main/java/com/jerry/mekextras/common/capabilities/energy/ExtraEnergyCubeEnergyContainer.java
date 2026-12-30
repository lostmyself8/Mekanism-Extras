package com.jerry.mekextras.common.capabilities.energy;

import com.jerry.mekextras.common.tier.ExtraEnergyCubeTier;
import com.jerry.mekextras.common.tile.TileEntityExtraEnergyCube;

import mekanism.api.IContentsListener;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.transaction.ITransactionHelper;
import mekanism.api.transaction.RateLimitTracker;
import mekanism.common.capabilities.energy.VariableCapacityEnergyContainer;

import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;

public class ExtraEnergyCubeEnergyContainer extends VariableCapacityEnergyContainer {

    public static ExtraEnergyCubeEnergyContainer create(TileEntityExtraEnergyCube tile, @Nullable IContentsListener listener) {
        Objects.requireNonNull(tile, "Energy cube tile cannot be null");
        ExtraEnergyCubeTier tier = tile.getAdvanceTier();
        LongSupplier gameTimeSupplier = tile::getGameTime;
        IntSupplier rateLimit = tier::getTransferRate;
        // Only limit the internal rate to change the speed at which this can be filled or drained by an item stored in
        // a slot
        return new ExtraEnergyCubeEnergyContainer(tier, ITransactionHelper.INSTANCE.createInternalOnlyRateLimit(gameTimeSupplier, rateLimit),
                ITransactionHelper.INSTANCE.createInternalOnlyRateLimit(gameTimeSupplier, rateLimit), listener);
    }

    private ExtraEnergyCubeEnergyContainer(ExtraEnergyCubeTier tier, @Nullable RateLimitTracker insertionRateLimiter, @Nullable RateLimitTracker extractionRateLimiter,
                                           @Nullable IContentsListener listener) {
        super(tier::getCapacity, ConstantPredicates.alwaysTrue(), ConstantPredicates.alwaysTrue(), insertionRateLimiter, extractionRateLimiter, listener);
    }
}
