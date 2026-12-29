package com.jerry.mekextras.common.integration.mekaf.tile.factory.base;

import com.jerry.mekextras.common.integration.mekaf.inventory.slot.ExtraAdvancedFactoryOutputInventorySlot;

import mekanism.api.IContentsListener;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.cache.CachedRecipe;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.api.recipes.inputs.IInputHandler;
import mekanism.api.recipes.inputs.InputHelper;
import mekanism.api.recipes.outputs.IOutputHandler;
import mekanism.api.recipes.outputs.OutputHelper;
import mekanism.common.CommonWorldTickHandler;
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.integration.computer.ComputerException;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.recipe.lookup.monitor.FactoryRecipeCacheLookupMonitor;
import mekanism.common.tile.component.ITileComponent;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.component.config.slot.ChemicalSlotInfo;
import mekanism.common.tile.component.config.slot.InventorySlotInfo;
import mekanism.common.upgrade.IUpgradeData;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.jerry.mekaf.common.content.blocktype.IAdvancedFactoryType;
import com.jerry.mekaf.common.upgrade.ChemicalToItemUpgradeData;
import com.jerry.mekmm.common.util.ChemicalStackMap;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.ToIntBiFunction;

public abstract class TileEntityExtraChemicalToItemFactory<RECIPE extends MekanismRecipe<?>, TYPE extends IAdvancedFactoryType<?>> extends TileEntityExtraAdvancedFactoryBase<RECIPE, TYPE> {

    protected CIProcessInfo[] processInfoTanks;
    public ExtraAdvancedFactoryOutputInventorySlot[] outputSlot;
    public IChemicalTank[] inputTank;

    public List<IChemicalTank> inputChemicalTanks;
    public List<IInventorySlot> outputItemSlots;

    protected TileEntityExtraChemicalToItemFactory(Holder<Block> blockProvider, BlockPos pos, BlockState state, List<RecipeError> errorTypes, Set<RecipeError> globalErrorTypes, TYPE type) {
        super(blockProvider, pos, state, errorTypes, globalErrorTypes, type);
        inputChemicalTanks = new ArrayList<>();
        outputItemSlots = new ArrayList<>();

        // 由于化学品储罐的添加顺序在物品槽位之前，所以这里需要在构造器中初始化processInfoSlots
        processInfoTanks = new CIProcessInfo[tier.processes];
        for (int i = 0; i < tier.processes; i++) {
            processInfoTanks[i] = new CIProcessInfo(i, inputTank[i], outputSlot[i]);
        }

        for (CIProcessInfo info : processInfoTanks) {
            inputChemicalTanks.add(info.inputTank());
            outputItemSlots.add(info.outputSlot());
        }

        ConfigInfo itemConfig = configComponent.getConfig(TransmissionType.ITEM);
        if (itemConfig != null) {
            itemConfig.addSlotInfo(DataType.OUTPUT, new InventorySlotInfo(false, true, outputItemSlots));
            IInventorySlot extraSlot = getExtraSlot();
            if (extraSlot != null) {
                itemConfig.addSlotInfo(DataType.EXTRA, new InventorySlotInfo(true, true, extraSlot));
            }
            itemConfig.addSlotInfo(DataType.ENERGY, new InventorySlotInfo(true, true, energySlot));
        }
        ConfigInfo chemicalConfig = configComponent.getConfig(TransmissionType.CHEMICAL);
        if (chemicalConfig != null) {
            chemicalConfig.addSlotInfo(DataType.INPUT, new ChemicalSlotInfo(true, false, inputChemicalTanks));
        }
    }

    @Override
    protected void addTanks(ChemicalTankHelper builder, IContentsListener listener, IContentsListener updateSortingListener) {
        inputTank = new IChemicalTank[tier.processes];
        chemicalInputHandlers = new IInputHandler[tier.processes];
        for (int i = 0; i < tier.processes; i++) {
            int index = i;
            inputTank[i] = BasicChemicalTank.inputModern(MAX_CHEMICAL * tier.processes * tier.processes, this::isValidInputChemical,
                    stack -> isChemicalValidForTank(stack) && inputProducesOutput(index, stack, outputSlot[index], false), recipeCacheLookupMonitors[index]);
            builder.addTank(inputTank[i]);
            chemicalInputHandlers[i] = InputHelper.getInputHandler(inputTank[i], RecipeError.NOT_ENOUGH_INPUT);
        }
    }

