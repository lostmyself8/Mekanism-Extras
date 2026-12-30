package com.jerry.mekextras.common.registries;

import com.jerry.mekextras.MekanismExtras;

import mekanism.api.MekanismRegistries.Keys;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.CleanDirtySlurryId;

import net.minecraft.resources.ResourceKey;

/// Chemical definitions are supplied by the datapack and resolved against each level's registry.
public final class ExtraChemicals {

    public static final ResourceKey<Chemical> MOLTEN_THERMONUCLEAR = key("molten_thermonuclear");
    public static final ResourceKey<Chemical> NAQUADAH_HEXAFLUORIDE = key("naquadah_hexafluoride");
    public static final ResourceKey<Chemical> FLUORINATED_NAQUADAH_URANIUM_FUEL = key("fluorinated_naquadah_uranium_fuel");
    public static final ResourceKey<Chemical> NAQUADAH_URANIUM_FUEL = key("naquadah_uranium_fuel");
    public static final ResourceKey<Chemical> RICH_NAQUADAH_FUEL = key("rich_naquadah_fuel");
    public static final ResourceKey<Chemical> RICH_URANIUM_FUEL = key("rich_uranium_fuel");
    public static final ResourceKey<Chemical> RADIANCE = key("radiance");
    public static final ResourceKey<Chemical> THERMONUCLEAR = key("thermonuclear");
    public static final ResourceKey<Chemical> SHINING = key("shining");
    public static final ResourceKey<Chemical> SPECTRUM = key("spectrum");
    public static final ResourceKey<Chemical> LEAD = key("lead");
    public static final CleanDirtySlurryId DIRTY_AND_CLEAN_SLURRIES_NAQUADAH = new CleanDirtySlurryId(key("clean_naquadah"), key("dirty_naquadah"));

    private ExtraChemicals() {}

    private static ResourceKey<Chemical> key(String name) {
        return ResourceKey.create(Keys.CHEMICAL, MekanismExtras.rl(name));
    }
}
