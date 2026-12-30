package com.jerry.mekextras.common.tile.transmitter;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.common.content.network.transmitter.ExtraThermodynamicConductor;
import com.jerry.mekextras.common.registries.ExtraBlocks;

import mekanism.common.block.states.BlockStateHelper;
import mekanism.common.tile.transmitter.TileEntityThermodynamicConductor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityExtraThermodynamicConductor extends TileEntityThermodynamicConductor implements TileEntityExtraTransmitter {

    public TileEntityExtraThermodynamicConductor(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
    }

    @Override
    protected ExtraThermodynamicConductor createTransmitter(Holder<Block> blockProvider) {
        return new ExtraThermodynamicConductor(blockProvider, this);
    }

    @Override
    public ExtraThermodynamicConductor getTransmitter() {
        return (ExtraThermodynamicConductor) super.getTransmitter();
    }

    @Override
    public BlockState upgradeResult(BlockState current, AdvancedTier tier) {
        return BlockStateHelper.copyStateData(current, switch (tier) {
            case ABSOLUTE -> ExtraBlocks.ABSOLUTE_THERMODYNAMIC_CONDUCTOR;
            case SUPREME -> ExtraBlocks.SUPREME_THERMODYNAMIC_CONDUCTOR;
            case COSMIC -> ExtraBlocks.COSMIC_THERMODYNAMIC_CONDUCTOR;
            case INFINITE -> ExtraBlocks.INFINITE_THERMODYNAMIC_CONDUCTOR;
        });
    }
}
