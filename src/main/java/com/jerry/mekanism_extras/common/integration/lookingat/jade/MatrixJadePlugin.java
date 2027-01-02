package com.jerry.mekanism_extras.common.integration.lookingat.jade;

import com.jerry.mekanism_extras.common.tile.multiblock.TileEntityReinforcedInductionCasing;

import mekanism.common.tile.prefab.TileEntityStructuralMultiblock;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Registers Jade data for reinforced matrix casings, ports and structural blocks, including both glass variants.
 */
@WailaPlugin
public final class MatrixJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(MatrixJadeData.INSTANCE, TileEntityReinforcedInductionCasing.class);
        registration.registerBlockDataProvider(MatrixJadeData.INSTANCE, TileEntityStructuralMultiblock.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        // Run after all providers regardless of the user's Jade sort order.
        registration.addTooltipCollectedCallback((tooltip, accessor) -> {
            if (accessor instanceof BlockAccessor block) {
                MatrixJadeTooltip.replace(tooltip, block.getServerData());
            }
        });
    }
}
