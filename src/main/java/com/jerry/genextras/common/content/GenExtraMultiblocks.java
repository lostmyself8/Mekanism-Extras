package com.jerry.genextras.common.content;

import com.jerry.mekextras.MekanismExtras;

import com.jerry.genextras.common.content.naquadah.NaquadahReactorCache;
import com.jerry.genextras.common.content.naquadah.NaquadahReactorMultiblockData;
import com.jerry.genextras.common.content.naquadah.NaquadahReactorValidator;

import mekanism.common.lib.multiblock.MekanismMultiblockRegistry;
import mekanism.common.lib.multiblock.MultiblockType;

import net.neoforged.bus.api.IEventBus;

public final class GenExtraMultiblocks {

    private static final MekanismMultiblockRegistry MULTIBLOCKS = new MekanismMultiblockRegistry(MekanismExtras.MOD_ID);

    public static final MultiblockType<NaquadahReactorMultiblockData> NAQUADAH_REACTOR = MULTIBLOCKS.registerMultiblock("naquadah_reactor", NaquadahReactorCache::new, NaquadahReactorValidator::new);

    private GenExtraMultiblocks() {}

    public static void register(IEventBus bus) {
        MULTIBLOCKS.register(bus);
    }
}
