package com.jerry.mekextras.common.tile.multiblock;

import com.jerry.mekextras.common.block.attribute.ExtraAttribute;
import com.jerry.mekextras.common.tier.ExtraInductionCellTier;

import mekanism.api.IContentsListener;
import mekanism.api.energy.IEnergyContainer;
import mekanism.common.capabilities.energy.BasicEnergyContainer;
import mekanism.common.capabilities.energy.VariableCapacityEnergyContainer;
import mekanism.common.capabilities.holder.single.ISingleContainerHolder;
import mekanism.common.tile.prefab.TileEntityInternalMultiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.UnknownNullability;

public class TileEntityExtraInductionCell extends TileEntityInternalMultiblock {

    @UnknownNullability// Initialized via getInitialEnergyContainer
    private VariableCapacityEnergyContainer energyContainer;
    public final ExtraInductionCellTier tier;

    public TileEntityExtraInductionCell(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        tier = ExtraAttribute.getAdvancedTierNN(blockProvider, ExtraInductionCellTier.class);
        super(blockProvider, pos, state);
    }

    @Override
    protected ISingleContainerHolder<IEnergyContainer> getInitialEnergyContainer(IContentsListener listener) {
        energyContainer = VariableCapacityEnergyContainer.create(tier::getMaxEnergy, BasicEnergyContainer.internalOnly, BasicEnergyContainer.internalOnly, listener);
        return _ -> energyContainer;
    }

    public VariableCapacityEnergyContainer energyContainer() {
        return energyContainer;
    }
}
