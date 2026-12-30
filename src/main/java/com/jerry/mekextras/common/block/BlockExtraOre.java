package com.jerry.mekextras.common.block;

import com.jerry.mekextras.MekanismExtras;

import mekanism.common.block.BlockOre;
import mekanism.common.resource.ore.OreType;

public class BlockExtraOre extends BlockOre {

    private final String description;

    public BlockExtraOre(OreType ore, Properties properties) {
        super(ore, properties);
        description = MekanismExtras.rl(ore.getResource().getRegistrySuffix() + "_ore").toLanguageKey("description");
    }

    @Override
    public String getDescription() {
        return description;
    }
}
