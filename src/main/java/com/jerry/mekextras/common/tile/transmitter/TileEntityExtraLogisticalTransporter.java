package com.jerry.mekextras.common.tile.transmitter;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.common.content.network.transmitter.ExtraLogisticalTransporter;
import com.jerry.mekextras.common.registries.ExtraBlocks;

import mekanism.common.block.states.BlockStateHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityExtraLogisticalTransporter extends TileEntityExtraLogisticalTransporterBase implements TileEntityExtraTransmitter {

    public TileEntityExtraLogisticalTransporter(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
    }

    @Override
    protected ExtraLogisticalTransporter createTransmitter(Holder<Block> blockProvider) {
        return new ExtraLogisticalTransporter(blockProvider, this);
    }

    @Override
    public ExtraLogisticalTransporter getTransmitter() {
        return (ExtraLogisticalTransporter) super.getTransmitter();
    }

    @Override
    public BlockState upgradeResult(BlockState current, AdvancedTier tier) {
        return BlockStateHelper.copyStateData(current, switch (tier) {
            case ABSOLUTE -> ExtraBlocks.ABSOLUTE_LOGISTICAL_TRANSPORTER;
            case SUPREME -> ExtraBlocks.SUPREME_LOGISTICAL_TRANSPORTER;
            case COSMIC -> ExtraBlocks.COSMIC_LOGISTICAL_TRANSPORTER;
            case INFINITE -> ExtraBlocks.INFINITE_LOGISTICAL_TRANSPORTER;
        });
    }
}
