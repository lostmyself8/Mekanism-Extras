package com.jerry.mekextras.common.content.network.transmitter;

import com.jerry.mekextras.common.tier.transmitter.ExtraTubeTier;
import com.jerry.mekextras.common.util.IExtraUpgradeableTransmitter;

import mekanism.api.chemical.ChemicalResource;
import mekanism.common.content.network.transmitter.PressurizedTube;
import mekanism.common.tile.transmitter.TileEntityTransmitter;
import mekanism.common.upgrade.transmitter.ResourceTransmitterUpgradeData;

import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;

public class ExtraPressurizedTube extends PressurizedTube implements IExtraUpgradeableTransmitter<ResourceTransmitterUpgradeData<ChemicalResource>> {

    public ExtraPressurizedTube(Holder<Block> blockProvider, TileEntityTransmitter tile) {
        super(blockProvider, tile);
    }

    @Override
    public long getCapacity() {
        return ExtraTubeTier.from(tier).getCapacity();
    }
}
