package com.jerry.mekextras.common.capabilities.chemical;

import com.jerry.mekextras.common.tier.ExtraChemicalTankTier;
import com.jerry.mekextras.common.tile.TileEntityExtraChemicalTank;

import mekanism.api.IContentsListener;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.transaction.ITransactionHelper;
import mekanism.api.transaction.RateLimitTracker;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;

import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;

public class ExtraChemicalTankChemicalTank extends VariableCapacityChemicalTank {

    public static ExtraChemicalTankChemicalTank create(TileEntityExtraChemicalTank tile, @Nullable IContentsListener listener) {
        Objects.requireNonNull(tile, "Chemical tank tile cannot be null");
        ExtraChemicalTankTier tier = tile.getTier();
        LongSupplier gameTimeSupplier = tile::getGameTime;
        IntSupplier rateLimit = tier::getTransferRate;
        // Only limit the internal rate to change the speed at which this can be filled or drained by an item stored in
        // a slot
        return new ExtraChemicalTankChemicalTank(tier, ITransactionHelper.INSTANCE.createInternalOnlyRateLimit(gameTimeSupplier, rateLimit),
                ITransactionHelper.INSTANCE.createInternalOnlyRateLimit(gameTimeSupplier, rateLimit), listener);
    }

    private ExtraChemicalTankChemicalTank(ExtraChemicalTankTier tier, @Nullable RateLimitTracker insertionRateLimiter, @Nullable RateLimitTracker extractionRateLimiter,
                                          @Nullable IContentsListener listener) {
        super(tier::getCapacity, ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrue(), insertionRateLimiter,
                extractionRateLimiter, null, listener);
    }
}
