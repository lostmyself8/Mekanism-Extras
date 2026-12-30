package com.jerry.mekextras.api.recipes.cache;

import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ItemStackChemicalToObjectRecipe;
import mekanism.api.recipes.cache.ItemStackConstantChemicalToObjectCachedRecipe;
import mekanism.api.recipes.inputs.IInputHandler;
import mekanism.api.recipes.outputs.IOutputHandler;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

/// Mekanism tracks the chemical cost of the whole batch. The per-operation usage multiplier
/// needs the amount consumed by a single item, including when resuming a saved recipe.
public final class StackableItemStackConstantChemicalToObjectCachedRecipe<OUTPUT, RECIPE extends ItemStackChemicalToObjectRecipe<OUTPUT, ?, ?>>
                                                                         extends ItemStackConstantChemicalToObjectCachedRecipe<OUTPUT, RECIPE> {

    private final BatchUsage usage;

    public StackableItemStackConstantChemicalToObjectCachedRecipe(RECIPE recipe, BooleanSupplier recheckAllErrors, IInputHandler<Item, ItemStack> itemInputHandler,
                                                                  IInputHandler<Chemical, ChemicalStack> chemicalInputHandler, ChemicalUsageMultiplier chemicalUsage, IntConsumer chemicalUsedSoFarChanged,
                                                                  IOutputHandler<OUTPUT> outputHandler) {
        BatchUsage batch = new BatchUsage(chemicalUsage, chemicalUsedSoFarChanged);
        super(recipe, recheckAllErrors, itemInputHandler, chemicalInputHandler, batch, batch, outputHandler);
        usage = batch;
    }

    @Override
    public void loadSavedUsageSoFar(int used) {
        super.loadSavedUsageSoFar(used);
        usage.restore(used);
    }

    /// Track the per-operation cost at the time Mekanism consumes each batch. The batch size
    /// can change every tick, so the running total cannot be divided by the latest batch size.
    static final class BatchUsage implements ChemicalUsageMultiplier, IntConsumer {

        private final ChemicalUsageMultiplier multiplier;
        private final IntConsumer onUsageChanged;
        private int perOperation;
        private int currentCost;

        BatchUsage(ChemicalUsageMultiplier multiplier, IntConsumer onUsageChanged) {
            this.multiplier = Objects.requireNonNull(multiplier);
            this.onUsageChanged = Objects.requireNonNull(onUsageChanged);
        }

        void restore(int used) {
            if (used > 0) {
                perOperation = used;
            }
        }

        @Override
        public int getToUse(int batchTotal, int operatingTicks) {
            currentCost = Math.max(0, multiplier.getToUse(perOperation, operatingTicks));
            return currentCost;
        }

        @Override
        public void accept(int batchTotal) {
            perOperation = batchTotal == 0 ? 0 : Math.addExact(perOperation, currentCost);
            onUsageChanged.accept(perOperation);
        }
    }
}
