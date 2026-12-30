package com.jerry.mekextras.common.lib.multiblock;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.content.matrix.ReinforcedMatrixMultiblockData;
import com.jerry.mekextras.common.content.matrix.ReinforcedMatrixValidator;

import mekanism.common.lib.multiblock.MekanismMultiblockRegistry;
import mekanism.common.lib.multiblock.MultiblockCache;
import mekanism.common.lib.multiblock.MultiblockType;

import net.neoforged.bus.api.IEventBus;

public class ExtraMultiblocks {

    private static final MekanismMultiblockRegistry MULTIBLOCKS = new MekanismMultiblockRegistry(MekanismExtras.MOD_ID);

    public static final MultiblockType<ReinforcedMatrixMultiblockData> REINFORCED_MATRIX = MULTIBLOCKS.registerMultiblock("reinforced_induction_matrix", MultiblockCache::new, ReinforcedMatrixValidator::new);

    private ExtraMultiblocks() {}

    public static void register(IEventBus bus) {
        MULTIBLOCKS.register(bus);
    }
}
