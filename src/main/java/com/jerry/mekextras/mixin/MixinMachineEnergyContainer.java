package com.jerry.mekextras.mixin;

import com.jerry.mekextras.api.mixin.IMixinMachineEnergyContainer;
import com.jerry.mekextras.api.upgrade.ExtraUpgradeIds;

import mekanism.api.upgrade.Upgrade;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.tile.base.TileEntityMekanism;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MachineEnergyContainer.class, remap = false)
public abstract class MixinMachineEnergyContainer<TILE extends TileEntityMekanism> implements IMixinMachineEnergyContainer {

    @Shadow
    @Final
    protected TILE tile;

    @Shadow
    public abstract void updateEnergy(HolderGetter<Upgrade> upgrades);

    @Inject(method = "updateEnergy", at = @At("HEAD"), cancellable = true)
    private void mekextras$applyCreativeCapacity(HolderGetter<Upgrade> upgrades, CallbackInfo ci) {
        if (tile.supportsUpgrades() && tile.getUpgrades(upgrades.getOrThrow(ExtraUpgradeIds.CREATIVE)) > 0) {
            MachineEnergyContainer<?> container = (MachineEnergyContainer<?>) (Object) this;
            container.setEnergyPerTick(0);
            container.setMaxEnergy(Long.MAX_VALUE);
            container.setEnergy(Long.MAX_VALUE, null);
            ci.cancel();
        }
    }

    @Override
    public void mekextras$extraUpdateMaxEnergy() {
        updateEnergy(tile.getUpgradeRegistry());
    }

    @Override
    public void mekextras$extraRecalculateUpgrades(HolderGetter<Upgrade> upgrades, Holder<Upgrade> upgrade, int totalInstalled) {
        // Mekanism already recalculates both limits when speed or energy changes.
        if (upgrade.is(ExtraUpgradeIds.CREATIVE) || upgrade.is(ExtraUpgradeIds.STACK)) {
            updateEnergy(upgrades);
        }
    }
}
