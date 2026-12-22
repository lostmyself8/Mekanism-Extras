package com.jerry.mekanism_extras.common.content.matrix;

import com.jerry.mekanism_extras.common.tile.multiblock.ExtraTileEntityInductionCell;
import com.jerry.mekanism_extras.common.tile.multiblock.ExtraTileEntityInductionProvider;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.math.FloatingLong;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.slf4j.Logger;

import java.util.Map;

/** Aggregates the matrix without narrowing to FloatingLong until a cell or capability is accessed. */
@NothingNullByDefault
public class ExtraMatrixEnergyContainer implements IEnergyContainer {

    private static final Logger LOGGER = LogUtils.getLogger();

    private final ExtraMatrixMultiblockData multiblock;
    private final Map<BlockPos, MatrixEnergy> providers = new Object2ObjectOpenHashMap<>();
    private final Map<BlockPos, IEnergyContainer> cells = new Object2ObjectOpenHashMap<>();

    // Keep the gross per-tick counters even when detaching a cell forces an early settlement.
    private MatrixEnergy queuedOutput = MatrixEnergy.ZERO;
    private MatrixEnergy queuedInput = MatrixEnergy.ZERO;
    private MatrixEnergy lastOutput = MatrixEnergy.ZERO;
    private MatrixEnergy lastInput = MatrixEnergy.ZERO;

    // Ports see accepted transfers immediately. Only the difference from the physical cells needs to be written.
    private MatrixEnergy stored = MatrixEnergy.ZERO;
    private MatrixEnergy cellTotal = MatrixEnergy.ZERO;
    private MatrixEnergy transferCap = MatrixEnergy.ZERO;
    private MatrixEnergy storageCap = MatrixEnergy.ZERO;

    public ExtraMatrixEnergyContainer(ExtraMatrixMultiblockData multiblock) {
        this.multiblock = multiblock;
    }

    public void addCell(BlockPos pos, ExtraTileEntityInductionCell cell) {
        addCell(pos, cell.getEnergyContainer());
    }

    void addCell(BlockPos pos, IEnergyContainer cell) {
        removeInternal(pos);
        settleTransfers();
        cells.put(pos.immutable(), cell);
        storageCap = storageCap.add(MatrixEnergy.of(cell.getMaxEnergy()));
        stored = stored.add(MatrixEnergy.of(cell.getEnergy()));
        cellTotal = stored;
    }

    public void addProvider(BlockPos pos, ExtraTileEntityInductionProvider provider) {
        addProvider(pos, provider.tier.getOutput());
    }

    void addProvider(BlockPos pos, FloatingLong output) {
        removeInternal(pos);
        MatrixEnergy rate = MatrixEnergy.of(output);
        providers.put(pos.immutable(), rate);
        transferCap = transferCap.add(rate);
    }

    public void removeInternal(BlockPos pos) {
        MatrixEnergy rate = providers.remove(pos);
        if (rate != null) {
            transferCap = transferCap.subtract(rate);
        } else if (cells.containsKey(pos)) {
            // The departing cell can still be needed to satisfy transfers already accepted by the ports.
            settleTransfers();
            IEnergyContainer cell = cells.remove(pos);
            storageCap = storageCap.subtract(MatrixEnergy.of(cell.getMaxEnergy()));
            stored = stored.subtract(MatrixEnergy.of(cell.getEnergy()));
            cellTotal = stored;
        }
    }

    public void invalidate() {
        settleTransfers();
        cells.clear();
        providers.clear();
        queuedOutput = MatrixEnergy.ZERO;
        queuedInput = MatrixEnergy.ZERO;
        lastOutput = MatrixEnergy.ZERO;
        lastInput = MatrixEnergy.ZERO;
        stored = MatrixEnergy.ZERO;
        cellTotal = MatrixEnergy.ZERO;
        transferCap = MatrixEnergy.ZERO;
        storageCap = MatrixEnergy.ZERO;
    }

    public void tick() {
        settleTransfers();
        lastInput = queuedInput;
        lastOutput = queuedOutput;
        queuedInput = MatrixEnergy.ZERO;
        queuedOutput = MatrixEnergy.ZERO;
    }

