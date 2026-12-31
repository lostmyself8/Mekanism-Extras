package com.jerry.mekextras.common.integration.lookingat.wthit;

import com.jerry.mekextras.common.integration.lookingat.MatrixEnergyData;
import com.jerry.mekextras.common.tile.multiblock.TileEntityReinforcedInductionCasing;

import mekanism.common.tile.prefab.TileEntityStructuralMultiblock;

import net.minecraft.world.level.block.entity.BlockEntity;

import mcp.mobius.waila.api.ICommonRegistrar;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.IWailaCommonPlugin;

/**
 * Supplies exact totals for formed reinforced matrices through their casing, ports and glass.
 */
@SuppressWarnings("unused")// 在json中被使用
public final class MatrixWTHITPlugin implements IWailaCommonPlugin, IDataProvider<BlockEntity> {

    @Override
    public void register(ICommonRegistrar registration) {
        registration.dataType(MatrixWTHITData.TYPE, MatrixWTHITData.STREAM_CODEC);
        registration.blockData(this, TileEntityReinforcedInductionCasing.class);
        registration.blockData(this, TileEntityStructuralMultiblock.class);
    }

    @Override
    public void appendData(IDataWriter writer, IServerAccessor<BlockEntity> accessor, IPluginConfig config) {
        MatrixEnergyData energy = MatrixEnergyData.from(accessor.getTarget());
        if (energy != null) {
            writer.add(MatrixWTHITData.TYPE, result -> result.add(new MatrixWTHITData(energy)));
        }
    }
}
