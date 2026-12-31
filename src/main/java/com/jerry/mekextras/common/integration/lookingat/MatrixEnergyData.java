package com.jerry.mekextras.common.integration.lookingat;

import com.jerry.mekextras.common.content.matrix.MatrixEnergy;
import com.jerry.mekextras.common.content.matrix.ReinforcedMatrixMultiblockData;
import com.jerry.mekextras.common.lib.multiblock.ExtraMultiblocks;

import mekanism.common.lib.multiblock.IMultiblock;
import mekanism.common.lib.multiblock.IStructuralMultiblock;
import mekanism.common.lib.multiblock.MultiblockData;
import mekanism.common.lib.multiblock.MultiblockManager;
import mekanism.common.lib.multiblock.Structure;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.entity.BlockEntity;

import io.netty.buffer.ByteBuf;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

/**
 * Exact reinforced matrix totals sampled together for block inspection overlays.
 *
 * @param stored   energy including transfers accepted during the current tick
 * @param capacity combined capacity of the installed induction cells
 */
public record MatrixEnergyData(MatrixEnergy stored, MatrixEnergy capacity) {

    private static final StreamCodec<ByteBuf, MatrixEnergy> ENERGY_CODEC = StreamCodec.composite(
            ByteBufCodecs.LONG, MatrixEnergy::high,
            ByteBufCodecs.LONG, MatrixEnergy::low,
            MatrixEnergy::fromParts);
    public static final StreamCodec<ByteBuf, MatrixEnergyData> STREAM_CODEC = StreamCodec.composite(
            ENERGY_CODEC, MatrixEnergyData::stored,
            ENERGY_CODEC, MatrixEnergyData::capacity,
            MatrixEnergyData::new);

    /**
     * Reads a formed reinforced matrix through its casing, port or structural glass.
     */
    public static @Nullable MatrixEnergyData from(@Nullable BlockEntity tile) {
        MultiblockData multiblock = null;
        if (tile instanceof IStructuralMultiblock structural) {
            // Structural glass can have entries for several managers. Only inspect the reinforced matrix.
            Structure structure = structural.getStructureMap().get(MultiblockManager.get(Objects.requireNonNull(structural.getLevel()), ExtraMultiblocks.REINFORCED_MATRIX));
            if (structure != null && structure.isValid()) {
                multiblock = structure.getMultiblockData();
            }
        } else if (tile instanceof IMultiblock<?> casing && casing.getMultiblockType() == ExtraMultiblocks.REINFORCED_MATRIX) {
            multiblock = casing.getMultiblock();
        }
        if (multiblock instanceof ReinforcedMatrixMultiblockData matrix && matrix.isFormed()) {
            return new MatrixEnergyData(matrix.getExactEnergy(), matrix.getExactMaxEnergy());
        }
        return null;
    }
}
