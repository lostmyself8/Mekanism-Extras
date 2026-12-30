package com.jerry.mekextras.common.tile.multiblock;

import com.jerry.mekextras.common.content.matrix.ReinforcedMatrixMultiblockData;
import com.jerry.mekextras.common.lib.multiblock.ExtraMultiblocks;
import com.jerry.mekextras.common.registries.ExtraBlocks;
import com.jerry.mekextras.common.registries.ExtraContainerTypes;

import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.dynamic.SyncMapper;
import mekanism.common.lib.multiblock.MultiblockType;
import mekanism.common.tile.prefab.TileEntityMultiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityReinforcedInductionCasing extends TileEntityMultiblock<ReinforcedMatrixMultiblockData> {

    public TileEntityReinforcedInductionCasing(BlockPos pos, BlockState state) {
        this(ExtraBlocks.REINFORCED_INDUCTION_CASING, pos, state);
    }

    public TileEntityReinforcedInductionCasing(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
    }

    @Override
    public ReinforcedMatrixMultiblockData createMultiblock() {
        return new ReinforcedMatrixMultiblockData(this);
    }

    @Override
    public MultiblockType<ReinforcedMatrixMultiblockData> getMultiblockType() {
        return ExtraMultiblocks.REINFORCED_MATRIX;
    }

    @Override
    public void addContainerTrackers(MekanismContainer container) {
        super.addContainerTrackers(container);
        if (container.getType() == ExtraContainerTypes.REINFORCED_MATRIX_STATS.get()) {
            SyncMapper.INSTANCE.setup(container, ReinforcedMatrixMultiblockData.class, this::getMultiblock, ReinforcedMatrixMultiblockData.STATS_TAB);
        }
    }
}
