package com.jerry.mekextras.common.tile.transmitter;

import mekanism.common.tile.transmitter.TileEntityLogisticalTransporter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileEntityExtraLogisticalTransporterBase extends TileEntityLogisticalTransporter {

    protected TileEntityExtraLogisticalTransporterBase(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
    }
}
