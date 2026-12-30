package com.jerry.mekextras.common.content.matrix;

import com.jerry.mekextras.common.content.matrix.ReinforcedMatrixEnergyContainer.Transfers;
import com.jerry.mekextras.common.tile.multiblock.TileEntityExtraInductionCell;
import com.jerry.mekextras.common.tile.multiblock.TileEntityExtraInductionProvider;

import mekanism.api.AutomationType;
import mekanism.api.MekanismPreconditions;
import mekanism.api.energy.IEnergyContainer;
import mekanism.common.capabilities.proxy.ProxyEnergyHandler;
import mekanism.common.util.EnergyUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.Collection;
import java.util.Map;

/** Aggregates the matrix without narrowing to a long until a cell or capability is accessed. */
public class ReinforcedMatrixEnergyContainer extends SnapshotJournal<Transfers> implements IEnergyContainer {

    record Transfers(MatrixEnergy stored, MatrixEnergy input, MatrixEnergy output) {}

    @Override
    protected Transfers createSnapshot() {
        return new Transfers(stored, queuedInput, queuedOutput);
    }

    @Override
    protected void revertToSnapshot(Transfers snapshot) {
        stored = snapshot.stored();
        queuedInput = snapshot.input();
        queuedOutput = snapshot.output();
    }

    private static final Logger LOGGER = LogUtils.getLogger();

    private final ReinforcedMatrixMultiblockData multiblock;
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

    public ReinforcedMatrixEnergyContainer(ReinforcedMatrixMultiblockData multiblock) {
        this.multiblock = multiblock;
    }

    public void addCell(BlockPos pos, TileEntityExtraInductionCell cell) {
        addCell(pos, cell.energyContainer());
    }

    void addCell(BlockPos pos, IEnergyContainer cell) {
        removeInternal(pos);
        settleTransfers();
        cells.put(pos.immutable(), cell);
        storageCap = storageCap.add(MatrixEnergy.of(cell.getCapacityAsLong()));
        stored = stored.add(MatrixEnergy.of(cell.getAmountAsLong()));
        cellTotal = stored;
    }

    public void addProvider(BlockPos pos, TileEntityExtraInductionProvider provider) {
        addProvider(pos, provider.tier.getOutput());
    }

    void addProvider(BlockPos pos, long output) {
        MatrixEnergy rate = MatrixEnergy.of(output);
        removeInternal(pos);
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
            storageCap = storageCap.subtract(MatrixEnergy.of(cell.getCapacityAsLong()));
            stored = stored.subtract(MatrixEnergy.of(cell.getAmountAsLong()));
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
        long request = remaining.toLong();
        for (IEnergyContainer cell : cells.values()) {
            long current = cell.getAmountAsLong();
            long moved = Math.min(request, inserting ? cell.getCapacityAsLong() - current : current);
            if (moved > 0) {
                cell.setEnergy(inserting ? current + moved : current - moved, null);

                remaining = remaining.subtract(MatrixEnergy.of(moved));
                if (remaining.isZero()) {
                    break;
                }
                request = remaining.toLong();
            }
        }
        if (!remaining.isZero()) {
            LOGGER.error("Matrix cells could not settle {} FE of accepted {}. Recounting stored energy.", remaining.units(), inserting ? "input" : "output");
            stored = MatrixEnergy.ZERO;
            for (IEnergyContainer cell : cells.values()) {
                stored = stored.add(MatrixEnergy.of(cell.getAmountAsLong()));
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
    public long getAmountAsLong() {
        return stored.toLong();
    }

    @Override
    public long getCapacityAsLong() {
        return storageCap.toLong();
    }

    @Override
    public void setEnergy(long energy, @Nullable TransactionContext transaction) {
        throw new UnsupportedOperationException("The matrix energy container does not support directly setting the energy.");
    }

    @Override
    public int insert(int amount, TransactionContext transaction, AutomationType automationType) {
        MekanismPreconditions.checkNonNegative(amount);
        return insert(MatrixEnergy.of(amount), transaction).units().intValueExact();
    }

    MatrixEnergy insert(MatrixEnergy amount, TransactionContext transaction) {
        if (amount.isZero() || !multiblock.isFormed() || queuedInput.compareTo(transferCap) >= 0 || stored.compareTo(storageCap) >= 0) {
            return MatrixEnergy.ZERO;
        }
        MatrixEnergy accepted = amount.min(transferCap.subtract(queuedInput)).min(getExactEnergyNeeded());
        updateSnapshots(transaction);
        queuedInput = queuedInput.add(accepted);
        stored = stored.add(accepted);
        return accepted;
    }

    @Override
    public int extract(int amount, TransactionContext transaction, AutomationType automationType) {
        MekanismPreconditions.checkNonNegative(amount);
        return extract(MatrixEnergy.of(amount), transaction).units().intValueExact();
    }

    private MatrixEnergy availableOutput() {
        return !multiblock.isFormed() || queuedOutput.compareTo(transferCap) >= 0 ? MatrixEnergy.ZERO : transferCap.subtract(queuedOutput).min(stored);
    }

    MatrixEnergy extract(MatrixEnergy amount, TransactionContext transaction) {
        MatrixEnergy extracted = amount.min(availableOutput());
        if (!extracted.isZero()) {
            updateSnapshots(transaction);
            queuedOutput = queuedOutput.add(extracted);
            stored = stored.subtract(extracted);
        }
        return extracted;
    }

    void emit(Collection<BlockCapabilityCache<EnergyHandler, @Nullable Direction>> targets, TransactionContext transaction) {
        MatrixEnergy available = availableOutput();
        if (targets.isEmpty() || available.isZero()) {
            return;
        }
        try (Transaction transfer = Transaction.open(transaction)) {
            MatrixEnergy sent = MatrixEnergy.of(EnergyUtils.emit(targets, available.toLong(), transfer));
            // NeoForge limits each EnergyHandler insertion to an int. Adjacent reinforced matrices can
            // move the remainder exactly in the same transaction without billions of capability calls.
            for (var cache : targets) {
                if (sent.equals(available)) {
                    break;
                }
                Direction side = cache.context();
                if (side != null && cache.getCapability() instanceof ProxyEnergyHandler proxy && proxy.getHolder().canInsert(side) && proxy.getHolder().getContainer(side) instanceof ReinforcedMatrixEnergyContainer destination && destination != this) {
                    sent = sent.add(destination.insert(available.subtract(sent), transfer));
                }
            }
            if (!sent.isZero() && extract(sent, transfer).equals(sent)) {
                transfer.commit();
            }
        }
    }

    @Override
    public void serialize(ValueOutput output) {
        // Cells own all persistent energy.
    }

    @Override
    public void deserialize(ValueInput input) {
        // Formation rebuilds the aggregate from the cells.
    }

    @Override
    public void copyContents(IEnergyContainer other, @Nullable TransactionContext transaction) {
        // Only individual cells can transfer stored energy to a new structure.
    }

    public int getCells() {
        return cells.size();
    }

    public int getProviders() {
        return providers.size();
    }
}
