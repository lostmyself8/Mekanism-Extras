package com.jerry.mekextras.common.tile.transmitter;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.common.content.network.transmitter.ExtraUniversalCable;
import com.jerry.mekextras.common.registries.ExtraBlocks;
import com.jerry.mekextras.common.tier.transmitter.ExtraTransmitterTier;

import mekanism.common.block.states.BlockStateHelper;
import mekanism.common.tile.transmitter.TileEntityUniversalCable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityExtraUniversalCable extends TileEntityUniversalCable implements TileEntityExtraTransmitter {

    public TileEntityExtraUniversalCable(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
    }

    @Override
    protected ExtraUniversalCable createTransmitter(Holder<Block> blockProvider) {
        return new ExtraUniversalCable(blockProvider, this);
    }

    @Override
    public ExtraUniversalCable getTransmitter() {
        return (ExtraUniversalCable) super.getTransmitter();
    }

    @Override
    public BlockState upgradeResult(BlockState current, AdvancedTier tier) {
        return BlockStateHelper.copyStateData(current, switch (tier) {
            case ABSOLUTE -> ExtraBlocks.ABSOLUTE_UNIVERSAL_CABLE;
            case SUPREME -> ExtraBlocks.SUPREME_UNIVERSAL_CABLE;
            case COSMIC -> ExtraBlocks.COSMIC_UNIVERSAL_CABLE;
            case INFINITE -> ExtraBlocks.INFINITE_UNIVERSAL_CABLE;
        });
    }

    @Override
    public String getComputerName() {
        return ExtraTransmitterTier.getAdvancedTier(getTransmitter().getTier()).getLowerName() + "UniversalCable";
    }
}
