package com.jerry.mekextras.api.recipes.outputs;

import mekanism.api.AutomationType;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.recipes.SawmillRecipe.ChanceOutput;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.api.recipes.outputs.IOutputHandler;
import mekanism.api.recipes.outputs.OutputHelper;
import mekanism.api.resource.IResourceContainer;

import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class ExtraOutputHelper {

    private ExtraOutputHelper() {}

    public static IOutputHandler<ItemStackTemplate> getOutputHandler(IInventorySlot slot, RecipeError notEnoughSpaceError) {
        Objects.requireNonNull(slot, "Slot cannot be null.");
        Objects.requireNonNull(notEnoughSpaceError, "Not enough space error cannot be null.");
        IOutputHandler<ItemStackTemplate> delegate = OutputHelper.getOutputHandler(slot, notEnoughSpaceError);
        return new IOutputHandler<>() {

            @Override
            public boolean handleOutput(@Nullable ItemStackTemplate toOutput, int operations, TransactionContext transaction) {
                return delegate.handleOutput(toOutput, operations, transaction);
            }

            @Override
            public void calculateOperationsCanSupport(OperationTracker tracker, ItemStackTemplate toOutput) {
                ExtraOutputHelper.calculateOperationsCanSupport(tracker, notEnoughSpaceError, slot, toOutput);
            }
        };
    }

    /// Wraps two inventory slots, a "main" slot, and a "secondary" slot into an [IOutputHandler] for handling [ChanceOutput]s.
    ///
    /// @param mainSlot                         Main slot to wrap.
    /// @param secondarySlot                    Secondary slot to wrap.
    /// @param mainSlotNotEnoughSpaceError      The error to apply if the main output causes the recipe to not be able to perform any operations.
    /// @param secondarySlotNotEnoughSpaceError The error to apply if the secondary output causes the recipe to not be able to perform any operations.
    public static IOutputHandler<ChanceOutput> getOutputHandler(IInventorySlot mainSlot, RecipeError mainSlotNotEnoughSpaceError,
                                                                IInventorySlot secondarySlot, RecipeError secondarySlotNotEnoughSpaceError) {
        Objects.requireNonNull(mainSlot, "Main slot cannot be null.");
        Objects.requireNonNull(secondarySlot, "Secondary/Extra slot cannot be null.");
        Objects.requireNonNull(mainSlotNotEnoughSpaceError, "Main slot not enough space error cannot be null.");
        Objects.requireNonNull(secondarySlotNotEnoughSpaceError, "Secondary/Extra slot not enough space error cannot be null.");
        IOutputHandler<ChanceOutput> delegate = OutputHelper.getOutputHandler(mainSlot, mainSlotNotEnoughSpaceError, secondarySlot, secondarySlotNotEnoughSpaceError);
        return new IOutputHandler<>() {

            @Override
            public boolean handleOutput(@Nullable ChanceOutput toOutput, int operations, TransactionContext transaction) {
                return delegate.handleOutput(toOutput, operations, transaction);
            }

            @Override
            public void calculateOperationsCanSupport(OperationTracker tracker, ChanceOutput toOutput) {
                ExtraOutputHelper.calculateOperationsCanSupport(tracker, mainSlotNotEnoughSpaceError, mainSlot, toOutput.getMainOutput());
                if (tracker.shouldContinueChecking()) {
                    ExtraOutputHelper.calculateOperationsCanSupport(tracker, secondarySlotNotEnoughSpaceError, secondarySlot, toOutput.getMaxSecondaryOutput());
                }
            }
        };
    }

    private static void calculateOperationsCanSupport(OperationTracker tracker, RecipeError notEnoughSpace, IInventorySlot slot, @Nullable ItemStackTemplate toOutput) {
        // If our output is empty, we have nothing to add, so we treat it as being able to fit all
        if (toOutput != null) {
            calculateOperationsCanSupport(tracker, notEnoughSpace, slot, ItemResource.of(toOutput), toOutput.count(), Integer.MAX_VALUE);
        }
    }

    private static <RESOURCE extends Resource> void calculateOperationsCanSupport(OperationTracker tracker, RecipeError notEnoughSpace, IResourceContainer<RESOURCE> container,
                                                                                  RESOURCE toOutput, int outputSize, int maxStackSize) {
        // If our output is empty, we have nothing to add, so we treat it as being able to fit all
        if (!toOutput.isEmpty()) {
            try (Transaction simulation = tracker.openSimulation()) {
                // Try inserting an amount corresponding to the maximum size of the output
                int amountUsed = container.insert(toOutput, maxStackSize, simulation, AutomationType.INTERNAL);
                // Divide the amount we can actually use by the amount one output operation is equal to, capping it at
                // the max we were told about
                int operations = amountUsed / outputSize;
                tracker.updateOperations(operations);
                if (operations == 0) {
                    if (amountUsed == 0 && !container.isFull()) {
                        tracker.addError(RecipeError.INPUT_DOESNT_PRODUCE_OUTPUT);
                    } else {
                        tracker.addError(notEnoughSpace);
                    }
                }
            }
        }
    }
}
