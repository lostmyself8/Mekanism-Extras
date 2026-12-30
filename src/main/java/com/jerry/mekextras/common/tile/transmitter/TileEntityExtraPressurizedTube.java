package com.jerry.mekextras.common.tile.transmitter;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.common.content.network.transmitter.ExtraPressurizedTube;
import com.jerry.mekextras.common.registries.ExtraBlocks;
import com.jerry.mekextras.common.tier.transmitter.ExtraTransmitterTier;

import mekanism.common.block.states.BlockStateHelper;
import mekanism.common.tile.transmitter.TileEntityPressurizedTube;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityExtraPressurizedTube extends TileEntityPressurizedTube implements TileEntityExtraTransmitter {

    public TileEntityExtraPressurizedTube(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
    }

    @Override
    protected ExtraPressurizedTube createTransmitter(Holder<Block> blockProvider) {
        return new ExtraPressurizedTube(blockProvider, this);
    }

    @Override
    public ExtraPressurizedTube getTransmitter() {
        return (ExtraPressurizedTube) super.getTransmitter();
    }

    @Override
    public BlockState upgradeResult(BlockState current, AdvancedTier tier) {
        return BlockStateHelper.copyStateData(current, switch (tier) {
            case ABSOLUTE -> ExtraBlocks.ABSOLUTE_PRESSURIZED_TUBE;
            case SUPREME -> ExtraBlocks.SUPREME_PRESSURIZED_TUBE;
            case COSMIC -> ExtraBlocks.COSMIC_PRESSURIZED_TUBE;
            case INFINITE -> ExtraBlocks.INFINITE_PRESSURIZED_TUBE;
        });
    }

    @Override
    public String getComputerName() {
        return ExtraTransmitterTier.getAdvancedTier(getTransmitter().getTier()).getLowerName() + "PressurizedTube";
    }
}