    @Override
    protected void addSlots(InventorySlotHelper builder, IContentsListener listener, IContentsListener updateSortingListener) {
        outputSlot = new ExtraAdvancedFactoryOutputInventorySlot[tier.processes];
        itemOutputHandlers = new IOutputHandler[tier.processes];
        for (int i = 0; i < tier.processes; i++) {
            FactoryRecipeCacheLookupMonitor<RECIPE> lookupMonitor = recipeCacheLookupMonitors[i];
            IContentsListener updateSortingAndUnpause = () -> {
                updateSortingListener.onContentsChanged();
                lookupMonitor.unpause();
            };
            int index = i;
            outputSlot[i] = ExtraAdvancedFactoryOutputInventorySlot.at(this, updateSortingAndUnpause, getXPos(i), 70);
            builder.addSlot(outputSlot[i]).tracksWarnings(slot -> slot.warning(WarningType.NO_SPACE_IN_OUTPUT, getWarningCheck(RecipeError.NOT_ENOUGH_OUTPUT_SPACE, index)));
            itemOutputHandlers[i] = OutputHelper.getOutputHandler(outputSlot[i], RecipeError.NOT_ENOUGH_OUTPUT_SPACE);
        }
    }

    @Override
    public int UpperTankCount() {
        return 1;
    }

    @Override
    public int getTankCount() {
        return 1;
    }

    public boolean inputProducesOutput(int process, @NotNull ChemicalStack fallbackInput, @NotNull IInventorySlot outputSlot, boolean updateCache) {
        return outputSlot.isEmpty() || getRecipeForInput(process, fallbackInput, outputSlot, updateCache) != null;
    }

    @Contract("null, _ -> false")
    protected abstract boolean isCachedRecipeValid(@Nullable CachedRecipe<RECIPE> cached, @NotNull ChemicalStack stack);

    @Nullable
    protected RECIPE getRecipeForInput(int process, @NotNull ChemicalStack fallbackInput, @NotNull IInventorySlot outputSlot, boolean updateCache) {
        if (!CommonWorldTickHandler.flushTagAndRecipeCaches) {
            // If our recipe caches are valid, grab our cached recipe and see if it is still valid
            CachedRecipe<RECIPE> cached = getCachedRecipe(process);
            if (isCachedRecipeValid(cached, fallbackInput)) {
                // Our input matches the recipe we have cached for this tank
                return cached.getRecipe();
            }
        }
        // If there is no cached chemical input, or it doesn't match our fallback then it is an out of date cache, so we
        // ignore the fact that we have a cache
        RECIPE foundRecipe = findRecipe(process, fallbackInput, outputSlot);
        if (foundRecipe == null) {
            // We could not find any valid recipe for the given chemical that matches the items in the current output
            // slots
            return null;
        }
        if (updateCache) {
            // If we want to update the cache, then create a new cache with the recipe we found and update the cache
            recipeCacheLookupMonitors[process].updateCachedRecipe(foundRecipe);
        }
        return foundRecipe;
    }

    @Nullable
    protected abstract RECIPE findRecipe(int process, @NotNull ChemicalStack fallbackInput, @NotNull IInventorySlot outputSlot);

    public abstract boolean isChemicalValidForTank(@NotNull ChemicalStack stack);

    /**
     * Like isChemicalValidForTank makes no assumptions about current stored types
     */
    public abstract boolean isValidInputChemical(@NotNull ChemicalStack stack);

    protected abstract int getNeededInput(RECIPE recipe, ChemicalStack inputStack);

