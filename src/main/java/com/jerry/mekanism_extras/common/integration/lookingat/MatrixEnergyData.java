package com.jerry.mekanism_extras.common.integration.lookingat;

import com.jerry.mekanism_extras.MekanismExtras;
import com.jerry.mekanism_extras.common.content.matrix.ExtraMatrixMultiblockData;
import com.jerry.mekanism_extras.common.content.matrix.MatrixEnergy;

import mekanism.common.lib.multiblock.IMultiblock;
import mekanism.common.lib.multiblock.IStructuralMultiblock;
import mekanism.common.lib.multiblock.MultiblockData;
import mekanism.common.lib.multiblock.Structure;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.jetbrains.annotations.Nullable;

/**
 * Exact reinforced matrix totals sampled together for block inspection overlays.
 *
 * @param stored   energy including transfers accepted during the current tick
 * @param capacity combined capacity of the installed induction cells
 */
public record MatrixEnergyData(MatrixEnergy stored, MatrixEnergy capacity) {

    /**
     * Reads a formed reinforced matrix through its casing, port, structural glass or reactor glass.
     */
    public static @Nullable MatrixEnergyData from(@Nullable BlockEntity tile) {
        MultiblockData multiblock = null;
        if (tile instanceof IStructuralMultiblock structural) {
            // Both glass types can have entries for several managers. Only inspect the reinforced matrix.
            Structure structure = structural.getStructureMap().get(MekanismExtras.extraMatrixManager);
            if (structure != null && structure.isValid()) {
                multiblock = structure.getMultiblockData();
            }
        } else if (tile instanceof IMultiblock<?> casing && casing.getManager() == MekanismExtras.extraMatrixManager) {
            multiblock = casing.getMultiblock();
        }
        if (multiblock instanceof ExtraMatrixMultiblockData matrix && matrix.isFormed()) {
            return new MatrixEnergyData(matrix.getExactEnergy(), matrix.getExactMaxEnergy());
        }
        return null;
    }

    /**
     * Restores both quantities without losing fractional joules or the unsigned high bits.
     */
    public static MatrixEnergyData read(FriendlyByteBuf buffer) {
        return new MatrixEnergyData(MatrixEnergy.fromParts(buffer.readLong(), buffer.readLong()), MatrixEnergy.fromParts(buffer.readLong(), buffer.readLong()));
    }

    /**
     * Sends stored energy followed by capacity, each as two unsigned words in high-to-low order.
     */
    public void write(FriendlyByteBuf buffer) {
        buffer.writeLong(stored.high());
        buffer.writeLong(stored.low());
        buffer.writeLong(capacity.high());
        buffer.writeLong(capacity.low());
    }
}