    private void settleTransfers() {
        int change = stored.compareTo(cellTotal);
        if (change == 0) {
            return;
        }
        boolean inserting = change > 0;
        MatrixEnergy remaining = inserting ? stored.subtract(cellTotal) : cellTotal.subtract(stored);
        FloatingLong request = remaining.toFloatingLong();
        for (IEnergyContainer cell : cells.values()) {
            // Each cell holds at most one FloatingLong. Use its actual response so that the cell marks itself dirty.
            FloatingLong moved;
            if (inserting) {
                if (cell.getEnergy().equals(cell.getMaxEnergy())) {
                    continue;
                }
                moved = request.subtract(cell.insert(request, Action.EXECUTE, AutomationType.INTERNAL));
            } else {
                moved = cell.extract(request, Action.EXECUTE, AutomationType.INTERNAL);
            }
            if (!moved.isZero()) {
                remaining = remaining.subtract(MatrixEnergy.of(moved));
                if (remaining.isZero()) {
                    break;
                }
                request = remaining.toFloatingLong();
            }
        }
        if (!remaining.isZero()) {
            LOGGER.error("Matrix cells could not settle {} J of accepted {}. Recounting stored energy.", remaining.joules(), inserting ? "input" : "output");
            stored = MatrixEnergy.ZERO;
            for (IEnergyContainer cell : cells.values()) {
                stored = stored.add(MatrixEnergy.of(cell.getEnergy()));
            }
        }
        cellTotal = stored;
    }

    /** Includes the current tick's pending input and output. */
    public MatrixEnergy getExactEnergy() {
        return stored;
    }

    public MatrixEnergy getExactMaxEnergy() {
        return storageCap;
    }

    public MatrixEnergy getExactEnergyNeeded() {
        return stored.neededFor(storageCap);
    }

    public MatrixEnergy getExactTransferCap() {
        return transferCap;
    }

    public MatrixEnergy getExactLastInput() {
        return lastInput;
    }

    public MatrixEnergy getExactLastOutput() {
        return lastOutput;
    }

    @Override
    public FloatingLong getEnergy() {
        return stored.toFloatingLong();
    }

    @Override
    public boolean isEmpty() {
        return stored.isZero();
    }

    @Override
    public FloatingLong getNeeded() {
        // Subtracting two saturated API values would incorrectly report the matrix as full.
        return getExactEnergyNeeded().toFloatingLong();
    }

    @Override
    public void setEnergy(FloatingLong energy) {
        throw new UnsupportedOperationException("The matrix energy container does not support directly setting the energy.");
    }

    @Override
    public FloatingLong insert(FloatingLong amount, Action action, AutomationType automationType) {
        if (amount.isZero() || !multiblock.isFormed() || queuedInput.compareTo(transferCap) >= 0 || stored.compareTo(storageCap) >= 0) {
            return amount;
        }
        MatrixEnergy offered = MatrixEnergy.of(amount);
        MatrixEnergy accepted = offered.min(transferCap.subtract(queuedInput)).min(getExactEnergyNeeded());
        if (action.execute()) {
            queuedInput = queuedInput.add(accepted);
            stored = stored.add(accepted);
        }
        return offered.subtract(accepted).toFloatingLong();
    }

    @Override
    public FloatingLong extract(FloatingLong amount, Action action, AutomationType automationType) {
        if (amount.isZero() || !multiblock.isFormed() || queuedOutput.compareTo(transferCap) >= 0 || stored.isZero()) {
            return FloatingLong.ZERO;
        }
        MatrixEnergy extracted = MatrixEnergy.of(amount).min(transferCap.subtract(queuedOutput)).min(stored);
        if (action.execute()) {
            queuedOutput = queuedOutput.add(extracted);
            stored = stored.subtract(extracted);
        }
        return extracted.toFloatingLong();
    }

    @Override
    public FloatingLong getMaxEnergy() {
        return storageCap.toFloatingLong();
    }

    @Override
    public void onContentsChanged() {
        // The individual cells notify their own listeners during settlement.
    }

    @Override
    public CompoundTag serializeNBT() {
        // Only the cells persist energy. Formation rebuilds the totals from those cells.
        return new CompoundTag();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        // The aggregate has no independent NBT state.
    }

    public int getCells() {
        return cells.size();
    }

    public int getProviders() {
        return providers.size();
    }
}