    @Override
    public void parseUpgradeData(HolderLookup.Provider provider, @NotNull IUpgradeData upgradeData) {
        if (upgradeData instanceof ChemicalToItemUpgradeData data) {
            redstone = data.redstone;
            setControlType(data.controlType);
            sorting = data.sorting;
            energySlot.deserializeNBT(provider, data.energySlot.serializeNBT(provider));
            System.arraycopy(data.progress, 0, progress, 0, data.progress.length);
            for (int i = 0; i < data.inputTanks.size(); i++) {
                // Copy the stack using NBT so that if it is not actually valid due to a reload we don't crash
                inputChemicalTanks.get(i).deserializeNBT(provider, data.inputTanks.get(i).serializeNBT(provider));
            }
            for (int i = 0; i < data.outputSlots.size(); i++) {
                outputItemSlots.get(i).setStack(data.outputSlots.get(i).getStack());
            }
            for (ITileComponent component : getComponents()) {
                component.read(data.components, provider);
            }
            getEnergyContainer().setEnergy(data.energyContainer.getEnergy());
        } else {
            super.parseUpgradeData(provider, upgradeData);
        }
    }

    // Methods relating to IComputerTile
    @ComputerMethod
    ChemicalStack getInput(int process) throws ComputerException {
        validateValidProcess(process);
        return processInfoTanks[process].inputTank().getStack();
    }

    @ComputerMethod
    IChemicalTank getInputTank(int process) throws ComputerException {
        validateValidProcess(process);
        return inputTank[process];
    }

    @ComputerMethod
    ItemStack getOutput(int process) throws ComputerException {
        validateValidProcess(process);
        return processInfoTanks[process].outputSlot().getStack();
    }
    // End methods IComputerTile

    protected void sortInventoryOrTank() {
        Map<ChemicalStack, CIRecipeProcessInfo<RECIPE>> processes = ChemicalStackMap.createTypeAndComponentsMap();
        List<CIProcessInfo> emptyProcesses = new ArrayList<>();
        for (CIProcessInfo processInfo : processInfoTanks) {
            IChemicalTank inputTank = processInfo.inputTank();
            if (inputTank.isEmpty()) {
                emptyProcesses.add(processInfo);
            } else {
                ChemicalStack inputStack = inputTank.getStack();
                CIRecipeProcessInfo<RECIPE> recipeProcessInfo = processes.computeIfAbsent(inputStack, i -> new CIRecipeProcessInfo<>());
                recipeProcessInfo.processes.add(processInfo);
                recipeProcessInfo.totalCount += inputStack.getAmount();
                if (recipeProcessInfo.lazyMinPerTank == null && !CommonWorldTickHandler.flushTagAndRecipeCaches) {
                    // If we don't have a lazily initialized min per tank calculation set for it yet
                    // and our cache is not invalid/out of date due to a reload
                    CachedRecipe<RECIPE> cachedRecipe = getCachedRecipe(processInfo.process());
                    if (isCachedRecipeValid(cachedRecipe, inputStack)) {
                        recipeProcessInfo.chemical = inputStack;
                        recipeProcessInfo.recipe = cachedRecipe.getRecipe();
                        // And our current process has a cached recipe then set the lazily initialized per tank value
                        // Note: If something goes wrong, and we end up with zero as how much we need as an input
                        // we just bump the value up to one to make sure we properly handle it
                        recipeProcessInfo.lazyMinPerTank = (info, factory) -> factory.getNeededInput(info.recipe, (ChemicalStack) info.chemical);
                    }
                }
            }
        }
        if (processes.isEmpty()) {
            // If all input tanks are empty, just exit
            return;
        }
        for (Map.Entry<ChemicalStack, CIRecipeProcessInfo<RECIPE>> entry : processes.entrySet()) {
            CIRecipeProcessInfo<RECIPE> recipeProcessInfo = entry.getValue();
            if (recipeProcessInfo.lazyMinPerTank == null) {
                recipeProcessInfo.chemical = entry.getKey();
                // If we don't have a lazy initializer for our minPerTank setup, that means that there is
                // no valid cached recipe for any of the tanks of this type currently, so we want to try and
                // get the recipe we will have for the first tank, once we end up with more chemicals in the stack
                recipeProcessInfo.lazyMinPerTank = (info, factory) -> {
                    // Note: We put all of this logic in the lazy init, so that we don't actually call any of this
                    // until it is needed. That way if we have no empty tanks and all our input tanks are filled
                    // we don't do any extra processing here, and can properly short circuit
                    ChemicalStack chemical = (ChemicalStack) info.chemical;
                    CIProcessInfo processInfo = info.processes.getFirst();
                    ChemicalStack largerInput = chemical.copyWithAmount(Math.min(processInfo.inputTank().getCapacity(), info.totalCount));
                    // Try getting a recipe for our input with a larger size, and update the cache if we find one
                    info.recipe = factory.getRecipeForInput(processInfo.process(), largerInput, processInfo.outputSlot(), true);
                    if (info.recipe != null) {
                        return factory.getNeededInput(info.recipe, largerInput);
                    }
                    return 1;
                };
            }
        }
        if (!emptyProcesses.isEmpty()) {
            // If we have any empty tanks, we need to factor them in as valid tanks for chemicals to transferred to
            addEmptyTanksAsTargets(processes, emptyProcesses);
            // Note: Any remaining empty tanks are "ignored" as we don't have any
            // spare chemicals to distribute to them
        }
        // Distribute chemicals among the tanks
        distributeChemicals(processes);
    }

