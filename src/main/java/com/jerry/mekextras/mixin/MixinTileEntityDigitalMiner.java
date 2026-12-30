package com.jerry.mekextras.mixin;

import com.jerry.mekextras.api.mixin.IMixinMachineEnergyContainer;
import com.jerry.mekextras.api.upgrade.ExtraUpgradeIds;
import com.jerry.mekextras.common.util.ExtraUpgradeUtils;

import mekanism.api.upgrade.Upgrade;
import mekanism.common.capabilities.energy.MinerEnergyContainer;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.machine.TileEntityDigitalMiner;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = TileEntityDigitalMiner.class, remap = false)
public abstract class MixinTileEntityDigitalMiner extends TileEntityMekanism {

    protected MixinTileEntityDigitalMiner(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
    }

    @Shadow
    public abstract MinerEnergyContainer energyContainer();

    @ModifyReturnValue(method = "getTicksRequired", at = @At("RETURN"))
    private int mekextras$creativeDelay(int delay) {
        return upgradesRegistry != null && getUpgrades(upgradesRegistry.getOrThrow(ExtraUpgradeIds.CREATIVE)) > 0 ? 0 : delay;
    }

    @Override
    public List<Component> getUpgradeWindowInfo(Holder<Upgrade> upgrade) {
        return ExtraUpgradeUtils.getExpScaledInfo(super.getUpgradeWindowInfo(upgrade), this, upgrade);
    }

    @Inject(method = "recalculateUpgrades", at = @At("RETURN"))
    private void mekextras$recalculateUpgrades(HolderGetter<Upgrade> upgrades, Holder<Upgrade> upgrade, int totalInstalled, CallbackInfo ci) {
        ((IMixinMachineEnergyContainer) energyContainer()).mekextras$extraRecalculateUpgrades(upgrades, upgrade, totalInstalled);
    }
}
