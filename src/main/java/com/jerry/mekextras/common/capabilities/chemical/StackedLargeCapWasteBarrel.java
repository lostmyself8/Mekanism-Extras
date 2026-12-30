package com.jerry.mekextras.common.capabilities.chemical;

import com.jerry.mekextras.common.tile.TileEntityLargeCapRadioactiveWasteBarrel;

import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.chemical.ChemicalAttributeValidator;
import mekanism.api.chemical.ChemicalResource;
import mekanism.api.datamaps.chemical.attribute.ChemicalRadioactivity;
import mekanism.api.datamaps.chemical.attribute.IChemicalAttribute;
import mekanism.api.functions.ConstantPredicates;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;
import mekanism.common.util.WorldUtils;

import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import org.jetbrains.annotations.Range;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class StackedLargeCapWasteBarrel extends VariableCapacityChemicalTank {

    private record WasteValidator(TileEntityLargeCapRadioactiveWasteBarrel tile) implements ChemicalAttributeValidator {

        @Override
        public boolean validate(IChemicalAttribute attr) {
            return attr instanceof ChemicalRadioactivity;
        }

        @Override
        public boolean process(ChemicalResource chemical) {
            var level = tile.getLevel();
            return chemical.isRadioactive(level == null ? null : level.registryAccess());
        }
    }

    public static StackedLargeCapWasteBarrel create(TileEntityLargeCapRadioactiveWasteBarrel tile, @Nullable IContentsListener listener) {
        Objects.requireNonNull(tile, "Radioactive Waste Barrel tile entity cannot be null");
        return new StackedLargeCapWasteBarrel(tile, listener);
    }

    private final TileEntityLargeCapRadioactiveWasteBarrel tile;

    protected StackedLargeCapWasteBarrel(TileEntityLargeCapRadioactiveWasteBarrel tile, @Nullable IContentsListener listener) {
        super(tile.getTier()::getCapacity, ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(),
                ConstantPredicates.alwaysTrue(), null, null, new WasteValidator(tile), listener);
        this.tile = tile;
    }

    @Override
    @Range(from = 0, to = Integer.MAX_VALUE)
    public int insert(ChemicalResource resource, @Range(from = 0, to = Integer.MAX_VALUE) int amount, TransactionContext transaction, AutomationType automationType) {
        int inserted = super.insert(resource, amount, transaction, automationType);
        // Ensure we have the same type of gas stored as we failed to insert, in which case we want to try to insert to
        // the one above
        if (inserted < amount && resource().equals(resource)) {
            // If we have any leftover check if we can send it to the tank that is above
            TileEntityLargeCapRadioactiveWasteBarrel tileAbove = WorldUtils.getTileEntity(TileEntityLargeCapRadioactiveWasteBarrel.class, this.tile.getLevel(), this.tile.getBlockPos().above());
            if (tileAbove != null) {
                // Note: We do external so that it is not limited by the internal rate limits
                inserted += tileAbove.getChemicalTank().insert(resource, amount - inserted, transaction, AutomationType.EXTERNAL);
            }
        }
        return inserted;
    }
}