    protected void addEmptyTanksAsTargets(Map<ChemicalStack, CIRecipeProcessInfo<RECIPE>> processes, List<CIProcessInfo> emptyProcesses) {
        for (Map.Entry<ChemicalStack, CIRecipeProcessInfo<RECIPE>> entry : processes.entrySet()) {
            CIRecipeProcessInfo<RECIPE> recipeProcessInfo = entry.getValue();
            long minPerTank = recipeProcessInfo.getMinPerTank(this);
            long maxTanks = recipeProcessInfo.totalCount / minPerTank;
            if (maxTanks <= 1) {
                // If we don't have enough to even fill the input for a tank for a single recipe; skip
                continue;
            }
            // Otherwise, if we have at least enough chemicals for two tanks see how many we already have with chemicals
            // in them
            int processAmount = recipeProcessInfo.processes.size();
            if (maxTanks <= processAmount) {
                // If we don't have enough extra to fill another tank skip
                continue;
            }
            // Note: This is some arbitrary input stack one of the stacks contained
            ChemicalStack sourceStack = entry.getKey();
            long emptyToAdd = maxTanks - processAmount;
            int added = 0;
            List<CIProcessInfo> toRemove = new ArrayList<>();
            for (CIProcessInfo emptyProcess : emptyProcesses) {
                if (inputProducesOutput(emptyProcess.process(), sourceStack, emptyProcess.outputSlot(), true)) {
                    // If the input is valid for the stuff in the empty process' output slot
                    // then add our empty process to our recipeProcessInfo, and mark
                    // the empty process as accounted for
                    recipeProcessInfo.processes.add(emptyProcess);
                    toRemove.add(emptyProcess);
                    added++;
                    if (added >= emptyToAdd) {
                        // If we added as many as we could based on how much input we have; exit
                        break;
                    }
                }
            }
            emptyProcesses.removeAll(toRemove);
            if (emptyProcesses.isEmpty()) {
                // We accounted for all our empty processes, stop looking at inputs
                // for purposes of distributing empty tanks among them
                break;
            }
        }
    }

