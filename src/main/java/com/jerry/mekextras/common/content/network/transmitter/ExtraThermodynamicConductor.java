package com.jerry.mekextras.common.content.network.transmitter;

import com.jerry.mekextras.common.util.IExtraUpgradeableTransmitter;

import mekanism.common.content.network.transmitter.ThermodynamicConductor;
import mekanism.common.tile.transmitter.TileEntityTransmitter;
import mekanism.common.upgrade.transmitter.ThermodynamicConductorUpgradeData;

import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;

public class ExtraThermodynamicConductor extends ThermodynamicConductor implements IExtraUpgradeableTransmitter<ThermodynamicConductorUpgradeData> {

    public ExtraThermodynamicConductor(Holder<Block> blockProvider, TileEntityTransmitter tile) {
        super(blockProvider, tile);
    }
}
