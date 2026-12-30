package com.jerry.mekextras.common.tile.transmitter;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.common.content.network.transmitter.ExtraMechanicalPipe;
import com.jerry.mekextras.common.registries.ExtraBlocks;
import com.jerry.mekextras.common.tier.transmitter.ExtraTransmitterTier;

import mekanism.common.block.states.BlockStateHelper;
import mekanism.common.tile.transmitter.TileEntityMechanicalPipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityExtraMechanicalPipe extends TileEntityMechanicalPipe implements TileEntityExtraTransmitter {

    public TileEntityExtraMechanicalPipe(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
    }

    @Override
    protected ExtraMechanicalPipe createTransmitter(Holder<Block> blockProvider) {
        return new ExtraMechanicalPipe(blockProvider, this);
    }

    @Override
    public ExtraMechanicalPipe getTransmitter() {
        return (ExtraMechanicalPipe) super.getTransmitter();
    }

    @Override
    public BlockState upgradeResult(BlockState current, AdvancedTier tier) {
        return BlockStateHelper.copyStateData(current, switch (tier) {
            case ABSOLUTE -> ExtraBlocks.ABSOLUTE_MECHANICAL_PIPE;
            case SUPREME -> ExtraBlocks.SUPREME_MECHANICAL_PIPE;
            case COSMIC -> ExtraBlocks.COSMIC_MECHANICAL_PIPE;
            case INFINITE -> ExtraBlocks.INFINITE_MECHANICAL_PIPE;
        });
    }

    @Override
    public String getComputerName() {
        return ExtraTransmitterTier.getAdvancedTier(getTransmitter().getTier()).getLowerName() + "MechanicalPipe";
    }
}