    protected void distributeChemicals(Map<ChemicalStack, CIRecipeProcessInfo<RECIPE>> processes) {
        for (Map.Entry<ChemicalStack, CIRecipeProcessInfo<RECIPE>> entry : processes.entrySet()) {
            CIRecipeProcessInfo<RECIPE> recipeProcessInfo = entry.getValue();
            long processAmount = recipeProcessInfo.processes.size();
            if (processAmount == 1) {
                // If there is only one process with the chemical in it; short-circuit, no balancing is needed
                continue;
            }
            ChemicalStack chemical = entry.getKey();
            long maxAmount = recipeProcessInfo.processes.getFirst().inputTank().getCapacity();
            long numberPerTank = recipeProcessInfo.totalCount / processAmount;
            if (numberPerTank == maxAmount) {
                // If all the tanks are already maxed out; short-circuit, no balancing is needed
                continue;
            }
            long remainder = recipeProcessInfo.totalCount % processAmount;
            long minPerTank = recipeProcessInfo.getMinPerTank(this);
            if (minPerTank > 1) {
                long perTankRemainder = numberPerTank % minPerTank;
                if (perTankRemainder > 0) {
                    // Reduce the number we distribute per tank by what our excess
                    // is if we are trying to balance it by the size of the input
                    // required by the recipe
                    numberPerTank -= perTankRemainder;
                    // and then add how many chemicals we removed to our remainder
                    remainder += perTankRemainder * processAmount;
                    // Note: After this processing the remainder is at most:
                    // processAmount - 1 + processAmount * (minPerTank - 1) =
                    // processAmount - 1 + processAmount * minPerTank - processAmount =
                    // processAmount * minPerTank - 1
                    // Which means that reducing the remainder by minPerTank for each
                    // tank while we still have a remainder, will make sure
                }
                if (numberPerTank + minPerTank > maxAmount) {
                    // If adding how much we want per tank would cause the tank to overflow
                    // we reduce how much we set per tank to how much there is room for
                    // Note: we can do this safely because while our remainder may be
                    // processAmount * minPerTank - 1 (as shown above), if we are in
                    // this if statement, that means that we really have at most:
                    // processAmount * maxStackSize - 1 chemicals being distributed and
                    // have: processAmount * numberPerTank + remainder
                    // which means that our remainder is actually at most:
                    // processAmount * (maxStackSize - numberPerTank) - 1
                    // so we can safely set our per tank distribution to maxStackSize - numberPerTank
                    minPerTank = maxAmount - numberPerTank;
                }
            }
            for (int i = 0; i < processAmount; i++) {
                CIProcessInfo processInfo = recipeProcessInfo.processes.get(i);
                IChemicalTank inputTank = processInfo.inputTank();
                long sizeForTank = numberPerTank;
                if (remainder > 0) {
                    // If we have a remainder, factor it into our tanks
                    if (remainder > minPerTank) {
                        // If our remainder is greater than how much we need to fill out the min amount for the tank
                        // based
                        // on the recipe then, to keep it distributed as evenly as possible, increase our size for the
                        // tank
                        // by how much we need, and decrease our remainder by that amount
                        sizeForTank += minPerTank;
                        remainder -= minPerTank;
                    } else {
                        // Otherwise, add our entire remainder to the size for tank, and mark our remainder as fully
                        // used
                        sizeForTank += remainder;
                        remainder = 0;
                    }
                }
                if (inputTank.isEmpty()) {
                    // Note: sizeForTank should never be zero here as we would not have added
                    // the empty tank to this chemical's distribution grouping if it would not
                    // end up getting any chemicals; check it just in case though before creating
                    // a stack for the tank and setting it
                    if (sizeForTank > 0) {
                        // Note: We use setStackUnchecked here, as there is a very small chance that
                        // the stack is not actually valid for the tank because of a reload causing
                        // recipes to change. If this is the case, then we want to properly not crash,
                        // but we would rather not add any extra overhead about revalidating the chemical
                        // each time as it can get somewhat expensive.
                        inputTank.setStackUnchecked(chemical.copyWithAmount(sizeForTank));
                    }
                } else {
                    // Tank is not currently empty
                    if (sizeForTank == 0) {
                        // If the amount of the chemical we want to set it to is zero (all got used by earlier stacks,
                        // which
                        // might
                        // happen if the recipe requires a stacked input (minPerTank > 1)), then we need to set the tank
                        // to empty
                        inputTank.setEmpty();
                    } else if (inputTank.getStack().getAmount() != sizeForTank) {
                        inputTank.setStackUnchecked(chemical.copyWithAmount(sizeForTank));
                    }
                }
            }
        }
    }

    public record CIProcessInfo(int process, @NotNull IChemicalTank inputTank, @NotNull IInventorySlot outputSlot) {}

    protected static class CIRecipeProcessInfo<RECIPE extends MekanismRecipe<?>> {

        private final List<CIProcessInfo> processes = new ArrayList<>();
        @Nullable
        private ToIntBiFunction<CIRecipeProcessInfo<RECIPE>, TileEntityExtraChemicalToItemFactory<RECIPE, ?>> lazyMinPerTank;
        private Object chemical;
        private RECIPE recipe;
        private long minPerTank = 1;
        private long totalCount;

        public long getMinPerTank(TileEntityExtraChemicalToItemFactory<RECIPE, ?> factory) {
            if (lazyMinPerTank != null) {
                // Get the value lazily
                minPerTank = Math.max(1, lazyMinPerTank.applyAsInt(this, factory));
                lazyMinPerTank = null;
            }
            return minPerTank;
        }
    }
}
