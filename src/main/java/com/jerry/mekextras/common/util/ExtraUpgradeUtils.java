package com.jerry.mekextras.common.util;

import com.jerry.mekextras.api.upgrade.ExtraUpgradeIds;
import com.jerry.mekextras.common.ExtrasLang;

import mekanism.api.upgrade.Upgrade;
import mekanism.common.MekanismLang;
import mekanism.common.tile.interfaces.IUpgradeTile;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;

import java.util.List;

public class ExtraUpgradeUtils {

    public static List<Component> getExpScaledInfo(List<Component> original, IUpgradeTile tile, Holder<Upgrade> upgrade) {
        if (tile.supportsUpgrade(upgrade)) {
            if (upgrade.is(ExtraUpgradeIds.STACK)) {
                return List.of(ExtrasLang.UPGRADES_STACK.translate(Math.pow(2, tile.getUpgrades(upgrade))));
            } else if (upgrade.is(ExtraUpgradeIds.CREATIVE)) {
                return List.of(MekanismLang.UPGRADES_EFFECT.translate("∞"), ExtrasLang.ENERGY_CONSUMPTION.translate(0));
            }
        }
        return original;
    }
}
