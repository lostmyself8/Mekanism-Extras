package com.jerry.mekextras.common.item.block;

import com.jerry.mekextras.common.block.BlockExtraEnergyCube;
import com.jerry.mekextras.common.block.attribute.ExtraAttribute;
import com.jerry.mekextras.common.registries.ExtraDataComponents;
import com.jerry.mekextras.common.tier.ExtraEnergyCubeTier;

import mekanism.common.component.component.AttachedEjector;
import mekanism.common.component.containers.type.ContainerType;
import mekanism.common.item.block.ItemBlockEnergyCube;
import mekanism.common.item.block.MekanismBlockItem;
import mekanism.common.registration.impl.CreativeTabDeferredRegister.ICustomCreativeTabContents;
import mekanism.common.registries.MekanismDataComponents;

import net.minecraft.core.Holder;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

public class ItemBlockExtraEnergyCube extends MekanismBlockItem implements ICustomCreativeTabContents {

    public ItemBlockExtraEnergyCube(BlockExtraEnergyCube block, Properties properties) {
        super(block, properties
                .component(ExtraDataComponents.ENERGY_CUBE_TIER, ExtraAttribute.getAdvancedTierNN(block, ExtraEnergyCubeTier.class))
                .component(MekanismDataComponents.EJECTOR, AttachedEjector.DEFAULT)
                .component(MekanismDataComponents.SIDE_CONFIG, ItemBlockEnergyCube.SIDE_CONFIG));
    }

    @Override
    public void addItems(ItemDisplayParameters displayParameters, Holder<Item> item, Consumer<ItemStack> tabOutput) {
        tabOutput.accept(ContainerType.ENERGY.getFilledVariant(item, null));
    }
}
