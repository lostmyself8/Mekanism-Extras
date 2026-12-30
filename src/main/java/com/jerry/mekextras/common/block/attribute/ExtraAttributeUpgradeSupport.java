package com.jerry.mekextras.common.block.attribute;

import com.jerry.mekextras.common.tags.MekanismExtrasTags.Upgrades;

import mekanism.common.block.attribute.AttributeUpgradeSupport;

public final class ExtraAttributeUpgradeSupport {

    public static final AttributeUpgradeSupport EXTRA_MACHINE_UPGRADES = new AttributeUpgradeSupport(Upgrades.EXTRA_MACHINE_UPGRADES);
    public static final AttributeUpgradeSupport EXTRA_ADVANCED_MACHINE_UPGRADES = new AttributeUpgradeSupport(Upgrades.EXTRA_ADVANCED_MACHINE_UPGRADES);
    public static final AttributeUpgradeSupport ELECTRIC_PUMP = new AttributeUpgradeSupport(Upgrades.ELECTRIC_PUMP);

    private ExtraAttributeUpgradeSupport() {}
}
