package com.jerry.genextras.common.registries;

import com.jerry.mekextras.MekanismExtras;

import mekanism.api.MekanismRegistries.Keys;
import mekanism.api.chemical.Chemical;

import net.minecraft.resources.ResourceKey;

/// Chemical definitions are supplied by the datapack and resolved against each level's registry.
public final class GenExtraChemicals {

    public static final ResourceKey<Chemical> POLONIUM_CONTAINING_STEAM = key("polonium_containing_steam");
    public static final ResourceKey<Chemical> POLONIUM208 = key("polonium-208");

    private GenExtraChemicals() {}

    private static ResourceKey<Chemical> key(String name) {
        return ResourceKey.create(Keys.CHEMICAL, MekanismExtras.rl(name));
    }
}
