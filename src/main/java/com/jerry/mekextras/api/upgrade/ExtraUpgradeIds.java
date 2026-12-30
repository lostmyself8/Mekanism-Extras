package com.jerry.mekextras.api.upgrade;

import com.jerry.mekextras.MekanismExtras;

import mekanism.api.MekanismRegistries.Keys;
import mekanism.api.upgrade.Upgrade;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/// Registry keys for the upgrades defined in the Extras datapack.
public class ExtraUpgradeIds {

    private ExtraUpgradeIds() {}

    public static final ResourceKey<Upgrade> CREATIVE = key("creative");
    public static final ResourceKey<Upgrade> IONIC_MEMBRANE = key("ionic_membrane");
    public static final ResourceKey<Upgrade> STACK = key("stack");

    private static ResourceKey<Upgrade> key(Identifier id) {
        return ResourceKey.create(Keys.UPGRADES, id);
    }

    private static ResourceKey<Upgrade> key(String name) {
        return key(Identifier.fromNamespaceAndPath(MekanismExtras.MOD_ID, name));
    }
}
