package com.jerry.mekextras.common.content.matrix;

import com.jerry.mekextras.common.tile.multiblock.TileEntityExtraInductionCell;
import com.jerry.mekextras.common.tile.multiblock.TileEntityExtraInductionProvider;
import com.jerry.mekextras.common.tile.multiblock.TileEntityReinforcedInductionCasing;
import com.jerry.mekextras.common.tile.multiblock.TileEntityReinforcedInductionPort;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.common.integration.computer.BaseComputerHelper;
import mekanism.common.integration.computer.Convertable;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.integration.computer.annotation.WrappingComputerMethod;
import mekanism.common.integration.energy.BlockEnergyCapabilityCache;
import mekanism.common.inventory.container.slot.SlotOverlay;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.inventory.slot.EnergyInventorySlot;
import mekanism.common.lib.multiblock.IValveHandler.ValveData;
import mekanism.common.lib.multiblock.MultiblockCache.CacheSubstance;
import mekanism.common.lib.multiblock.MultiblockData;
import mekanism.common.lib.multiblock.Structure;
import mekanism.common.util.CableUtils;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.WorldUtils;

import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class ReinforcedMatrixMultiblockData extends MultiblockData {

    public static final String STATS_TAB = "stats";
    static final String EXACT_ENERGY_DESCRIPTION = "Exact decimal value in J without a unit suffix.";
    static final String EXACT_RATE_DESCRIPTION = "Exact decimal value in J/t without a unit suffix.";

    private final List<EnergyOutputTarget> energyOutputTargets = new ArrayList<>();
    @NotNull
    private final ReinforcedMatrixEnergyContainer energyContainer;

    // SyncMapper tracks the individual longs and writes updates into the array returned on the client.
    @ContainerSync(getter = "getLastOutputParts")
    private final long[] clientLastOutput = new long[2];
    @ContainerSync(getter = "getLastInputParts")
    private final long[] clientLastInput = new long[2];
    @ContainerSync(getter = "getEnergyParts")
    private final long[] clientEnergy = new long[2];
    @ContainerSync(tags = STATS_TAB, getter = "getTransferCapParts")
    private final long[] clientMaxTransfer = new long[2];
    @ContainerSync(getter = "getMaxEnergyParts")
    private final long[] clientMaxEnergy = new long[2];

    @ContainerSync(tags = STATS_TAB, getter = "getProviderCount")
    private int clientProviders;
    @ContainerSync(tags = STATS_TAB, getter = "getCellCount")
    private int clientCells;

    @NotNull
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getInputItem", docPlaceholder = "input slot")
    final EnergyInventorySlot energyInputSlot;
    @NotNull
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getOutputItem", docPlaceholder = "output slot")
    final EnergyInventorySlot energyOutputSlot;

    public ReinforcedMatrixMultiblockData(TileEntityReinforcedInductionCasing tile) {
        super(tile);
        energyContainers.add(energyContainer = new ReinforcedMatrixEnergyContainer(this));
        inventorySlots.add(energyInputSlot = EnergyInventorySlot.drain(energyContainer, this, 146, 21));
        inventorySlots.add(energyOutputSlot = EnergyInventorySlot.fillOrConvert(energyContainer, tile::getLevel, this, 146, 51));
        energyInputSlot.setSlotOverlay(SlotOverlay.PLUS);
        energyOutputSlot.setSlotOverlay(SlotOverlay.MINUS);
    }

    @Override
    protected int getMultiblockRedstoneLevel() {
        MatrixEnergy stored = getExactEnergy();
        MatrixEnergy capacity = getExactMaxEnergy();
        return stored.isZero() || capacity.isZero() ? 0 : 1 + stored.scale(14, capacity);
    }

    @Override
    protected boolean shouldCap(CacheSubstance<?, ?> type) {
        return type != CacheSubstance.ENERGY;
    }

    public void addCell(TileEntityExtraInductionCell cell) {
        energyContainer.addCell(cell.getBlockPos(), cell);
    }

    public void addProvider(TileEntityExtraInductionProvider provider) {
        energyContainer.addProvider(provider.getBlockPos(), provider);
    }

    @NotNull
    public ReinforcedMatrixEnergyContainer getEnergyContainer() {
        return energyContainer;
    }

    private static long[] writeParts(long[] parts, MatrixEnergy energy) {
        parts[0] = energy.high();
        parts[1] = energy.low();
        return parts;
    }

    public long[] getEnergyParts() {
        return isRemote() ? clientEnergy : writeParts(clientEnergy, energyContainer.getExactEnergy());
    }

    public long[] getMaxEnergyParts() {
        return isRemote() ? clientMaxEnergy : writeParts(clientMaxEnergy, energyContainer.getExactMaxEnergy());
    }

    public long[] getTransferCapParts() {
        return isRemote() ? clientMaxTransfer : writeParts(clientMaxTransfer, energyContainer.getExactTransferCap());
    }

    public long[] getLastInputParts() {
        return isRemote() ? clientLastInput : writeParts(clientLastInput, energyContainer.getExactLastInput());
    }

    public long[] getLastOutputParts() {
        return isRemote() ? clientLastOutput : writeParts(clientLastOutput, energyContainer.getExactLastOutput());
    }

    public MatrixEnergy getExactEnergy() {
        return isRemote() ? MatrixEnergy.fromParts(clientEnergy[0], clientEnergy[1]) : energyContainer.getExactEnergy();
    }

    public MatrixEnergy getExactMaxEnergy() {
        return isRemote() ? MatrixEnergy.fromParts(clientMaxEnergy[0], clientMaxEnergy[1]) : energyContainer.getExactMaxEnergy();
    }

    public MatrixEnergy getExactEnergyNeeded() {
        return isRemote() ? getExactEnergy().neededFor(getExactMaxEnergy()) : energyContainer.getExactEnergyNeeded();
    }

    public MatrixEnergy getExactTransferCap() {
        return isRemote() ? MatrixEnergy.fromParts(clientMaxTransfer[0], clientMaxTransfer[1]) : energyContainer.getExactTransferCap();
    }

    public MatrixEnergy getExactLastInput() {
        return isRemote() ? MatrixEnergy.fromParts(clientLastInput[0], clientLastInput[1]) : energyContainer.getExactLastInput();
    }

    public MatrixEnergy getExactLastOutput() {
        return isRemote() ? MatrixEnergy.fromParts(clientLastOutput[0], clientLastOutput[1]) : energyContainer.getExactLastOutput();
    }

    @Override
    public boolean tick(Level world) {
        boolean ret = super.tick(world);
        energyContainer.tick();
        // Give the inventory slots first access to the new tick's input and output budgets.
        energyInputSlot.drainContainer();
        energyOutputSlot.fillContainerOrConvert();
        if (!energyOutputTargets.isEmpty() && !energyContainer.isEmpty()) {
            emitEnergy(getActiveOutputs(energyOutputTargets));
        }
        if (!getExactLastInput().isZero() || !getExactLastOutput().isZero()) {
            // If the stored energy changed, update the comparator
            markDirtyComparator(world);
        }
        return ret;
    }

    private void emitEnergy(List<BlockEnergyCapabilityCache> targets) {
        if (targets.isEmpty()) {
            return;
        }
        // CableUtils can split only one long per call. Continue only if the entire batch was accepted.
        long extracted;
        do {
            long available = energyContainer.extract(Long.MAX_VALUE, Action.SIMULATE, AutomationType.INTERNAL);
            if (available == 0) {
                return;
            }
            long sent = CableUtils.emit(targets, available);
            extracted = energyContainer.extract(sent, Action.EXECUTE, AutomationType.INTERNAL);
            MekanismUtils.logExpectedZero(sent - extracted);
        } while (extracted == Long.MAX_VALUE);
    }

    @Override
    public void remove(Level world, Structure oldStructure) {
        energyContainer.invalidate();
        super.remove(world, oldStructure);
    }

    @Override
    protected void updateEjectors(Level world) {
        energyOutputTargets.clear();
        for (ValveData valve : valves) {
            TileEntityReinforcedInductionPort tile = WorldUtils.getTileEntity(TileEntityReinforcedInductionPort.class, world, valve.location);
            if (tile != null) {
                tile.addEnergyTargetCapability(energyOutputTargets, valve.side);
            }
        }
    }

    private static Object convertEnergy(BaseComputerHelper helper, MatrixEnergy energy) {
        if (energy.units().bitLength() < Long.SIZE) {
            return helper.convert(energy.units().longValueExact());
        }
        return helper.convert(energy.units().doubleValue());
    }

    @ComputerMethod(nameOverride = "getEnergy", possibleReturns = { long.class, double.class })
    Convertable<MatrixEnergy> computerGetEnergy() {
        return Convertable.of(getExactEnergy(), ReinforcedMatrixMultiblockData::convertEnergy);
    }

    @ComputerMethod(nameOverride = "getExactEnergy", methodDescription = EXACT_ENERGY_DESCRIPTION)
    String computerGetExactEnergy() {
        return getExactEnergy().units().toString();
    }

    @ComputerMethod(nameOverride = "getMaxEnergy", possibleReturns = { long.class, double.class })
    Convertable<MatrixEnergy> computerGetMaxEnergy() {
        return Convertable.of(getExactMaxEnergy(), ReinforcedMatrixMultiblockData::convertEnergy);
    }

    @ComputerMethod(nameOverride = "getExactMaxEnergy", methodDescription = EXACT_ENERGY_DESCRIPTION)
    String computerGetExactMaxEnergy() {
        return getExactMaxEnergy().units().toString();
    }

    @ComputerMethod(nameOverride = "getEnergyNeeded", possibleReturns = { long.class, double.class })
    Convertable<MatrixEnergy> computerGetEnergyNeeded() {
        return Convertable.of(getExactEnergyNeeded(), ReinforcedMatrixMultiblockData::convertEnergy);
    }

    @ComputerMethod(nameOverride = "getExactEnergyNeeded", methodDescription = EXACT_ENERGY_DESCRIPTION)
    String computerGetExactEnergyNeeded() {
        return getExactEnergyNeeded().units().toString();
    }

    @ComputerMethod(nameOverride = "getTransferCap", possibleReturns = { long.class, double.class })
    Convertable<MatrixEnergy> computerGetTransferCap() {
        return Convertable.of(getExactTransferCap(), ReinforcedMatrixMultiblockData::convertEnergy);
    }

    @ComputerMethod(nameOverride = "getExactTransferCap", methodDescription = EXACT_RATE_DESCRIPTION)
    String computerGetExactTransferCap() {
        return getExactTransferCap().units().toString();
    }

    @ComputerMethod(nameOverride = "getLastInput", possibleReturns = { long.class, double.class })
    Convertable<MatrixEnergy> computerGetLastInput() {
        return Convertable.of(getExactLastInput(), ReinforcedMatrixMultiblockData::convertEnergy);
    }

    @ComputerMethod(nameOverride = "getExactLastInput", methodDescription = EXACT_RATE_DESCRIPTION)
    String computerGetExactLastInput() {
        return getExactLastInput().units().toString();
    }

    @ComputerMethod(nameOverride = "getLastOutput", possibleReturns = { long.class, double.class })
    Convertable<MatrixEnergy> computerGetLastOutput() {
        return Convertable.of(getExactLastOutput(), ReinforcedMatrixMultiblockData::convertEnergy);
    }

    @ComputerMethod(nameOverride = "getExactLastOutput", methodDescription = EXACT_RATE_DESCRIPTION)
    String computerGetExactLastOutput() {
        return getExactLastOutput().units().toString();
    }

    @ComputerMethod(nameOverride = "getEnergyFilledPercentage")
    double computerGetEnergyFilledPercentage() {
        return getExactEnergy().ratio(getExactMaxEnergy());
    }

    @ComputerMethod(nameOverride = "getInstalledCells")
    public int getCellCount() {
        return isRemote() ? clientCells : energyContainer.getCells();
    }

    @ComputerMethod(nameOverride = "getInstalledProviders")
    public int getProviderCount() {
        return isRemote() ? clientProviders : energyContainer.getProviders();
    }
}
