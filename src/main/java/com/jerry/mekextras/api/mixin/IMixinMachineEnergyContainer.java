package com.jerry.mekextras.api.mixin;

import mekanism.api.upgrade.Upgrade;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;

/// Updates Mekanism machine energy containers when an Extras upgrade changes their limits.
public interface IMixinMachineEnergyContainer {

    /// Refreshes capacity after changes to the machine's effective power usage.
    void mekextras$extraUpdateMaxEnergy();

    /// Applies the installed count of the changed upgrade using the current world's upgrade registry.
    void mekextras$extraRecalculateUpgrades(HolderGetter<Upgrade> upgrades, Holder<Upgrade> upgrade, int totalInstalled);
}
