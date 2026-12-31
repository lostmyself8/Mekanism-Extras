package com.jerry.mekextras.common.registries;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.api.upgrade.ExtraUpgradeIds;
import com.jerry.mekextras.common.ExtrasLang;

import com.jerry.genextras.common.registries.GenExtraBlocks;
import com.jerry.genextras.common.registries.GenExtraFluids;
import com.jerry.genextras.common.registries.GenExtraItems;

import mekanism.api.MekanismRegistries.Keys;
import mekanism.api.upgrade.IUpgradeHelper;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.impl.CreativeTabDeferredRegister;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.neoforged.bus.api.IEventBus;

public class ExtraCreativeTabs {

    public static final CreativeTabDeferredRegister EXTRA_CREATIVE_TABS = new CreativeTabDeferredRegister(MekanismExtras.MOD_ID);

    public static final MekanismDeferredHolder<CreativeModeTab, CreativeModeTab> MEK_EXTRAS = EXTRA_CREATIVE_TABS.registerMain(ExtrasLang.MEK_EXTRAS, ExtraItems.INFINITE_CONTROL_CIRCUIT, builder -> builder.displayItems((displayParameters, output) -> {
        CreativeTabDeferredRegister.addToDisplay(ExtraItems.EXTRA_ITEMS, displayParameters, output);
        var upgrades = displayParameters.holders().lookupOrThrow(Keys.UPGRADES);
        output.accept(IUpgradeHelper.INSTANCE.asStack(upgrades.getOrThrow(ExtraUpgradeIds.STACK)), TabVisibility.PARENT_TAB_ONLY);
        output.accept(IUpgradeHelper.INSTANCE.asStack(upgrades.getOrThrow(ExtraUpgradeIds.IONIC_MEMBRANE)), TabVisibility.PARENT_TAB_ONLY);
        output.accept(IUpgradeHelper.INSTANCE.asStack(upgrades.getOrThrow(ExtraUpgradeIds.CREATIVE)), TabVisibility.PARENT_TAB_ONLY);
        CreativeTabDeferredRegister.addToDisplay(ExtraBlocks.EXTRA_BLOCKS, displayParameters, output);
        CreativeTabDeferredRegister.addToDisplay(ExtraFluids.EXTRA_FLUIDS, displayParameters, output);
        // if (MekanismExtras.hooks.mekmm.isLoaded()) {
        // CreativeTabDeferredRegister.addToDisplay(ExtraMoreMachineBlocks.MM_BLOCKS, displayParameters, output);
        // CreativeTabDeferredRegister.addToDisplay(ExtraAdvancedFactoryBlocks.AF_BLOCKS, displayParameters, output);
        // }
        if (MekanismExtras.hooks.mekanismGenerators.isLoaded()) {
            CreativeTabDeferredRegister.addToDisplay(GenExtraItems.GEN_EXTRA_ITEMS, displayParameters, output);
            CreativeTabDeferredRegister.addToDisplay(GenExtraBlocks.GEN_EXTRA_BLOCKS, displayParameters, output);
            CreativeTabDeferredRegister.addToDisplay(GenExtraFluids.GEN_EXTRA_FLUIDS, displayParameters, output);
        }
    }));

    public static void register(IEventBus eventBus) {
        EXTRA_CREATIVE_TABS.register(eventBus);
    }
}
