package com.jerry.mekextras.common;

import com.jerry.mekextras.MekanismExtras;

import mekanism.api.text.ILangEntry;

public enum ExtrasLang implements ILangEntry {

    MEK_EXTRAS("constants", "mod_name"),
    // Pack
    STOP_FLASHING("pack", "pack_name"),
    // STOP_FLASHING_DESC("pack", "pack_description"),

    // JEI
    RECIPE_VIEWER_INFO_RICH_NAQUADAH_FUEL("info", "jei.rich_naquadah_fuel"),
    RECIPE_VIEWER_INFO_RICH_URANIUM_FUEL("info", "jei.rich_uranium_fuel"),

    // Upgrades
    UPGRADES_STACK("gui", "upgrades.stack"),
    ENERGY_CONSUMPTION("gui", "energy_consumption"),

    // Reinforced Induction Matrix
    REINFORCED_MATRIX("matrix", "reinforced_induction_matrix"),
    NAQUADAH_REACTOR("reactor", "naquadah_reactor");

    private final String key;

    ExtrasLang(String type, String path) {
        this(MekanismExtras.rl(path).toLanguageKey(type));
    }

    ExtrasLang(String key) {
        this.key = key;
    }

    @Override
    public String getTranslationKey() {
        return key;
    }
}
