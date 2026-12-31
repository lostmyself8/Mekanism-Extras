package com.jerry.mekextras.common.content.network.transmitter;

import com.jerry.mekextras.common.tier.transmitter.ExtraPipeTier;
import com.jerry.mekextras.common.util.IExtraUpgradeableTransmitter;

import mekanism.common.content.network.transmitter.MechanicalPipe;
import mekanism.common.tile.transmitter.TileEntityTransmitter;
import mekanism.common.upgrade.transmitter.ResourceTransmitterUpgradeData;

import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

public class ExtraMechanicalPipe extends MechanicalPipe implements IExtraUpgradeableTransmitter<ResourceTransmitterUpgradeData<FluidResource>> {

    public ExtraMechanicalPipe(Holder<Block> blockProvider, TileEntityTransmitter tile) {
        super(blockProvider, tile);
    }

    @Override
    public long getCapacity() {
        return ExtraPipeTier.from(tier).getCapacity();
    }
}
